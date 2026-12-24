package net.dillon.qualityofqueso.util.recipe;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.jetbrains.annotations.Nullable;

/**
 * Implemented on {@link RecipeBookComponent} to control Recipe Navigator.
 */
public interface RecipeNavigator {

    /**
     * @return the currently selected recipe, or {@code null} if there is none.
     */
    @Nullable NavigatorRecipe getSelectedNavigatorRecipe();

    /**
     * @return if only craftable recipes are being navigated.
     */
    boolean isNavigatingCraftableOnly();

    /**
     * Selects the next or previous recipe button when scrolling over the recipe book search bar.
     * Scrolling over a recipe button navigates the recipes inside of it instead.
     *
     * @return {@code true} if a recipe was navigated.
     */
    boolean scrollNavigator(double mouseX, double mouseY, double scrollY);

    /**
     * Selects the next or previous recipe button when pressing the arrow keys, while the recipe book search bar is focused.
     *
     * @return {@code true} if Recipe Navigator is in use, and the key press should be consumed.
     */
    boolean arrowNavigator(boolean next);

    /**
     * Inputs the ingredients of the selected recipe, if it can be crafted.
     *
     * @return {@code true} if Recipe Navigator is in use, and the key press should be consumed.
     */
    boolean placeNavigatorRecipe(boolean useMaxItems);

    /**
     * Crafts the selected recipe and moves the result into the inventory, while the recipe book search bar is focused.
     * <p>If bulk crafting is enabled, all resources are crafted unless {@code useMaxItems} is {@code true}.</p>
     *
     * @param useMaxItems crafts as many as possible, up to a full stack of ingredients. Otherwise, only crafts once.
     * @param repeat      if the key is being held, which is consumed without crafting again.
     * @return {@code true} if Recipe Navigator is in use, and the key press should be consumed.
     */
    boolean craftNavigatorRecipe(boolean useMaxItems, boolean repeat);
}