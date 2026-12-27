package net.dillon.qualityofqueso.util.recipe;

import com.mojang.blaze3d.platform.cursor.CursorType;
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
     * Selects the next or previous recipe button when scrolling over the recipe book search bar or toggle button, even if nothing is searched.
     * Scrolling over a recipe button navigates the recipes inside of it instead.
     *
     * @return {@code true} if a recipe was navigated.
     */
    boolean scrollNavigator(double mouseX, double mouseY, double scrollY);

    /**
     * Selects the next or previous recipe button when pressing the arrow keys, while searching or hovering over the recipe book search bar or toggle button.
     *
     * @return {@code true} if Recipe Navigator is in use, and the key press should be consumed.
     */
    boolean arrowNavigator(boolean next);

    /**
     * @return if the mouse is over the recipe book search bar or toggle button, which allows the arrow keys to navigate recipes.
     */
    boolean isNavigatorHovered();

    /**
     * @return the cursor to display over the search bar and toggle button, which depends on if the player last scrolled or used the arrow keys.
     */
    CursorType getNavigatorCursor();

    /**
     * Inputs the ingredients of the selected recipe, if it can be crafted.
     *
     * @return {@code true} if Recipe Navigator is in use, and the key press should be consumed.
     */
    boolean placeNavigatorRecipe(boolean useMaxItems);

    /**
     * Crafts the selected recipe and moves the result into the inventory.
     * <p>Bulk crafting takes priority over {@code useMaxItems}, and works even if the bulk crafting option is disabled.</p>
     *
     * @param useMaxItems crafts as many as possible, up to a full stack of ingredients. Otherwise, only crafts once.
     * @param bulkCraft   crafts all available resources.
     * @param repeat      if the key is being held, which is consumed without crafting again.
     * @return {@code true} if Recipe Navigator is in use, and the key press should be consumed.
     */
    boolean craftNavigatorRecipe(boolean useMaxItems, boolean bulkCraft, boolean repeat);
}