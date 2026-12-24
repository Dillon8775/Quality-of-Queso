package net.dillon.qualityofqueso.mixin.client.screen;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.dillon.dillonlib.client.component.builder.TextureBuilder;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.mixin.client.accessor.RecipeBookComponentAccessor;
import net.dillon.qualityofqueso.util.recipe.NavigatorRecipe;
import net.dillon.qualityofqueso.util.recipe.RecipeNavigator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

import static net.dillon.dillonlib.task.ClientTasks.getScreen;
import static net.dillon.qualityofqueso.helper.MethodHelper.getRecipeBookComponent;
import static net.dillon.qualityofqueso.helper.MethodHelper.getSearchBoxInsideRecipeBook;
import static net.dillon.qualityofqueso.helper.ModConstants.NAVIGATOR_PREFIX;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

@Mixin(RecipeButton.class)
public abstract class RecipeButtonMixin extends AbstractWidget {
    @Shadow
    public abstract RecipeDisplayId getCurrentRecipe();
    @Shadow
    private RecipeCollection collection;

    public RecipeButtonMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    /**
     * Highlights the recipe selected by Recipe Navigator, as if it was hovered.
     */
    @ModifyExpressionValue(method = "extractContents", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeButton;isHighlighted()Z"))
    private boolean highlightNavigatorRecipe(boolean original) {
        if (!client().gui().recipeNavigator) {
            return original;
        }

        return original || this.getNavigator() != null;
    }

    /**
     * Makes buttons with multiple recipes display the exact recipe selected by Recipe Navigator, instead of cycling.
     */
    @ModifyExpressionValue(method = {"getCurrentRecipe", "getDisplayStack"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/SlotSelectTime;currentIndex()I"))
    private int displayNavigatorRecipe(int original) {
        RecipeNavigator navigator = this.getNavigator();
        if (!client().gui().recipeNavigator || navigator == null) {
            return original;
        }

        RecipeDisplayId selected = navigator.getSelectedNavigatorRecipe().entry().id();
        List<RecipeDisplayEntry> recipes = this.collection.getSelectedRecipes(navigator.isNavigatingCraftableOnly()
                ? RecipeCollection.CraftableStatus.CRAFTABLE
                : RecipeCollection.CraftableStatus.ANY);
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).id().equals(selected)) {
                return i;
            }
        }

        return original;
    }

    /**
     * @return the current {@link RecipeNavigator}, only if its selected recipe belongs to this button.
     */
    @Unique
    @Nullable
    private RecipeNavigator getNavigator() {
        if (!modEnabled() || !(getScreen() instanceof AbstractRecipeBookScreen<?> recipeBookScreen)) {
            return null;
        }

        RecipeNavigator navigator = (RecipeNavigator) getRecipeBookComponent(recipeBookScreen);
        NavigatorRecipe selected = navigator.getSelectedNavigatorRecipe();
        return selected != null && selected.collection() == this.collection ? navigator : null;
    }

    /**
     * Renders a selected sprite over top of a selected recipe, when bulk crafting.
     */
    @Inject(method = "extractContents", at = @At("TAIL"))
    private void extractSelectedRecipe(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!modEnabled()
                || !(getScreen() instanceof AbstractRecipeBookScreen<?> recipeBookScreen)
                || !client().management().bulkCrafting
                || client().display().hideBulkCraft
        ) {
            return;
        }

        // Draw bulk overlay texture
        RecipeDisplayId selectedRecipe = ((RecipeBookComponentAccessor) getRecipeBookComponent(recipeBookScreen)).getLastRecipe();
        if (selectedRecipe == null || !this.getCurrentRecipe().equals(selectedRecipe)) {
            return;
        }

        TextureBuilder.create(graphics, ModConstants.SELECTED_RECIPE, this.getX(), this.getY(), this.width, this.height)
                .buildAndBlit(true);
    }

    @Override
    protected void handleCursor(GuiGraphicsExtractor graphics) {
        if (this.isHovered()
                && modEnabled()
                && client().gui().recipeNavigator
                && client().gui().enhancedCursor
                && getScreen() instanceof AbstractRecipeBookScreen<?> recipeBookScreen
                && getSearchBoxInsideRecipeBook(recipeBookScreen) != null
                && getSearchBoxInsideRecipeBook(recipeBookScreen).getValue().startsWith(NAVIGATOR_PREFIX)
        ) {
            // Draw scrolling cursor for recipe navigator
            graphics.requestCursor(CursorTypes.RESIZE_NS);
        } else {
            super.handleCursor(graphics);
        }
    }
}