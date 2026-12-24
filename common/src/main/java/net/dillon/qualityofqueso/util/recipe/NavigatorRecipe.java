package net.dillon.qualityofqueso.util.recipe;

import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;

/**
 * A recipe found by Recipe Navigator, and the recipe book collection (button) it belongs to.
 */
public record NavigatorRecipe(RecipeCollection collection, RecipeDisplayEntry entry) {
}
