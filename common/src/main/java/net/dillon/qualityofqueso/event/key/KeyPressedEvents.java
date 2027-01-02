package net.dillon.qualityofqueso.event.key;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.event.management.ManagementEvents;
import net.dillon.qualityofqueso.helper.GuiHelper;
import net.dillon.qualityofqueso.helper.MethodHelper;
import net.dillon.qualityofqueso.keybind.ModKeyMappings;
import net.dillon.qualityofqueso.option.ModClientOptions;
import net.dillon.qualityofqueso.util.recipe.RecipeNavigator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.util.Util;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

import static net.dillon.dillonlib.client.balm.BalmHelper.kumaKeyPressed;
import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.helper.ManagementHelper.*;
import static net.dillon.qualityofqueso.helper.MethodHelper.*;
import static net.dillon.qualityofqueso.helper.ModHelper.allDisallowedAutoFocusKeys;
import static net.dillon.qualityofqueso.helper.ModHelper.popularKeys;
import static net.dillon.qualityofqueso.helper.ModKeyMappingHelper.*;
import static net.dillon.qualityofqueso.helper.SoundHelper.playDefaultSound;
import static net.dillon.qualityofqueso.keybind.ModKeyMappings.QUICK_DROP;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.*;

/**
 * Handles all key pressing events.
 */
public class KeyPressedEvents extends ManagementEvents {
    private static final long DOUBLE_TAP_SHIFT_MILLIS = 250L;
    private static long lastShiftTap; // The time of the last shift tap, or 0 if the next tap should count as the first

    private final KeyEvent event;
    private final CallbackInfoReturnable<Boolean> cir;

    /// Applies to disallowed keys that block autofocusing and hotbar switching actions Both of these variables apply to disallowed keys and hotbar switching
    private boolean blockRecipeBookTyping = hoveredSlotHasItem(holder().getHoveredSlotWidget()); // Basic ignore typing variable; applies to recipe book screens only
    private boolean blockContainerTyping; // Secondary ignore typing variable; applies to "T" and "E" keys and chest searching screens only

    /// Only apply to container search bar
    private boolean numberOrHotbarKeyPressed; // Determines if a number or hotbar key was pressed
    private boolean dropKeyPressed; // Determines if the drop key was pressed
    private boolean swapKeyPressed; // Determines if the swap item key was pressed

    public KeyPressedEvents(QuesoScreenHolder screen, KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        super(screen);
        this.event = event;
        this.cir = cir;
    }

    /**
     * Resets the shift double-tap, so that the next shift tap counts as the first one.
     */
    public static void resetShiftDoubleTap() {
        lastShiftTap = 0L;
    }

    /**
     * Toggles always quick moving when double-tapping shift, as long as the always quick move button is present.
     */
    private void handleShiftDoubleTap() {
        // Holding down shift sends repeated key presses, which aren't taps
        if (!management().constantQuickMoving || event.repeat()) {
            return;
        }

        if (kumaKeyPressed(ModKeyMappings.TOGGLE_CONSTANT_QUICK_MOVING, event)) {
            long now = Util.getMillis();
            if (lastShiftTap != 0L && now - lastShiftTap <= DOUBLE_TAP_SHIFT_MILLIS) {
                resetShiftDoubleTap();
                updateClient(ModClientOptions::toggleConstantQuickMoving);
                playDefaultSound();
            } else {
                lastShiftTap = now;
            }
        } else {
            resetShiftDoubleTap();
        }
    }

    /**
     * Handles Recipe Navigator keys. The left and right arrows navigate recipes (holding shift or ctrl still edits the text), and tab inputs the selected recipe (holding shift inputs as many as possible).
     * Enter crafts the selected recipe once, shift + enter crafts up to a full stack of ingredients, and ctrl + enter bulk crafts it.
     */
    private boolean handleRecipeNavigator() {
        if (!(holder().screen() instanceof AbstractRecipeBookScreen<?> recipeBookScreen)) {
            return false;
        }

        RecipeNavigator navigator = (RecipeNavigator) getRecipeBookComponent(recipeBookScreen);
        return switch (event.key()) {
            case InputConstants.KEY_LEFT -> !event.hasShiftDown() && !event.hasControlDown() && navigator.arrowNavigator(false);
            case InputConstants.KEY_RIGHT -> !event.hasShiftDown() && !event.hasControlDown() && navigator.arrowNavigator(true);
            case InputConstants.KEY_TAB -> navigator.placeNavigatorRecipe(event.hasShiftDown());
            case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> navigator.craftNavigatorRecipe(event.hasShiftDown(), event.hasControlDown(), event.repeat());
            default -> false;
        };
    }

    /**
     * Focuses the recipe book search bar and selects all of its text when pressing ctrl + a, unless the inventory search bar is being used.
     */
    private boolean handleRecipeBookSelectAll() {
        if (!event.isSelectAll()
                || !(holder().screen() instanceof AbstractRecipeBookScreen<?> recipeBookScreen)
                || !getRecipeBookComponent(recipeBookScreen).isVisible()
                || (holder().searchFields().inventory() != null && holder().searchFields().inventory().isFocused())) {
            return false;
        }

        EditBox searchBox = getSearchBoxInsideRecipeBook(recipeBookScreen);
        if (searchBox == null) {
            return false;
        }

        GuiHelper.focusRecipeBookSearchBox(recipeBookScreen);
        searchBox.setCanChangeValue(true);
        return searchBox.keyPressed(event);
    }

    /**
     * Handles inventory-key closing behavior.
     *
     * @return {@code true} when key handling should stop immediately.
     */
    private boolean handleInventoryCloseKey() {
        // If key wasn't inventory key, return out of statement
        if (event.key() != boundedKey(getMinecraft().options.keyInventory).getValue()) {
            return false;
        }

        // If not valid screen for prevent e from typing and no element is focused, always close screen
        if (!isValidScreenForPreventEFromTyping() && !holder().screen().isFocused()) {
            holder().screen().onClose();
            cir.setReturnValue(true);
            return true;
        }

        // Then handle prevent e from typing
        if (misc().preventEFromTyping) {
            return handlePreventEFromTyping();
        }

        // Return false otherwise
        return false;
    }

    /**
     * Handles the "{@code prevent E from typing}" option.
     */
    private boolean handlePreventEFromTyping() {
        if (event.key() == boundedKey(getMinecraft().options.keyInventory).getValue()
                && misc().preventEFromTyping
                && canCloseFromE()
                && isValidScreenForPreventEFromTyping()) {
            holder().screen().onClose();
            return true;
        }

        return false;
    }

    /**
     * @return if the screen can close from the "{@code E}" key.
     */
    private boolean canCloseFromE() {
        boolean containerFieldFocused =
                (holder().searchFields().container() != null && holder().searchFields().container().isFocused());

        boolean inventoryFieldFocused =
                (holder().searchFields().inventory() != null && holder().searchFields().inventory().isFocused())
                        || isSearchBoxInsideRecipeBookBordered();

        return !containerFieldFocused && !inventoryFieldFocused;
    }

    /**
     * @return if the search box inside the current recipe book screen is bordered.
     */
    private boolean isSearchBoxInsideRecipeBookBordered() {
        return holder().screen() instanceof AbstractRecipeBookScreen<?> recipeBookScreen
                && getSearchBoxInsideRecipeBook(recipeBookScreen) != null
                && getSearchBoxInsideRecipeBook(recipeBookScreen).isBordered();
    }

    /**
     * Handles management shortcut keys while the modifier key is held.
     */
    private void handleManagementKeybinds() {
        boolean quickDropShortcutPressed = kumaKeyPressed(QUICK_DROP, event);

        SlotWidget hoveredSlotWidget = holder().getHoveredSlotWidget();

        if (!quickDropShortcutPressed
                && !isCreativeInventoryScreen()
                && transferEvents().canSingularQuickDrop(event)) {
            transferEvents().performSingularDrop(hoveredSlotWidget);
        }

        if (lockedSlots().lockedSlots && lockedSlots().preventDropping && event.key() == boundedKey(getDropKey()).getValue() && hoveredSlotWidget != null && lockedSlotEvents().isLockedSlot(hoveredSlotWidget.slot().index)) {
            if (canScrollMoveAndHasScrollModifierDown() && hasDropOnlyOneItemModifierDown()) {
                if (!hasAltDown()) {
                    performClickSlot(holder().screen(), hoveredSlotWidget.slot().index, 1, ContainerInput.THROW);
                }
            } else {
                cir.setReturnValue(false);
            }
        }

        if (!hasAnyManagementModifierDown()) {
            return;
        }

        if (!(holder().screen() instanceof AbstractContainerScreen<?>)) {
            return;
        }

        if (management().transferring.enabled()) {
            if (kumaKeyPressed(ModKeyMappings.MOVE_TO_INVENTORY, event)) {
                transferEvents().transferItems(true, false);
            }

            if (!isBrewingOrFurnaceScreen() && kumaKeyPressed(ModKeyMappings.MOVE_TO_CONTAINER, event)) {
                transferEvents().transferItems(false, false);
            }
        }

        if (sorting().sorting.enabled()
                && kumaKeyPressed(ModKeyMappings.SORT, event)) {
            sortingEvents().trySort();
        }

        if (management().quickDrop.enabled() && quickDropShortcutPressed) {
            transferEvents().dropItems();
            cir.setReturnValue(true);
        }

        if (isContainerScreen()
                && management().swapping.enabled()
                && kumaKeyPressed(ModKeyMappings.SWAP_ITEMS, event)) {
            transferEvents().trySwap();
        }
    }

    /**
     * @return if the user attempted to press ctrl + a or no ctrl at all.
     */
    private boolean hasCtrlAllOrNoCtrl() {
        return !hasCtrlDown() || (hasCtrlDown() && event.key() == InputConstants.KEY_A);
    }

    /**
     * Handles quick equipping.
     */
    private boolean handleQuickEquip() {
        if (kumaKeyPressed(ModKeyMappings.QUICK_EQUIP, event)) {
            quickEquipEvents().quickEquipItem();
            if (hoveredSlotHasItem(holder().getHoveredSlotWidget())) {
                if (holder().searchFields().inventory() != null && holder().searchFields().inventory().isFocused()) {
                    holder().searchFields().inventory().setFocused(false);
                }

                return isInventoryScreen();
            }
        }

        return false;
    }

    /**
     * @return if the key navigates to or presses a focused element (such as a button or slot), and should be left to vanilla instead of focusing a search bar.
     */
    private boolean isFocusNavigation() {
        if (event.key() == InputConstants.KEY_TAB) {
            return true;
        }

        // With nothing focused, or while typing in a text field, the other keys are handled by the search bars as usual
        if (!holder().screen().isFocused() || holder().screen().isInputCaptured()) {
            return false;
        }

        return event.isSelection() || switch (event.key()) {
            case InputConstants.KEY_LEFT, InputConstants.KEY_RIGHT, InputConstants.KEY_UP, InputConstants.KEY_DOWN -> true;
            default -> false;
        };
    }

    /**
     * Handles all disallowed keys.
     */
    private void handleAllDisallowedKeys() {
        for (int key : allDisallowedAutoFocusKeys()) {
            if (event.key() == key) {
                blockRecipeBookTyping = true;
                blockContainerTyping = true;
                break;
            }
        }
    }

    /**
     * Handles hotbar switching between inventories, and when quick-equipping.
     */
    private void checkForItemSwitch() {
        if (holder().screen().getMenu().getCarried().isEmpty() && holder().getHoveredSlotWidget() != null) {
            for (int i = 0; i < 9; i++) {
                if (getMinecraft().options.keyHotbarSlots[i].matches(event)) {
                    blockRecipeBookTyping = true;
                    blockContainerTyping = true;
                    numberOrHotbarKeyPressed = true;
                    break;
                }
            }

            if (holder().screen() instanceof InventoryScreen && kumaKeyPressed(ModKeyMappings.QUICK_EQUIP, event) && hoveredSlotHasItem(holder().getHoveredSlotWidget())) {
                blockRecipeBookTyping = true;
            }
        }
    }

    /**
     * Handles pressing popular keys.
     */
    private void handlePopularKeys() {
        for (int popularKey : popularKeys()) {
            if (event.key() == popularKey) {
                blockContainerTyping = false;
                cir.setReturnValue(true);
                break;
            }
        }
    }

    /**
     * Checks if any number key was pressed.
     */
    private void checkNumberKeyPressed() {
        List<Integer> numbers = List.of(
                InputConstants.KEY_1,
                InputConstants.KEY_2,
                InputConstants.KEY_3,
                InputConstants.KEY_4,
                InputConstants.KEY_5,
                InputConstants.KEY_6,
                InputConstants.KEY_7,
                InputConstants.KEY_8,
                InputConstants.KEY_9
        );

        for (int key : numbers) {
            if (event.key() == key) {
                numberOrHotbarKeyPressed = true;
                break;
            }
        }
    }

    /**
     * Checks if the drop key was pressed.
     */
    private void checkDropKeyPressed() {
        if (holder().getHoveredSlotWidget() != null) {
            if (event.key() == boundedKey(getDropKey()).getValue()) {
                blockContainerTyping = true;
                dropKeyPressed = true;
            }
        }
    }

    /**
     * Checks if the swap item key was pressed.
     */
    private void checkSwapKeyPressed() {
        Minecraft minecraft = getMinecraft();
        if (hoveredSlotHasItem(holder().getHoveredSlotWidget()) || minecraft.player.getOffhandItem().isEmpty()) {
            if (event.key() == boundedKey(minecraft.options.keySwapOffhand).getValue()) {
                blockContainerTyping = true;
                swapKeyPressed = true;
            }
        }
    }

    /**
     * Handles key pressing events, such as management keybinds, quick searching into different search bars, and correct closing of screens.
     */
    public void handleKeyPressing() {
        // Toggle always quick moving when double-tapping shift
        handleShiftDoubleTap();

        // Navigate or input recipes with Recipe Navigator
        if (handleRecipeNavigator()) {
            cir.setReturnValue(true);
            return;
        }

        // Return key pressed cannot quick drop but attempted
        if (isContainerScreen() && hoveredSlotHasItem(holder().getHoveredSlotWidget()) && hasAllQuickDropModifiersDown() && !shouldButtonBeActive(false, null)) {
            cir.setReturnValue(true);
        }

        // If user dropped something, set static cursor to crosshair
        if (event.key() == boundedKey(getDropKey()).getValue()) {
            extractingEvents().setNextCursor(CursorTypes.CROSSHAIR);
        }

        // Handle inventory close key (ex. E)
        if (handleInventoryCloseKey()) {
            return;
        }

        // Management keybind handling (can pass through)
        handleManagementKeybinds();

        // Quick equip logic
        if (handleQuickEquip()) {
            return;
        }

        // Select all text inside the recipe book search bar
        if (handleRecipeBookSelectAll()) {
            cir.setReturnValue(true);
            return;
        }

        // Let vanilla handle navigating between and pressing focused elements
        if (isFocusNavigation()) {
            return;
        }

        // If a "disallowed key that blocks auto-focusing" is pressed, blockRecipeBookTyping and blockContainerTyping become true
        handleAllDisallowedKeys();

        // Handle switching items from hotbar to another containerSlot in fromInventory; cancel out typing if a query can be moved
        checkForItemSwitch();

        // Handle 'T' and 'E' keys
        handlePopularKeys();

        // Check if number key was pressed
        checkNumberKeyPressed();

        // Block container typing if drop key was pressed
        checkDropKeyPressed();

        // Block container typing if player has offhand slot
        checkSwapKeyPressed();

        // If any of these are true, the user cannot type in the search field
        boolean cannotType = (numberOrHotbarKeyPressed || dropKeyPressed || swapKeyPressed) && hoveredSlotHasItem(holder().getHoveredSlotWidget());

        // Determine if user can type into recipe book
        boolean canTypeRecipeBook = !hasCtrlDown() && !hasAltDown();

        // Recipe book search field logic
        if (holder().screen() instanceof AbstractRecipeBookScreen<?> recipeScreen
                && canTypeRecipeBook
        ) {
            boolean swapKeyValid = swapKeyPressed
                    && (hoveredSlotHasItem(holder().getHoveredSlotWidget()) || holder().screen().getMenu().getSlot(45).hasItem());
            if (!misc().preventEFromTyping
                    || event.key() != boundedKey(getMinecraft().options.keyInventory).getValue()
            ) {
                if (searching().quickSearch.enabledForAny()
                        && !blockRecipeBookTyping
                        && !swapKeyValid
                        && !dropKeyPressed
                        && !getRecipeBookComponent(recipeScreen).isVisible()
                        &&
                        (
                                holder().searchFields().inventory() == null
                                        ||
                                        (
                                                !holder().searchFields().inventory().isFocused() && !searching().quickSearch.searchBar()
                                        )
                        )
                ) {
                    getRecipeBookComponent(recipeScreen).toggleVisibility();
                    MethodHelper.refreshWidgets(holder().screen());
                }

                if (getSearchBoxInsideRecipeBook(recipeScreen) != null) {
                    boolean unfocus = false;
                    for (int i = 0; i < 9; i++) {
                        if (holder().getHoveredSlotWidget() != null && getMinecraft().options.keyHotbarSlots[i].matches(event)) {
                            unfocus = true;
                            break;
                        }
                    }

                    if ((hasShiftDown() && !getRecipeBookComponent(recipeScreen).isHovered()) || unfocus) {
                        getSearchBoxInsideRecipeBook(recipeScreen).setFocused(false);
                        return;
                    }

                    if (!cannotType && holder().searchFields().inventory() == null) {
                        GuiHelper.autoFocusElement(getSearchBoxInsideRecipeBook(recipeScreen), event, true);
                    } else if (searching().quickSearch.onForAny() || searching().quickSearch.recipeBook()) {
                        getRecipeBookComponent(recipeScreen).setFocused(!cannotType);
                    }

                    if (getSearchBoxInsideRecipeBook(recipeScreen).isFocused()) {
                        if (getRecipeBookComponent(recipeScreen).keyPressed(event)) {
                            cir.setReturnValue(true);
                        }
                    }
                }
            }
        }

        // Inventory search field logic
        if (searching().inventorySearching && holder().searchFields().inventory() != null) {
            if (canTypeRecipeBook
                    && holder().screen() instanceof AbstractRecipeBookScreen<?> recipeScreen
                    && getRecipeBookComponent(recipeScreen).isVisible()
                    && !holder().searchFields().inventory().isFocused()
            ) {
                GuiHelper.autoFocusElement(getSearchBoxInsideRecipeBook(recipeScreen), event, !cannotType);
            } else if (
                    (searching().quickSearch.enabledForAny() || searching().quickSearch.searchBar())
                            && !isSearchBoxInsideRecipeBookBordered()
                            && !blockContainerTyping
                            && hasCtrlAllOrNoCtrl()
            ) {
                GuiHelper.autoFocusElement(holder().searchFields().inventory(), event, true);
            } else if (holder().searchFields().inventory().isFocused() && cannotType) {
                holder().searchFields().inventory().setFocused(false);
            }

            // Unfocus and close recipe book when fromInventory search field is focused
            if (holder().screen() instanceof AbstractRecipeBookScreen<?> recipeScreen
                    && getSearchBoxInsideRecipeBook(recipeScreen) != null
            ) {
                if (holder().searchFields().inventory().isFocused()) {
                    getSearchBoxInsideRecipeBook(recipeScreen).setFocused(false);
                    if (event.key() == InputConstants.KEY_BACKSPACE && getRecipeBookComponent(recipeScreen).isVisible()) {
                        String text = holder().searchFields().searchText();
                        getRecipeBookComponent(recipeScreen).toggleVisibility();
                        MethodHelper.refreshWidgets(holder().screen());
                        holder().searchFields().inventory().setValue(text.substring(0, text.length() - 1));
                        holder().searchFields().inventory().setFocused(true);
                        holder().screen().setFocused(holder().searchFields().inventory());
                    }
                    return;
                }
                // Unfocus fromInventory search field when recipe book search field is focused
                else if (getSearchBoxInsideRecipeBook(recipeScreen).isFocused()) {
                    holder().searchFields().inventory().setFocused(false);
                }
            }

            if (holder().searchFields().inventory().isFocused()
                    && holder().searchFields().inventory().keyPressed(event)
            ) {
                cir.setReturnValue(true);
            }
        }

        // Container search field logic
        if (searching().containerSearching
                && isContainerScreen()
                && holder().searchFields().container() != null
        ) {
            if (
                    (searching().quickSearch.onForAny() || searching().quickSearch.searchBar())
                            && !blockContainerTyping
                            && hasCtrlAllOrNoCtrl()
            ) {
                GuiHelper.autoFocusElement(holder().searchFields().container(), event, true);
            } else if (holder().searchFields().container().isFocused() && cannotType) {
                holder().searchFields().container().setFocused(false);
            }

            if (holder().searchFields().container().isFocused()
                    && holder().searchFields().container().keyPressed(event)
            ) {
                cir.setReturnValue(true);
            }
        }
    }
}