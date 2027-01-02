package net.dillon.qualityofqueso.mixin.client.screen;

import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.dillon.qualityofqueso.event.management.SlotClickedEvents;
import net.dillon.qualityofqueso.helper.GuiHelper;
import net.dillon.qualityofqueso.mixin.client.accessor.OverlayRecipeButtonAccessor;
import net.dillon.qualityofqueso.mixin.client.accessor.RecipeBookPageAccessor;
import net.dillon.qualityofqueso.util.recipe.GhostIngredientFilter;
import net.dillon.qualityofqueso.util.recipe.NavigatorRecipe;
import net.dillon.qualityofqueso.util.recipe.RecipeBookToggleGetter;
import net.dillon.qualityofqueso.util.recipe.RecipeNavigator;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.*;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.IntStream;

import static net.dillon.dillonlib.task.ClientTasks.getScreen;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.gui;

@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentMixin implements RecipeNavigator {
    /// Must match the vanilla ghost ingredient speed, so that recipes and ingredients change together
    @Unique
    private static final float NAVIGATOR_CYCLE_TICKS = 30.0F;
    @Unique
    private static final int NAVIGATOR_CRAFT_TIMEOUT_TICKS = 40;
    @Unique
    private static final int NAVIGATOR_LOCK_TICKS = 10;
    @Unique
    private static final int NAVIGATOR_ARROW_HOLD_TICKS = 100;

    @Shadow
    protected Minecraft minecraft;
    @Shadow
    @Nullable
    private EditBox searchBox;

    /// Stored values for Recipe Navigator feature.
    @Shadow
    private float time;
    @Shadow
    @Final
    private GhostSlots ghostSlots;
    @Shadow
    @Final
    protected RecipeBookMenu menu;
    @Shadow
    private ClientRecipeBook book;
    @Shadow
    @Final
    private RecipeBookPage recipeBookPage;
    @Shadow
    @Final
    private OverlayRecipeComponent overlay;
    @Shadow
    @Nullable
    private RecipeDisplayId lastRecipe;
    @Shadow
    @Nullable
    private RecipeCollection lastRecipeCollection;
    @Unique
    private List<NavigatorRecipe> navigatorRecipes = List.of();
    @Unique
    private String navigatorQuery = "";
    @Unique
    private boolean navigatorCraftableOnly;
    @Unique
    private boolean navigatorPaused;
    @Unique
    private boolean navigatorDirty; // Determines if the ghost recipe must be re-filled, even if the recipe is the same
    @Unique
    @Nullable
    private RecipeDisplayId navigatorShownRecipe; // The recipe currently displayed as a ghost recipe
    @Unique
    @Nullable
    private RecipeCollection navigatorShownCollection; // The recipe button that the displayed ghost recipe belongs to
    @Unique
    @Nullable
    private NavigatorRecipe navigatorSelected; // The recipe currently highlighted in the recipe book
    @Unique
    private int navigatorIndex;
    @Unique
    private boolean navigatorManual; // Determines if the player chose the recipe, which stops automatic cycling
    @Unique
    @Nullable
    private NavigatorRecipe navigatorChosen; // The recipe chosen by the player, which stays chosen while previewing another recipe by hovering over it
    @Unique
    private boolean navigatorBrowsing; // Determines if the player scrolled or used the arrow keys without clicking a recipe, which only pauses automatic cycling temporarily
    @Unique
    private int navigatorHoldTicks; // How long automatic cycling stays paused after using the arrow keys, since the mouse can be anywhere
    @Unique
    private boolean navigatorHolding; // Determines if automatic cycling is paused because of items in the crafting slots, or an open recipe overlay
    @Unique
    private int navigatorCycleStart; // The recipe that automatic cycling starts from
    @Unique
    private boolean navigatorHovering; // Determines if a recipe is being hovered over, which pauses automatic cycling
    @Unique
    private boolean navigatorJustChosen; // Determines if a recipe was chosen since the last frame
    @Unique
    @Nullable
    private Object navigatorIgnoredHover; // The recipe button or variant under the mouse when choosing a recipe, ignored until the mouse leaves it
    @Unique
    private boolean navigatorUsingArrowKeys; // Determines if the arrow keys were last used to navigate instead of scrolling, while hovering over the search bar or toggle button
    @Unique
    private int navigatorCraftTicks; // How long to keep waiting for the server to fill the result slot
    @Unique
    @Nullable
    private RecipeDisplayId navigatorBulkRecipe; // The recipe to bulk craft once the result slot is filled
    @Unique
    private boolean navigatorFillingGhost; // Determines if the ghost recipe is being filled by Recipe Navigator
    @Unique
    private int navigatorLockTicks; // Blocks inputs after the chosen recipe runs out, so that a different recipe isn't accidentally crafted

    @Shadow
    protected abstract boolean isCraftingSlot(Slot slot);

    @Shadow
    public abstract void fillGhostRecipe(RecipeDisplay recipe);

    @Shadow
    private void tryPlaceRecipe(RecipeCollection recipeCollection, RecipeDisplayId recipe, boolean useMaxItems) {
    }

    /**
     * Selects a recipe when right-clicking on a recipe button without variants, or on a variant inside the recipe overlay.
     * <p>Right-clicking on a recipe button with variants still opens the recipe overlay.</p>
     */
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void selectClickedRecipe(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (!modEnabled() || !gui().recipeNavigator || !event.isRightMouse()
                || !this.isNavigatorOpen() || this.minecraft.player.isSpectator()) {
            return;
        }

        RecipeDisplayId clicked = this.overlay.isVisible()
                ? this.getClickedVariant(event.x(), event.y())
                : this.getClickedSingleRecipe(event.x(), event.y());
        if (clicked == null) {
            return;
        }

        int index = this.findNavigatorIndex(clicked);
        if (index < 0) {
            return;
        }

        this.chooseNavigatorRecipe(index);
        AbstractWidget.playButtonClickSound(this.minecraft.getSoundManager());
        if (this.overlay.isVisible()) {
            ((RecipeBookComponent<?>) (Object) this).closeOverlay();
        }

        // Keep the search bar focused when searching, so that the arrow keys and enter can still be used
        if (!this.navigatorQuery.isEmpty() && getScreen() instanceof AbstractRecipeBookScreen<?> recipeBookScreen) {
            GuiHelper.focusRecipeBookSearchBox(recipeBookScreen);
        }
        cir.setReturnValue(true);
    }

    /**
     * @return the variant at the mouse position inside the recipe overlay.
     */
    @Unique @Nullable
    private RecipeDisplayId getClickedVariant(double mouseX, double mouseY) {
        for (GuiEventListener child : this.overlay.children()) {
            if (child instanceof AbstractWidget widget
                    && child instanceof OverlayRecipeButtonAccessor variant
                    && isMouseOverWidget(widget, mouseX, mouseY)) {
                return variant.getRecipe();
            }
        }

        return null;
    }

    /**
     * @return the recipe of the recipe button at the mouse position, only if it doesn't have any variants.
     */
    @Unique @Nullable
    private RecipeDisplayId getClickedSingleRecipe(double mouseX, double mouseY) {
        for (RecipeButton button : ((RecipeBookPageAccessor) this.recipeBookPage).getButtons()) {
            if (button.isVisible() && button.isOnlyOption() && isMouseOverWidget(button, mouseX, mouseY)) {
                return button.getCurrentRecipe();
            }
        }

        return null;
    }

    @Override
    public @Nullable NavigatorRecipe getSelectedNavigatorRecipe() {
        return this.navigatorSelected;
    }

    @Override
    public boolean isNavigatingCraftableOnly() {
        return this.navigatorCraftableOnly;
    }

    @Override
    public boolean scrollNavigator(double mouseX, double mouseY, double scrollY) {
        if (scrollY == 0 || !this.isNavigatorOpen()) {
            return false;
        }

        if (this.isMouseOverNavigator(mouseX, mouseY)) {
            this.navigatorUsingArrowKeys = false;
            return this.moveNavigator(scrollY < 0);
        }

        if (this.navigatorRecipes.isEmpty() || this.overlay.isVisible()) {
            return false;
        }

        for (RecipeButton button : ((RecipeBookPageAccessor) this.recipeBookPage).getButtons()) {
            if (button.isVisible() && isMouseOverWidget(button, mouseX, mouseY)) {
                this.moveNavigatorInsideButton(button.getCollection(), scrollY < 0);
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean arrowNavigator(boolean next) {
        if (!gui().recipeNavigator || !this.isNavigatorOpen()) {
            return false;
        }

        boolean focused = this.searchBox != null && this.searchBox.isFocused();
        boolean hovering = this.isNavigatorHovered();
        if (!focused && !hovering) {
            return false;
        }

        this.navigatorUsingArrowKeys = hovering;
        this.moveNavigator(next);
        this.navigatorHoldTicks = NAVIGATOR_ARROW_HOLD_TICKS;
        return true;
    }

    @Override
    public CursorType getNavigatorCursor() {
        return this.navigatorUsingArrowKeys ? CursorTypes.RESIZE_EW : CursorTypes.RESIZE_NS;
    }

    @Override
    public boolean isNavigatorHovered() {
        return modEnabled() && gui().recipeNavigator && this.isNavigatorOpen() && this.isMouseOverNavigator(
                this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow()),
                this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow())
        );
    }

    @Override
    public boolean placeNavigatorRecipe(boolean useMaxItems) {
        if (!gui().recipeNavigator || !this.isNavigatorOpen() || this.minecraft.player.isSpectator()) {
            return false;
        }

        NavigatorRecipe target = this.navigatorSelected;
        if (target == null && this.navigatorQuery.isEmpty()) {
            return false;
        }

        this.focusTargetRecipe();
        if (this.canPlaceTargetRecipe(target)) {
            this.placeTargetRecipe(target, useMaxItems);
        }

        return true;
    }

    @Override
    public boolean craftNavigatorRecipe(boolean useMaxItems, boolean bulkCraft, boolean repeat) {
        if (!gui().recipeNavigator || !this.isNavigatorOpen() || this.minecraft.player.isSpectator()) {
            return false;
        }

        // Enter inputs the focused variant if the recipe overlay is open, unless it was already input or another variant is hovered
        if (this.overlay.isVisible() && this.getHoveredRecipe() == null && !this.isFocusedVariantPlaced()) {
            return false;
        }

        NavigatorRecipe target = this.navigatorSelected;
        if (target == null && this.navigatorQuery.isEmpty()) {
            return false;
        }

        this.focusTargetRecipe();

        // Only craft once per key press, even if the key is held
        if (repeat || !this.canPlaceTargetRecipe(target)) {
            return true;
        }

        // Furnaces can't craft instantly, so only input the ingredients
        if (!(this.menu instanceof AbstractCraftingMenu craftingMenu)) {
            this.placeTargetRecipe(target, useMaxItems || bulkCraft);
            return true;
        }

        // Empty the grid first, otherwise any ingredients already inside would be crafted as well
        for (Slot slot : craftingMenu.getInputGridSlots()) {
            if (slot.hasItem()) {
                this.quickMoveSlot(slot);
            }
        }

        // Don't craft if the inventory has no space for the previous ingredients
        if (craftingMenu.getInputGridSlots().stream().noneMatch(Slot::hasItem)) {
            this.navigatorBulkRecipe = bulkCraft ? target.entry().id() : null;
            this.placeTargetRecipe(target, useMaxItems || bulkCraft);
            this.navigatorCraftTicks = NAVIGATOR_CRAFT_TIMEOUT_TICKS;
        }

        return true;
    }

    /**
     * Updates tabs accordingly when removing the shift from the recipe book.
     */
    @ModifyArg(method = "initVisuals", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;setPosition(II)V"), index = 0)
    private int changeRecipeBookTabButtonPosition(int original) {
        return gui().noRecipeBookShift ? original - 77 : original;
    }

    /**
     * Fixes an odd bug where if the chat key is pressed, it focuses into the search field.
     */
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void cancelOutChatKey(KeyEvent input, CallbackInfoReturnable<Boolean> cir) {
        if (!modEnabled()) {
            return;
        }

        if (this.minecraft.options.keyChat.matches(input) && this.searchBox != null && !this.searchBox.isFocused()) {
            cir.setReturnValue(false);
            cir.cancel();
        }
    }

    /**
     * Collects all recipes for Recipe Navigator. Called whenever the query, filter, tab or inventory changes.
     */
    @Inject(method = "updateCollections", at = @At("TAIL"))
    private void updateNavigatorRecipes(boolean resetPage, boolean isFiltering, CallbackInfo ci) {
        if (!gui().recipeNavigator) {
            return;
        }

        String query = modEnabled() && this.searchBox != null ? this.searchBox.getValue().strip() : "";

        // Start from the first recipe again if the query, filter or tab changed. The page only resets when changing tabs
        if (!query.equals(this.navigatorQuery) || isFiltering != this.navigatorCraftableOnly || resetPage) {
            this.navigatorQuery = query;
            this.navigatorCraftableOnly = isFiltering;
            this.navigatorPaused = false;
            this.navigatorManual = false;
            this.navigatorBrowsing = false;
            this.navigatorHoldTicks = 0;
            this.navigatorChosen = null;
            this.navigatorCycleStart = 0;
            this.navigatorHovering = false;
            this.navigatorJustChosen = false;
            this.navigatorIgnoredHover = null;
            this.navigatorSelected = null;
            this.navigatorHolding = false;
            this.time = 0.0F; // Restart the vanilla timer, so that the first recipe is displayed for a full cycle
        }

        if (!modEnabled()) {
            this.navigatorRecipes = List.of();
        } else {
            RecipeCollection.CraftableStatus status = isFiltering
                    ? RecipeCollection.CraftableStatus.CRAFTABLE
                    : RecipeCollection.CraftableStatus.ANY;
            this.navigatorRecipes = ((RecipeBookPageAccessor) this.recipeBookPage).getRecipeCollections().stream()
                    .flatMap(collection -> collection.getSelectedRecipes(status).stream()
                            .map(entry -> new NavigatorRecipe(collection, entry)))
                    .toList();
        }

        // Keep the player's chosen recipe selected, even if its position changed
        if ((this.navigatorManual || this.navigatorBrowsing) && this.navigatorChosen != null) {
            boolean found = false;
            for (int i = 0; i < this.navigatorRecipes.size(); i++) {
                if (this.navigatorRecipes.get(i).entry().id().equals(this.navigatorChosen.entry().id())) {
                    this.navigatorIndex = i;
                    this.navigatorChosen = this.navigatorRecipes.get(i);
                    found = true;
                    break;
                }
            }

            if (!found) {
                this.navigatorChosen = this.navigatorRecipes.isEmpty() ? null : this.navigatorRecipes.get(Math.min(this.navigatorIndex, this.navigatorRecipes.size() - 1));
                this.navigatorLockTicks = NAVIGATOR_LOCK_TICKS;
            }
        }

        this.navigatorDirty = true;
    }

    /**
     * Cycles through the Recipe Navigator ghost recipes on the current page.
     */
    @Inject(method = "update", at = @At("TAIL"))
    private void cycleNavigatorRecipes(DeltaTracker deltaTracker, CallbackInfo ci) {
        // Go back to the scrolling cursor once the mouse leaves
        if (this.navigatorUsingArrowKeys && !this.isNavigatorHovered()) {
            this.navigatorUsingArrowKeys = false;
        }

        if (!gui().recipeNavigator || this.navigatorPaused) {
            return;
        }

        boolean hasItems = this.hasItemsInCraftingSlots();

        if (!modEnabled() || !this.isNavigatorOpen() || this.navigatorRecipes.isEmpty()) {
            this.clearNavigatorRecipe();
            this.navigatorSelected = null;
            return;
        }

        boolean wasHovering = this.navigatorHovering;
        boolean justChosen = this.navigatorJustChosen;
        int hoveredIndex = this.getHoveredNavigatorIndex();
        this.navigatorHovering = hoveredIndex >= 0;

        if (this.navigatorHovering) {
            // Display the hovered recipe, which pauses cycling. If a recipe was already chosen, it's selected again once the mouse leaves
            if (!this.navigatorManual) {
                this.navigatorIndex = hoveredIndex;
                this.navigatorBrowsing = false;
            }
            this.selectNavigatorRecipe(this.navigatorRecipes.get(hoveredIndex));
        } else if (this.navigatorManual) {
            this.navigatorIndex = Math.min(this.navigatorIndex, this.navigatorRecipes.size() - 1);
            NavigatorRecipe chosen = this.navigatorRecipes.get(this.navigatorIndex);
            if (wasHovering && !justChosen) {
                this.navigatorSelected = chosen; // Stay on the current page after hovering over another recipe
            } else {
                this.selectNavigatorRecipe(chosen);
            }
        } else if (this.navigatorBrowsing && (this.navigatorHoldTicks > 0 || this.navigatorIgnoredHover != null || this.isNavigatorHovered())) {
            // Stay on the recipe that was navigated to, until the mouse leaves
            this.navigatorIndex = Math.min(this.navigatorIndex, this.navigatorRecipes.size() - 1);
            this.selectNavigatorRecipe(this.navigatorRecipes.get(this.navigatorIndex));
        } else if (!this.navigatorBrowsing && this.navigatorSelected != null && (hasItems || this.overlay.isVisible())) {
            // Stay on the same recipe while ghost recipes can't be displayed, or while choosing a variant
            this.navigatorHolding = true;
            this.navigatorIndex = this.getSelectedNavigatorIndex();
            this.selectNavigatorRecipe(this.navigatorRecipes.get(this.navigatorIndex));
        } else {
            // Continue cycling from the recipe that was hovered or navigated to
            if (wasHovering || this.navigatorBrowsing || this.navigatorHolding) {
                this.navigatorBrowsing = false;
                this.navigatorHolding = false;
                this.navigatorCycleStart = this.navigatorIndex;
                this.time = 0.0F;
            }

            // Continue from the current page if the player turned it, instead of turning back
            int turnedPageIndex = this.getTurnedPageIndex();
            if (turnedPageIndex >= 0) {
                this.navigatorCycleStart = turnedPageIndex;
                this.time = 0.0F;
            }
            this.navigatorIndex = this.getCycledNavigatorIndex();
            this.selectNavigatorRecipe(this.navigatorRecipes.get(this.navigatorIndex));
        }

        // Never display a ghost recipe over top of real items
        if (hasItems) {
            this.clearNavigatorRecipe();
            return;
        }

        this.displayGhostRecipe(this.navigatorSelected);
    }

    /**
     * Displays a ghost recipe, only if it isn't already displayed.
     */
    @Unique
    private void displayGhostRecipe(NavigatorRecipe target) {
        RecipeDisplayEntry recipe = target.entry();
        if (!this.navigatorDirty && recipe.id().equals(this.navigatorShownRecipe)) {
            return;
        }

        // Only display ingredients the player has when showing craftable recipes
        GhostIngredientFilter filter = (GhostIngredientFilter) this.ghostSlots;
        filter.setIngredientFilter(this.navigatorCraftableOnly ? this::hasIngredient : null);
        this.navigatorFillingGhost = true;
        try {
            this.fillGhostRecipe(recipe.display());
        } finally {
            this.navigatorFillingGhost = false;
            filter.setIngredientFilter(null);
        }

        this.navigatorShownRecipe = recipe.id();
        this.navigatorShownCollection = target.collection();
        this.navigatorDirty = false;
    }

    /**
     * Ignores ghost recipes sent from the server while navigating (ex. when bulk crafting runs out of ingredients), so they don't replace the selected one.
     */
    @Inject(method = "fillGhostRecipe(Lnet/minecraft/world/item/crafting/display/RecipeDisplay;)V", at = @At("HEAD"), cancellable = true)
    private void ignoreServerGhostRecipe(RecipeDisplay recipe, CallbackInfo ci) {
        if (modEnabled() && gui().recipeNavigator && !this.navigatorFillingGhost && !this.navigatorPaused && this.isNavigatorOpen()) {
            ci.cancel();
        }
    }

    /**
     * Updates which ingredients the player has for the displayed ghost recipe, from either Recipe Navigator or clicking on a recipe.
     */
    @Inject(method = "extractGhostRecipe", at = @At("HEAD"))
    private void updateAvailableGhostSlots(GuiGraphicsExtractor graphics, int xOffset, int yOffset, boolean isResultSlotBig, CallbackInfo ci) {
        boolean craftable;
        if (this.navigatorShownRecipe != null) {
            craftable = this.navigatorShownCollection != null && this.navigatorShownCollection.isCraftable(this.navigatorShownRecipe);
        } else {
            craftable = this.lastRecipe != null && this.lastRecipeCollection != null && this.lastRecipeCollection.isCraftable(this.lastRecipe);
        }

        List<ItemStack> inventory = modEnabled()
                ? this.minecraft.player.getInventory().getNonEquipmentItems().stream().filter(Inventory::isUsableForCrafting).toList()
                : List.of();
        ((GhostIngredientFilter) this.ghostSlots).updateAvailableSlots(inventory, modEnabled() && craftable, this.menu instanceof AbstractFurnaceMenu);
    }

    /**
     * Clears the current Recipe Navigator ghost recipe when the recipe book is closed.
     */
    @Inject(method = "setVisible", at = @At("TAIL"))
    private void clearNavigatorOnClose(boolean visible, CallbackInfo ci) {
        if (visible) {
            return;
        }

        // Clicked ghost recipes stay displayed after closing the recipe book, just like vanilla
        if (this.navigatorQuery.isEmpty() && this.navigatorManual && this.navigatorChosen != null && this.navigatorChosen.entry().id().equals(this.navigatorShownRecipe)) {
            this.navigatorShownRecipe = null;
        } else {
            this.clearNavigatorRecipe();
        }

        // Start cycling again from the same recipe the next time the recipe book is opened
        this.navigatorHolding = true;
        this.navigatorUsingArrowKeys = false;
        this.navigatorManual = false;
        this.navigatorBrowsing = false;
        this.navigatorChosen = null;
        this.navigatorSelected = null;
    }

    /**
     * Selects a recipe when it's input normally (ex. left-clicking on it), so that it can be crafted with enter.
     * <p>Stops cycling if an uncraftable recipe outside of the navigator is input, so its own ghost recipe isn't replaced.</p>
     */
    @Inject(method = "tryPlaceRecipe", at = @At("HEAD"))
    private void selectPlacedRecipe(RecipeCollection collection, RecipeDisplayId recipe, boolean useMaxItems, CallbackInfo ci) {
        for (int i = 0; i < this.navigatorRecipes.size(); i++) {
            if (this.navigatorRecipes.get(i).entry().id().equals(recipe)) {
                this.chooseNavigatorRecipe(i);
                this.navigatorDirty = true; // The ghost recipe is cleared when inputting a recipe
                return;
            }
        }

        if (!collection.isCraftable(recipe)) {
            this.navigatorPaused = true;
            this.navigatorShownRecipe = null;
            this.navigatorSelected = null;
        }
    }

    /**
     * Takes the crafted result, once the server has input the ingredients.
     */
    @Inject(method = "tick", at = @At("TAIL"))
    private void takeNavigatorResult(CallbackInfo ci) {
        if (this.navigatorLockTicks > 0) {
            this.navigatorLockTicks--;
        }

        if (this.navigatorHoldTicks > 0) {
            this.navigatorHoldTicks--;
        }

        if (this.navigatorCraftTicks <= 0) {
            return;
        }

        this.navigatorCraftTicks--;

        // The server sends the result before the ingredients, so the result is up to date once the ingredients are present
        if (this.menu instanceof AbstractCraftingMenu craftingMenu
                && craftingMenu.getInputGridSlots().stream().anyMatch(Slot::hasItem)
                && craftingMenu.getResultSlot().hasItem()) {
            this.navigatorCraftTicks = 0;
            if (this.navigatorBulkRecipe != null) {
                SlotClickedEvents.startBulkCraftTask(this.menu.containerId, this.navigatorBulkRecipe);
            } else {
                this.quickMoveSlot(craftingMenu.getResultSlot());
            }
        }
    }

    /**
     * @return if the mouse is over the search bar or the recipe book toggle button, which can both be used to navigate recipes.
     */
    @Unique
    private boolean isMouseOverNavigator(double mouseX, double mouseY) {
        if (this.searchBox != null && isMouseOverWidget(this.searchBox, mouseX, mouseY)) {
            return true;
        }

        return getScreen() instanceof RecipeBookToggleGetter screen
                && screen.getRecipeBookToggler() instanceof AbstractWidget toggleButton
                && isMouseOverWidget(toggleButton, mouseX, mouseY);
    }

    /**
     * Moves to the next or previous recipe button, even if nothing is searched.
     *
     * @return {@code true} if there are any recipes to navigate.
     */
    @Unique
    private boolean moveNavigator(boolean next) {
        if (this.navigatorRecipes.isEmpty()) {
            return false;
        }

        this.moveNavigatorButton(next);
        return true;
    }

    /**
     * Moves to the first recipe of the next or previous recipe button.
     */
    @Unique
    private void moveNavigatorButton(boolean next) {
        List<RecipeCollection> buttons = this.navigatorRecipes.stream().map(NavigatorRecipe::collection).distinct().toList();
        int current = buttons.indexOf(this.navigatorRecipes.get(this.getSelectedNavigatorIndex()).collection());
        RecipeCollection target = buttons.get(Math.floorMod(current + (next ? 1 : -1), buttons.size()));
        this.browseNavigatorRecipe(this.getNavigatorIndexes(target).getFirst());
    }

    /**
     * Moves to the next or previous recipe inside a recipe button, or to its first recipe if the button isn't selected yet.
     */
    @Unique
    private void moveNavigatorInsideButton(RecipeCollection collection, boolean next) {
        List<Integer> indexes = this.getNavigatorIndexes(collection);
        if (indexes.isEmpty()) {
            return;
        }

        int current = this.navigatorSelected == null ? -1 : indexes.indexOf(this.getSelectedNavigatorIndex());
        this.browseNavigatorRecipe(current < 0
                ? indexes.getFirst()
                : indexes.get(Math.floorMod(current + (next ? 1 : -1), indexes.size())));
    }

    /**
     * @return the index of the selected recipe, which can be different from the chosen recipe when hovering over another one.
     */
    @Unique
    private int getSelectedNavigatorIndex() {
        int index = this.navigatorSelected == null || this.navigatorJustChosen ? -1 : this.findNavigatorIndex(this.navigatorSelected.entry().id());
        return index >= 0 ? index : Math.min(this.navigatorIndex, this.navigatorRecipes.size() - 1);
    }

    /**
     * @return the index of a navigator recipe with a matching id, or {@code -1} if there isn't one.
     */
    @Unique
    private int findNavigatorIndex(RecipeDisplayId id) {
        for (int i = 0; i < this.navigatorRecipes.size(); i++) {
            if (this.navigatorRecipes.get(i).entry().id().equals(id)) {
                return i;
            }
        }

        return -1;
    }

    /**
     * @return the index of the recipe being hovered over, or {@code -1} if the chosen recipe should be displayed instead.
     */
    @Unique
    private int getHoveredNavigatorIndex() {
        this.updateIgnoredHover();
        NavigatorRecipe hovered = this.getActiveHoveredRecipe();
        return hovered == null ? -1 : this.findNavigatorIndex(hovered.entry().id());
    }

    /**
     * Ignores the recipe button or variant under the mouse after choosing a recipe, until the mouse leaves it.
     * <p>Choosing a recipe takes priority over whatever is under the mouse (ex. using the arrow keys, or the button behind a closed recipe overlay).</p>
     */
    @Unique
    private void updateIgnoredHover() {
        NavigatorRecipe hovered = this.getHoveredRecipe();
        Object target = this.overlay.isVisible()
                ? (hovered == null ? null : hovered.entry().id())
                : this.getHoveredRecipeButton();

        if (this.navigatorJustChosen) {
            this.navigatorJustChosen = false;
            this.navigatorIgnoredHover = target;
        } else if (target == null || !target.equals(this.navigatorIgnoredHover)) {
            this.navigatorIgnoredHover = null;
        }
    }

    /**
     * @return the hovered recipe, or {@code null} if the chosen recipe should be displayed instead.
     */
    @Unique
    @Nullable
    private NavigatorRecipe getActiveHoveredRecipe() {
        if (this.navigatorJustChosen || this.navigatorIgnoredHover != null) {
            return null;
        }

        NavigatorRecipe hovered = this.getHoveredRecipe();
        if (hovered == null || this.overlay.isVisible()) {
            return hovered;
        }

        // Keep the chosen variant when hovering over its own button
        return this.navigatorManual && this.navigatorChosen != null && this.navigatorChosen.collection() == hovered.collection() ? null : hovered;
    }

    /**
     * @return the indexes of all navigator recipes inside a recipe button.
     */
    @Unique
    private List<Integer> getNavigatorIndexes(RecipeCollection collection) {
        return IntStream.range(0, this.navigatorRecipes.size())
                .filter(i -> this.navigatorRecipes.get(i).collection() == collection)
                .boxed()
                .toList();
    }

    /**
     * Moves to a recipe by scrolling or using the arrow keys. Automatic cycling continues afterward, unless a recipe was already clicked.
     */
    @Unique
    private void browseNavigatorRecipe(int index) {
        boolean clicked = this.navigatorManual;
        this.chooseNavigatorRecipe(index);
        this.navigatorManual = clicked;
        this.navigatorBrowsing = !clicked;
        this.navigatorHoldTicks = 0;
    }

    /**
     * Chooses a recipe, and stops automatic cycling.
     */
    @Unique
    private void chooseNavigatorRecipe(int index) {
        this.navigatorIndex = index;
        this.navigatorChosen = this.navigatorRecipes.get(index);
        this.navigatorJustChosen = true;
        this.navigatorBrowsing = false;
        this.navigatorManual = true;
        this.navigatorPaused = false;
        this.time = 0.0F; // Start from the first ingredient of the new recipe
    }

    /**
     * Quick moves a slot directly, so that bulk crafting isn't triggered by clicking on the result slot.
     */
    @Unique
    private void quickMoveSlot(Slot slot) {
        this.minecraft.gameMode.handleContainerInput(this.menu.containerId, slot.index, 0, ContainerInput.QUICK_MOVE, this.minecraft.player);
    }

    /**
     * @return if the focused variant in the recipe overlay is the selected recipe, and its ingredients are already in the crafting slots.
     */
    @Unique
    private boolean isFocusedVariantPlaced() {
        return this.navigatorSelected != null
                && this.overlay.getFocused() instanceof OverlayRecipeButtonAccessor variant
                && variant.getRecipe().equals(this.navigatorSelected.entry().id())
                && this.hasItemsInCraftingSlots();
    }

    /**
     * @return the recipe that the mouse is hovering over, from either a recipe button or the recipe overlay.
     */
    @Unique
    @Nullable
    private NavigatorRecipe getHoveredRecipe() {
        if (this.overlay.isVisible()) {
            RecipeDisplayId variant = this.getClickedVariant(
                    this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow()),
                    this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow())
            );
            RecipeButton opener = this.overlay.getOpener();
            return variant == null || opener == null ? null : findRecipe(opener.getCollection(), variant);
        }

        RecipeButton button = this.getHoveredRecipeButton();
        if (button == null) {
            return null;
        }

        RecipeCollection collection = button.getCollection();
        // Use the displayed variant, or the first craftable variant if the displayed one can't be crafted
        RecipeDisplayId displayed = button.getCurrentRecipe();
        List<RecipeDisplayEntry> craftable = collection.getSelectedRecipes(RecipeCollection.CraftableStatus.CRAFTABLE);
        return collection.isCraftable(displayed) || craftable.isEmpty()
                ? findRecipe(collection, displayed)
                : new NavigatorRecipe(collection, craftable.getFirst());
    }

    /**
     * Focuses the search bar when searching, or nothing otherwise.
     * <p>Pressing tab or enter highlights the focused widget, which would be the recipe book toggle button after opening the recipe book with it.</p>
     */
    @Unique
    private void focusTargetRecipe() {
        Screen screen = getScreen();
        if (screen == null || this.overlay.isVisible()) {
            return;
        }

        if (this.navigatorQuery.isEmpty()) {
            screen.setFocused(null);
        } else if (screen instanceof AbstractRecipeBookScreen<?> recipeBookScreen) {
            GuiHelper.focusRecipeBookSearchBox(recipeBookScreen);
        }
    }

    /**
     * @return the recipe button that the mouse is hovering over.
     */
    @Unique
    @Nullable
    private RecipeButton getHoveredRecipeButton() {
        double mouseX = this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
        double mouseY = this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
        for (RecipeButton button : ((RecipeBookPageAccessor) this.recipeBookPage).getButtons()) {
            if (button.isVisible() && isMouseOverWidget(button, mouseX, mouseY)) {
                return button;
            }
        }

        return null;
    }

    /**
     * @return the recipe with a matching id inside a recipe button.
     */
    @Unique
    @Nullable
    private static NavigatorRecipe findRecipe(RecipeCollection collection, RecipeDisplayId id) {
        for (RecipeDisplayEntry entry : collection.getRecipes()) {
            if (entry.id().equals(id)) {
                return new NavigatorRecipe(collection, entry);
            }
        }

        return null;
    }

    /**
     * @return if a recipe can be input right now.
     */
    @Unique
    private boolean canPlaceTargetRecipe(@Nullable NavigatorRecipe target) {
        if (this.navigatorLockTicks > 0) {
            this.navigatorLockTicks = NAVIGATOR_LOCK_TICKS; // Stay locked until the player stops pressing keys
            return false;
        }

        return this.navigatorCraftTicks <= 0
                && !SlotClickedEvents.isBulkCraftTaskActive()
                && target != null
                && target.collection().isCraftable(target.entry().id());
    }

    /**
     * Inputs the ingredients of a recipe, which also stays selected from {@link #selectPlacedRecipe}.
     */
    @Unique
    private void placeTargetRecipe(NavigatorRecipe target, boolean useMaxItems) {
        AbstractWidget.playButtonClickSound(this.minecraft.getSoundManager());
        this.tryPlaceRecipe(target.collection(), target.entry().id(), useMaxItems);
    }

    /**
     * Selects a recipe, and turns to the page that it's on.
     */
    @Unique
    private void selectNavigatorRecipe(NavigatorRecipe recipe) {
        boolean changed = this.navigatorSelected == null || !this.navigatorSelected.entry().id().equals(recipe.entry().id());
        this.navigatorSelected = recipe;
        if (!changed) {
            return;
        }

        this.turnToPage(recipe.collection());
    }

    /**
     * Turns to the page that a recipe button is on.
     */
    @Unique
    private void turnToPage(RecipeCollection collection) {
        RecipeBookPageAccessor page = (RecipeBookPageAccessor) this.recipeBookPage;
        int collectionIndex = page.getRecipeCollections().indexOf(collection);
        if (collectionIndex >= 0) {
            page.setCurrentPage(collectionIndex / RecipeBookPage.ITEMS_PER_PAGE);
            page.invokeUpdateButtonsForPage();
        }
    }

    /**
     * @return the index of the first recipe on the current page if it isn't the selected recipe's page anymore, or {@code -1} if the page wasn't turned.
     */
    @Unique
    private int getTurnedPageIndex() {
        if (this.navigatorSelected == null) {
            return -1;
        }

        RecipeBookPageAccessor page = (RecipeBookPageAccessor) this.recipeBookPage;
        List<RecipeCollection> collections = page.getRecipeCollections();
        int selected = collections.indexOf(this.navigatorSelected.collection());
        int start = page.getCurrentPageIndex() * RecipeBookPage.ITEMS_PER_PAGE;
        if (selected < 0 || start >= collections.size() || selected / RecipeBookPage.ITEMS_PER_PAGE == page.getCurrentPageIndex()) {
            return -1;
        }

        List<Integer> indexes = this.getNavigatorIndexes(collections.get(start));
        return indexes.isEmpty() ? -1 : indexes.getFirst();
    }

    /**
     * @return the index of the recipe that automatic cycling is currently on, which loops around the current page instead of turning to the next one.
     */
    @Unique
    private int getCycledNavigatorIndex() {
        int cycleStart = Math.min(this.navigatorCycleStart, this.navigatorRecipes.size() - 1);
        RecipeBookPageAccessor page = (RecipeBookPageAccessor) this.recipeBookPage;
        List<RecipeCollection> collections = page.getRecipeCollections();

        // Nothing is selected yet after searching or opening the recipe book, so use the page of the starting recipe
        int pageIndex = this.navigatorSelected == null
                ? Math.max(collections.indexOf(this.navigatorRecipes.get(cycleStart).collection()), 0) / RecipeBookPage.ITEMS_PER_PAGE
                : page.getCurrentPageIndex();
        int pageStart = pageIndex * RecipeBookPage.ITEMS_PER_PAGE;
        if (pageStart >= collections.size()) {
            return cycleStart;
        }

        // Recipes are in the same order as their buttons, so a page is always a single range of recipes
        int pageEnd = pageStart + RecipeBookPage.ITEMS_PER_PAGE;
        RecipeCollection firstButton = collections.get(pageStart);
        RecipeCollection nextPageButton = pageEnd < collections.size() ? collections.get(pageEnd) : null;
        int first = -1;
        int end = this.navigatorRecipes.size();
        for (int i = 0; i < this.navigatorRecipes.size(); i++) {
            RecipeCollection collection = this.navigatorRecipes.get(i).collection();
            if (first < 0 && collection == firstButton) {
                first = i;
            } else if (collection == nextPageButton) {
                end = i;
                break;
            }
        }

        if (first < 0) {
            return cycleStart;
        }

        int cycles = (int) (this.time / NAVIGATOR_CYCLE_TICKS);
        return first + Math.floorMod(cycleStart - first + cycles, end - first);
    }

    /**
     * @return if the recipe book is open.
     */
    @Unique
    private boolean isNavigatorOpen() {
        return this.book != null && this.book.isOpen(this.menu.getRecipeBookType());
    }

    /**
     * @return if the mouse is over a widget. Vanilla's check fails if the last input was from the keyboard (ex. scrolling right after typing).
     */
    @Unique
    private static boolean isMouseOverWidget(AbstractWidget widget, double mouseX, double mouseY) {
        return mouseX >= widget.getX()
                && mouseX < widget.getX() + widget.getWidth()
                && mouseY >= widget.getY()
                && mouseY < widget.getY() + widget.getHeight();
    }

    /**
     * Clears the ghost recipe, only if it was displayed by Recipe Navigator.
     */
    @Unique
    private void clearNavigatorRecipe() {
        if (this.navigatorShownRecipe != null) {
            this.ghostSlots.clear();
            this.navigatorShownRecipe = null;
        }
    }

    /**
     * @return if any real items are in the crafting slots, excluding furnace fuel.
     */
    @Unique
    private boolean hasItemsInCraftingSlots() {
        for (Slot slot : this.menu.slots) {
            boolean isFuelSlot = this.menu instanceof AbstractFurnaceMenu && slot.index == AbstractFurnaceMenu.FUEL_SLOT;
            if (!isFuelSlot && slot.hasItem() && this.isCraftingSlot(slot)) {
                return true;
            }
        }

        return false;
    }

    /**
     * @return if the player has an ingredient that can be used for crafting.
     */
    @Unique
    private boolean hasIngredient(ItemStack ingredient) {
        for (ItemStack stack : this.minecraft.player.getInventory().getNonEquipmentItems()) {
            if (ItemStack.isSameItem(stack, ingredient) && Inventory.isUsableForCrafting(stack)) {
                return true;
            }
        }

        return false;
    }
}