package net.dillon.qualityofqueso.mixin.client.screen;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.dillon.qualityofqueso.event.management.SlotClickedEvents;
import net.dillon.qualityofqueso.mixin.client.accessor.RecipeBookPageAccessor;
import net.dillon.qualityofqueso.util.recipe.GhostIngredientFilter;
import net.dillon.qualityofqueso.util.recipe.NavigatorRecipe;
import net.dillon.qualityofqueso.util.recipe.RecipeNavigator;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.*;
import net.minecraft.client.input.KeyEvent;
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

import static net.dillon.qualityofqueso.helper.ModConstants.NAVIGATOR_PREFIX;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentMixin implements RecipeNavigator {
    /// Must match the vanilla ghost ingredient speed, so that recipes and ingredients change together
    @Unique
    private static final float NAVIGATOR_CYCLE_TICKS = 30.0F;
    @Unique
    private static final int NAVIGATOR_CRAFT_TIMEOUT_TICKS = 40;
    @Unique
    private static final int NAVIGATOR_LOCK_TICKS = 10;

    @Shadow
    protected Minecraft minecraft;
    @Shadow
    @Nullable
    public EditBox searchBox;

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
    private NavigatorRecipe navigatorSelected; // The recipe currently highlighted in the recipe book
    @Unique
    private int navigatorIndex;
    @Unique
    private boolean navigatorManual; // Determines if the player chose the recipe, which stops automatic cycling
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
        if (scrollY == 0 || this.navigatorRecipes.isEmpty() || !this.isNavigatorOpen()) {
            return false;
        }

        if (this.searchBox != null && isMouseOverWidget(this.searchBox, mouseX, mouseY)) {
            this.moveNavigatorButton(scrollY < 0);
            return true;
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
        if (this.navigatorQuery.isEmpty() || !this.isNavigatorOpen() || this.searchBox == null || !this.searchBox.isFocused()) {
            return false;
        }

        if (!this.navigatorRecipes.isEmpty()) {
            this.moveNavigatorButton(next);
        }

        return true;
    }

    @Override
    public boolean placeNavigatorRecipe(boolean useMaxItems) {
        if (this.navigatorQuery.isEmpty() || !this.isNavigatorOpen() || this.minecraft.player.isSpectator()) {
            return false;
        }

        if (this.canPlaceNavigatorRecipe()) {
            this.placeSelectedRecipe(useMaxItems);
        }

        return true;
    }

    @Override
    public boolean craftNavigatorRecipe(boolean useMaxItems, boolean repeat) {
        if (this.navigatorQuery.isEmpty() || !this.isNavigatorOpen() || this.minecraft.player.isSpectator()
                || this.searchBox == null || !this.searchBox.isFocused()) {
            return false;
        }

        // Only craft once per key press, even if the key is held
        if (repeat || !this.canPlaceNavigatorRecipe()) {
            return true;
        }

        // Furnaces can't craft instantly, so only input the ingredients
        if (!(this.menu instanceof AbstractCraftingMenu craftingMenu)) {
            this.placeSelectedRecipe(useMaxItems);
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
            boolean bulkCraft = !useMaxItems && SlotClickedEvents.isBulkCraftingEnabled();
            this.navigatorBulkRecipe = bulkCraft ? this.navigatorSelected.entry().id() : null;
            this.placeSelectedRecipe(useMaxItems || bulkCraft);
            this.navigatorCraftTicks = NAVIGATOR_CRAFT_TIMEOUT_TICKS;
        }

        return true;
    }

    /**
     * Updates tabs accordingly when removing the shift from the recipe book.
     */
    @ModifyArg(method = "initVisuals", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;setPosition(II)V"), index = 0)
    private int changeRecipeBookTabButtonPosition(int original) {
        return client().gui().noRecipeBookShift ? original - 77 : original;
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
     * Removes the Recipe Navigator prefix, so that the recipe book searches for the actual query.
     */
    @ModifyExpressionValue(method = "updateCollections", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;getValue()Ljava/lang/String;"))
    private String modifySearchQuery(String value) {
        return modEnabled()
                && client().gui().recipeNavigator
                && value.startsWith(NAVIGATOR_PREFIX)
                ? value.substring(NAVIGATOR_PREFIX.length()).strip()
                : value;
    }

    /**
     * Collects all recipes for Recipe Navigator. Called whenever the query, filter, tab or inventory changes.
     */
    @Inject(method = "updateCollections", at = @At("TAIL"))
    private void updateNavigatorRecipes(boolean resetPage, boolean isFiltering, CallbackInfo ci) {
        if (!client().gui().recipeNavigator) {
            return;
        }

        String text = this.searchBox == null ? "" : this.searchBox.getValue();
        String query = modEnabled() && text.startsWith(NAVIGATOR_PREFIX) ? text.substring(NAVIGATOR_PREFIX.length()).strip() : "";

        // Start from the first recipe again if the query or filter changed
        if (!query.equals(this.navigatorQuery) || isFiltering != this.navigatorCraftableOnly) {
            this.navigatorQuery = query;
            this.navigatorCraftableOnly = isFiltering;
            this.navigatorPaused = false;
            this.navigatorManual = false;
            this.navigatorSelected = null;
            if (!query.isEmpty()) {
                this.time = 0.0F; // Restart the vanilla timer, so that the first recipe is displayed for a full cycle
            }
        }

        if (query.isEmpty()) {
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
        if (this.navigatorManual && this.navigatorSelected != null) {
            boolean found = false;
            for (int i = 0; i < this.navigatorRecipes.size(); i++) {
                if (this.navigatorRecipes.get(i).entry().id().equals(this.navigatorSelected.entry().id())) {
                    this.navigatorIndex = i;
                    found = true;
                    break;
                }
            }

            if (!found) {
                this.navigatorLockTicks = NAVIGATOR_LOCK_TICKS;
            }
        }

        this.navigatorDirty = true;
    }

    /**
     * Cycles through all Recipe Navigator ghost recipes.
     */
    @Inject(method = "update", at = @At("TAIL"))
    private void cycleNavigatorRecipes(DeltaTracker deltaTracker, CallbackInfo ci) {
        if (!client().gui().recipeNavigator || this.navigatorPaused) {
            return;
        }

        boolean hasItems = this.hasItemsInCraftingSlots();
        if (!modEnabled() || !this.isNavigatorOpen() || this.navigatorRecipes.isEmpty() || (hasItems && !this.navigatorManual)) {
            this.clearNavigatorRecipe();
            this.navigatorSelected = null;
            return;
        }

        this.navigatorIndex = this.navigatorManual
                ? Math.min(this.navigatorIndex, this.navigatorRecipes.size() - 1)
                : (int) (this.time / NAVIGATOR_CYCLE_TICKS) % this.navigatorRecipes.size();
        this.selectNavigatorRecipe(this.navigatorRecipes.get(this.navigatorIndex));

        // Never display a ghost recipe over top of real items
        if (hasItems) {
            this.clearNavigatorRecipe();
            return;
        }

        RecipeDisplayEntry recipe = this.navigatorSelected.entry();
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
        this.navigatorDirty = false;
    }

    /**
     * Ignores ghost recipes sent from the server while navigating (ex. when bulk crafting runs out of ingredients), so they don't replace the selected one.
     */
    @Inject(method = "fillGhostRecipe(Lnet/minecraft/world/item/crafting/display/RecipeDisplay;)V", at = @At("HEAD"), cancellable = true)
    private void ignoreServerGhostRecipe(RecipeDisplay recipe, CallbackInfo ci) {
        if (modEnabled() && client().gui().recipeNavigator && !this.navigatorFillingGhost && !this.navigatorPaused && !this.navigatorQuery.isEmpty() && this.isNavigatorOpen()) {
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
            craftable = this.navigatorSelected != null && this.navigatorSelected.collection().isCraftable(this.navigatorShownRecipe);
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
        if (!visible) {
            this.clearNavigatorRecipe();
        }
    }

    /**
     * Stops cycling if the player manually selects an uncraftable recipe, so its own ghost recipe isn't replaced.
     */
    @Inject(method = "tryPlaceRecipe", at = @At("HEAD"))
    private void pauseNavigator(RecipeCollection collection, RecipeDisplayId recipe, boolean useMaxItems, CallbackInfo ci) {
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
     * Moves to the first recipe of the next or previous recipe button.
     */
    @Unique
    private void moveNavigatorButton(boolean next) {
        List<RecipeCollection> buttons = this.navigatorRecipes.stream().map(NavigatorRecipe::collection).distinct().toList();
        int current = buttons.indexOf(this.navigatorRecipes.get(Math.min(this.navigatorIndex, this.navigatorRecipes.size() - 1)).collection());
        RecipeCollection target = buttons.get(Math.floorMod(current + (next ? 1 : -1), buttons.size()));
        this.chooseNavigatorRecipe(this.getNavigatorIndexes(target).getFirst());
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

        int current = this.navigatorSelected == null ? -1 : indexes.indexOf(this.navigatorIndex);
        this.chooseNavigatorRecipe(current < 0
                ? indexes.getFirst()
                : indexes.get(Math.floorMod(current + (next ? 1 : -1), indexes.size())));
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
     * Chooses a recipe, and stops automatic cycling.
     */
    @Unique
    private void chooseNavigatorRecipe(int index) {
        this.navigatorIndex = index;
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
     * @return if the selected recipe can be input right now.
     */
    @Unique
    private boolean canPlaceNavigatorRecipe() {
        if (this.navigatorLockTicks > 0) {
            this.navigatorLockTicks = NAVIGATOR_LOCK_TICKS; // Stay locked until the player stops pressing keys
            return false;
        }

        return this.navigatorCraftTicks <= 0
                && !SlotClickedEvents.isBulkCraftTaskActive()
                && this.navigatorSelected != null
                && this.navigatorSelected.collection().isCraftable(this.navigatorSelected.entry().id());
    }

    /**
     * Inputs the ingredients of the selected recipe.
     */
    @Unique
    private void placeSelectedRecipe(boolean useMaxItems) {
        NavigatorRecipe selected = this.navigatorSelected;
        this.navigatorManual = true; // Keep this recipe selected, so that it can be input again
        AbstractWidget.playButtonClickSound(this.minecraft.getSoundManager());
        this.tryPlaceRecipe(selected.collection(), selected.entry().id(), useMaxItems);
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

        RecipeBookPageAccessor page = (RecipeBookPageAccessor) this.recipeBookPage;
        int collectionIndex = page.getRecipeCollections().indexOf(recipe.collection());
        if (collectionIndex >= 0) {
            page.setCurrentPage(collectionIndex / RecipeBookPage.ITEMS_PER_PAGE);
            page.invokeUpdateButtonsForPage();
        }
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