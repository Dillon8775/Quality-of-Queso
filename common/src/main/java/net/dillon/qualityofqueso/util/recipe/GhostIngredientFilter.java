package net.dillon.qualityofqueso.util.recipe;

import net.minecraft.client.gui.screens.recipebook.GhostSlots;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/**
 * Implemented on {@link GhostSlots} to control how a ghost recipe is displayed.
 */
public interface GhostIngredientFilter {

    /**
     * Sets the filter used for ghost ingredients, or {@code null} to display every ingredient.
     */
    void setIngredientFilter(@Nullable Predicate<ItemStack> filter);

    /**
     * Updates which slots display a green background instead of red, based on the ingredients the player has.
     *
     * @param inventory the items that can be used as ingredients.
     * @param craftable if the player has all ingredients for the recipe.
     * @param usesFuel  if the recipe also requires fuel, which isn't included in {@code craftable}.
     */
    void updateAvailableSlots(List<ItemStack> inventory, boolean craftable, boolean usesFuel);
}