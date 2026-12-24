package net.dillon.qualityofqueso.event.management;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.dillon.dillonlib.client.component.builder.TextureBuilder;
import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.keybind.ModKeyMappings;
import net.dillon.qualityofqueso.option.custom.general.Theme;
import net.dillon.qualityofqueso.util.Overrides;
import net.dillon.qualityofqueso.widget.management.SortButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Objects;

import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.helper.ManagementHelper.*;
import static net.dillon.qualityofqueso.helper.MethodHelper.*;
import static net.dillon.qualityofqueso.helper.ModConstants.DEFAULT_PENDING_CURSOR_SWAP;
import static net.dillon.qualityofqueso.helper.ModConstants.PENDING_CURSOR_SWAP;
import static net.dillon.qualityofqueso.helper.ModHelper.qoqIdentifier;
import static net.dillon.qualityofqueso.helper.ModKeyMappingHelper.*;
import static net.dillon.qualityofqueso.keybind.ModKeyMappings.MOVE_TO_CONTAINER;
import static net.dillon.qualityofqueso.keybind.ModKeyMappings.MOVE_TO_INVENTORY;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

/**
 * Handles extracting and rendering events.
 */
public class ExtractingEvents extends ManagementEvents {
    private static boolean pendingCursor = false;
    private static CursorType nextCursor = null;
    private static CursorType temporaryCursor = null;

    public ExtractingEvents(QuesoScreenHolder screen) {
        super(screen);
    }

    /**
     * Handles all main extracting events.
     */
    public void handle(GuiGraphicsExtractor graphics) {
        printHoveredSlot();
        extractEnhancedCursor(graphics);
        clearToRefreshWidgets();
        extractSearchFields(graphics);
        extractButtons(graphics);
        extractLockingUnlockingSlots(graphics);
    }

    /**
     * Handles all slot extracting events.
     */
    public void handleSlotExtraction(GuiGraphicsExtractor graphics) {
        extractLockedSlotColor(graphics);
        extractHighlightedSlots(graphics);
    }

    /**
     * Removes any widgets after rendering, to ensure they are actually placed in the right spot for clicking.
     */
    private void removeDynamicButtonWidget(@Nullable GuiEventListener widget) {
        if (widget != null) {
            removeModWidget(holder().screen(), widget);
            holder().removeDynamicButton(widget);
        }
    }

    /**
     * Removes previously registered dynamic button widgets to prevent stale click hitboxes.
     */
    private void clearToRefreshWidgets() {
        for (GuiEventListener listener : new ArrayList<>(holder().dynamicButtons())) {
            removeDynamicButtonWidget(listener);
        }

        holder().clearDynamicButtons();
    }

    /**
     * Renders and extracts all buttons, including management buttons and layouts.
     */
    private void extractButtons(GuiGraphicsExtractor graphics) {
        widgetEvents().initTransferContainer();

        widgetEvents().initTransferInventory();

        widgetEvents().initSort();

        widgetEvents().initFiltering();

        widgetEvents().initAlwaysQuickMove();

        widgetEvents().initIncludeHotbar();

        widgetEvents().initQuickDrop();

        widgetEvents().initSearchTransportables();

        widgetEvents().initSwap();

        widgetEvents().initClearExcludedSlots();

        widgetEvents().initBulkCraft();

        widgetEvents().initLockInventory();

        widgetEvents().initRestoreInventoryLayout();

        widgetEvents().initLayout(graphics);
    }

    /**
     * Resets the temporary cursor to ensure no previous cursor is kept.
     */
    public void resetTemporaryCursor() {
        setTemporaryCursor(null);
    }

    /**
     * @return if the temporary cursor is null.
     */
    public boolean isTemporaryCursorNull() {
        return temporaryCursor == null;
    }

    /**
     * Sets the temporary cursor for a screen, which displays as long as the passed expression is true.
     */
    public void setTemporaryCursor(CursorType temporary) {
        temporaryCursor = temporary;
    }

    /**
     * Sets the next cursor for a screen.
     */
    public void setNextCursor(CursorType next) {
        nextCursor = next;
    }

    /**
     * Draws an enhanced cursor on the screen.
     */
    private void extractEnhancedCursor(GuiGraphicsExtractor graphics) {
        // Return out if enhanced cursor is disabled
        if (!client().gui().enhancedCursor) {
            return;
        }

        // Always set the cursor to crosshair if the user is attempting to quick drop
        if (hasAllQuickDropModifiersDown()) {
            graphics.requestCursor(CursorTypes.CROSSHAIR);
        }

        // Set to scrolling if hovering over recipe book search bar or recipe box
        if (client().gui().recipeNavigator && holder().screen() instanceof AbstractRecipeBookScreen<?> abstractRecipeBookScreen) {
            EditBox searchBoxInsideRecipeBook = getSearchBoxInsideRecipeBook(abstractRecipeBookScreen);
            if (searchBoxInsideRecipeBook != null && searchBoxInsideRecipeBook.isHovered()) {
                graphics.requestCursor(CursorTypes.RESIZE_NS);
            }
        }

        // Check if user has hovered slot
        SlotWidget hoveredSlotWidget = holder().getHoveredSlotWidget();
        boolean hasHoveredSlot = hoveredSlotHasItem(hoveredSlotWidget);

        // If cursor has something, or has hovered slot, extract pointing hand cursor
        if (!getCursorStack().isEmpty() || hasHoveredSlot) {
            graphics.requestCursor(CursorTypes.POINTING_HAND);
        }

        // Return out if user doesn't have hovered slot
        if (!hasHoveredSlot) {
            return;
        }

        // Set cursor to swap if attempting to quick equip
        LocalPlayer player = getLocalPlayer();
        Slot hoveredSlot = hoveredSlotWidget.slot();
        if (!isArmorSlot(hoveredSlot.index)
                && isInventoryScreen()
                && client().management().quickEquip && player != null) {
            ItemStack hoveredStack = hoveredSlot.getItem();
            boolean equippable = quickEquipEvents().isEquippable(hoveredStack);

            if (isOffhandSlot(hoveredSlot.index) && !equippable) {
                return;
            }

            boolean requestSwapCursor = (quickEquipEvents().isNotEquippable(hoveredStack) && !player.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty())
                    || (equippable && !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty());

            if (getCursorStack().isEmpty() && requestSwapCursor) {
                graphics.requestCursor(CursorTypes.RESIZE_EW);
            }
        }

        // Only execute if the user has ctrl down
        if (hasCtrlDown() || (hasShiftDown() && nextCursor == CursorTypes.RESIZE_NS)) {
            if (!isTemporaryCursorNull()) {
                graphics.requestCursor(temporaryCursor);
                return;
            }

            // Tick the pending cursor swap
            if (PENDING_CURSOR_SWAP == 0) {
                pendingCursor = !pendingCursor;
                PENDING_CURSOR_SWAP = DEFAULT_PENDING_CURSOR_SWAP;
            }

            // Extract a pending cursor if null, otherwise extract the next cursor
            graphics.requestCursor(Objects.requireNonNullElseGet(nextCursor, () -> pendingCursor ? CursorTypes.RESIZE_NS : CursorTypes.CROSSHAIR));
        }
    }

    /**
     * Grays out filteredMode slots (or hotbar slots), renders the locked slot texture, and highlights matching items according to the cursor.
     */
    public void grayoutSlotsAndExtractLockedIcon(GuiGraphicsExtractor graphics) {
        // Push matrix for screen
        graphics.pose().pushMatrix();
        graphics.pose().translate(getLeftPos(holder().screen()), getTopPos(holder().screen()));

        // Begin iterating slots to gray out
        boolean inventorySearchFieldPresent = holder().searchFields().inventory() != null;
        boolean validScreen = isValidScreen();

        for (int i = 0; i < searchEvents().getSearchSlotCount(); i++) {
            Slot slot = holder().menu().getSlot(i);

            // Gray out hotbar slots if include hotbar is off and one of the transfer buttons are hovered
            boolean alreadyExcluded = false;
            // Only do this on valid screens
            if (validScreen) {
                if (searchEvents().isFilteredBySearch(slot, inventorySearchFieldPresent)) {
                    renderGrayedSlot(graphics, slot, false);
                    alreadyExcluded = true;
                }
                // Otherwise, gray out slots that don't match the search
                else if (!client().management().includingHotbar
                        && (isInventoryScreen() ? isInventoryHotbarSlot(true, slot.index) : isHotbarSlot(holder().menu().slots.size(), slot.index))
                        && (client().management().transferring.enabled() || client().management().scrollMoving)) {
                    if (shouldGrayout(slot)) {
                        renderGrayedSlot(graphics, slot, slot.hasItem());
                        alreadyExcluded = true;
                    }
                }
            }
            // Renders the lock texture on locked slots (yes, the lock icon itself, not the color)
            if (isValidScreenForRenderingSlotOverlays() && client().lockedSlots().showLock.inScreens() && client().lockedSlots().lockedSlots && holder().searchFields().searchText().isEmpty() && holder().excludedSlots().isEmpty()) {
                lockedSlotEvents().renderLockedSlot(graphics, slot, true);
            }

            // Return out for further code if not valid screen
            if (!validScreen) {
                continue;
            }

            // Gray out player-chosen excluded slots
            if (!alreadyExcluded && client().management().dragSorting) {
                for (int id : holder().excludedSlots()) {
                    if (slot.index == id) {
                        boolean renderUnavailable = true;

                        if (isContainerScreen()) {
                            // Don't grayout if CTRL is pressed and transfer keys are bounded
                            if (client().management().transferring.enabled()
                                    && (kumaAnyModifierDown(MOVE_TO_INVENTORY) || kumaAnyModifierDown(MOVE_TO_CONTAINER))
                                    && MOVE_TO_INVENTORY.getBinding().key().getValue() != InputConstants.UNKNOWN.getValue()
                                    && MOVE_TO_CONTAINER.getBinding().key().getValue() != InputConstants.UNKNOWN.getValue()) {
                                renderUnavailable = false;
                            } else if (buttonHoveredActiveOrShiftHeld(this, holder().managementButtons().getTransferContainer(), false)) {
                                renderUnavailable = slot.index <= getTotalSlots() - 37;
                            } else if (buttonHoveredActiveOrShiftHeld(this, holder().managementButtons().getTransferInventory(), true)) {
                                renderUnavailable = slot.index >= getTotalSlots() - 36;
                            }
                        }
                        // Above is complex. We must deteremine the size to search to grayout, so that the correct slots are grayed out at the correct position

                        // If a slot was found as "unavailable", render it as unavailable
                        if (renderUnavailable) {
                            renderGrayedSlot(graphics, slot, false);
                        }
                    }
                }
            }
        }

        // Finally pop
        graphics.pose().popMatrix();
    }

    /**
     * @return whether a slot should be grayed out.
     */
    private boolean shouldGrayout(Slot slot) {
        boolean inventoryScreen = isInventoryScreen();
        boolean shortcutKeyReady = inventoryScreen
                ? hasAllQuickDropModifiersDown()
                : hasAnyManagementModifierDown();
        return shortcutKeyReady
                || (!inventoryScreen && shiftHeld(false))
                || (buttonHoveredAndActive(holder().managementButtons().getTransferInventory()) && slot.hasItem())
                || buttonHoveredAndActive(holder().managementButtons().getTransferContainer())
                || (buttonHoveredAndActive(holder().managementButtons().getIncludeHotbar()) && slot.hasItem())
                || (inventoryScreen && buttonHoveredAndActive(holder().managementButtons().getSort()) && slot.hasItem())
                || (inventoryScreen && buttonHoveredAndActive(holder().managementButtons().getQuickDrop()) && slot.hasItem());
    }

    /**
     * @return if shift is held and a slot is hovered.
     */
    public boolean shiftHeld(boolean inventory) {
        int totalSlots = getTotalSlots();
        SlotWidget hoveredSlotWidget = getHoveredSlot(holder().screen());

        if (hoveredSlotWidget == null) {
            return false;
        }

        Slot hoveredSlot = hoveredSlotWidget.slot();
        return hasShiftDown()
                && (!client().management().dragSorting || !hasSelectSlotsModifierDown())
                && hoveredSlot.hasItem()
                && (inventory ? hoveredSlot.index >= totalSlots - 36 : hoveredSlot.index <= totalSlots - 37);
    }

    /**
     * Renders and extracts all search fields.
     */
    private void extractSearchFields(GuiGraphicsExtractor graphics) {
        // Render the search field
        if (holder().searchFields().container() != null) {
            holder().searchFields().container().extractWidgetRenderState(graphics);
        }

        // Render inventory search field
        if (holder().searchFields().inventory() != null) {
            // Re-position the inventory search field if the recipe book screen is open
            holder().searchFields().inventory().setX(holder().screen().width / 2 + getBarWidth(getImageWidth(holder().screen())) / 2 - (
                    !client().gui().noRecipeBookShift && holder().screen() instanceof AbstractRecipeBookScreen<?> recipeBookScreen && getRecipeBookComponent(recipeBookScreen).isVisible() ? -16 : 60
            ));
            holder().searchFields().inventory().extractWidgetRenderState(graphics);
        }
    }

    /**
     * Grays out a search, typically from search queries or excluding hotbar.
     */
    private void renderGrayedSlot(GuiGraphicsExtractor graphics, Slot slot, boolean hotbarOverlay) {
        String id = "grayed";
        if (hotbarOverlay) {
            id = "grayed_hotbar";
        } else if (client().misc().darkerOverlay || client().general().theme != Theme.VANILLA) {
            id = "grayed_dark";
        }
        TextureBuilder.create(
                graphics,
                qoqIdentifier("slot_overlays/" + id),
                slot.x,
                slot.y,
                16,
                16
        ).buildAndBlit(true);
    }

    /**
     * Renders a highlighted slot, based on the hovered or held item.
     */
    private void renderHighlightedSlot(GuiGraphicsExtractor graphics, Slot slot) {
        graphics.fill(slot.x - 2, slot.y - 2, slot.x + 17, slot.y + 17, client().gui().matchingItemsColor);
    }

    /**
     * Renders the blue "locked" overlay for locked slots (not the lock icon, the color itself)
     */
    private void extractLockedSlotColor(GuiGraphicsExtractor graphics) {
        if (!client().lockedSlots().lockedSlots || !isValidScreenForRenderingSlotOverlays()) {
            return;
        }

        for (int i = 0; i < searchEvents().getSearchSlotCount(); i++) {
            Slot slot = holder().menu().getSlot(i);
            lockedSlotEvents().renderLockedSlot(graphics, slot, false);
        }
    }

    /**
     * Highlight matching items based on the cursor held item or hovered item
     */
    private void extractHighlightedSlots(GuiGraphicsExtractor graphics) {
        if (!isValidScreenForRenderingSlotOverlays()
                || !client().gui().highlightMatchingItems
                || !(kumaAnyModifierDown(ModKeyMappings.HIGHLIGHT_MATCHING_ITEMS) && InputConstants.isKeyDown(kumaKey(ModKeyMappings.HIGHLIGHT_MATCHING_ITEMS).getValue()))
        ) {
            return;
        }

        SlotWidget hoveredSlotWidget = holder().getHoveredSlotWidget();
        if (hoveredSlotWidget == null) {
            return;
        }

        Slot hoveredSlot = hoveredSlotWidget.slot();

        // Get the slot to check (if cursor stack isn't empty, or there is no hovered slot, then check cursor stack)
        // Otherwise, check hovered slot stack
        ItemStack cursorStack = getCursorStack();
        ItemStack stackToCheck = (!cursorStack.isEmpty())
                ? cursorStack
                : hoveredSlot.getItem();

        // Do not highlight matching items if dropping entire locked slot stack
        if (lockedSlotEvents().droppingEntireLockedSlotStack(hoveredSlotWidget) && !hasAltDown()) {
            return;
        }

        // Determine total slots based on if the player is in inventory or container screen
        boolean isDroppingFromContainer = client().management().quickDrop.enabled() && isContainerScreen() && hasCtrlDown() && hasAltDown();
        int totalSlots = isDroppingFromContainer
                ? getContainerSize()
                : getTotalSlots();

        // Check all slots in current screen
        boolean foundMatchingItem = false;

        for (int i = 0; i < totalSlots; i++) {
            Slot slotToCheck = holder().menu().getSlot(i);
            ItemStack slotStack = slotToCheck.getItem();

            if (slotStack.isEmpty()) {
                continue;
            }

            boolean isHoveredSlot = slotToCheck.index == hoveredSlot.index;

            if (stackToCheck.is(slotStack.getItem()) && !isHoveredSlot) {
                renderHighlightedSlot(graphics, slotToCheck);
                foundMatchingItem = true;
            }
        }

        // Highlight hovered slot afterward if another match exists
        if (foundMatchingItem) {
            ItemStack hoveredStack = hoveredSlot.getItem();

            if (!hoveredStack.isEmpty()
                    && stackToCheck.is(hoveredStack.getItem())
                    && !(isDroppingFromContainer && isPlayerInventorySlot(hoveredSlot))) {
                renderHighlightedSlot(graphics, hoveredSlot);
            }
        }
    }

    /**
     * Renders the process of unlocking / locking slots.
     */
    private void extractLockingUnlockingSlots(GuiGraphicsExtractor graphics) {
        // Only render other locked slot textures on valid screens
        if (isValidScreen()) {
            // Renders the key, or unlocked slot texture beside the mouse, indicating that the user is attempting to lock/unlock slots
            if (client().lockedSlots().lockedSlots && client().lockedSlots().showLock.inScreens() && holder().getHoveredSlotWidget() != null && holder().excludedSlots().isEmpty()
                    && hasLockSlotModifierDown() && !hasAnyManagementModifierDown() && !hasCtrlDown() && !hasShiftDown()) {
                lockedSlotEvents().renderLockOverlayNearCursor(
                        graphics,
                        lockedSlotEvents().isLockedSlot(holder().getHoveredSlotWidget().slot().index)
                                ? LockType.KEY
                                : LockType.UNLOCK
                );
            }

            // Render locked if enabled container is locked
            if (SortButton.canRenderLockOverlayAndHovered(holder().managementButtons().getSort())) {
                lockedSlotEvents().renderLockOverlayNearCursor(
                        graphics,
                        LockType.KEY
                );
            }

            // For drag sorting and/or locking slots, set the cursor to "pointing hand", like the user is grabbing onto slots to lock/select them
            if (client().gui().enhancedCursor && (client().management().dragSorting || client().lockedSlots().lockedSlots)
                    && holder().getHoveredSlotWidget() != null
                    && !hasCtrlDown()
                    && hasAltDown()) {
                graphics.requestCursor(CursorTypes.POINTING_HAND);
            }
        }
    }

    /**
     * Prints the hovered slot.
     */
    private void printHoveredSlot() {
        if (!Overrides.printHoveredSlot()) {
            return;
        }

        SlotWidget hoveredSlotWidget = holder().getHoveredSlotWidget();
        if (hoveredSlotWidget != null) {
            ModConstants.LOGGER.warn(String.valueOf(hoveredSlotWidget.slot().index));
        }
    }
}