package net.dillon.qualityofqueso.util.recipe;

import net.minecraft.client.gui.components.events.GuiEventListener;

/**
 * A getter for accessing the recipe book's toggle button.
 */
public interface RecipeBookToggleGetter {
    GuiEventListener getRecipeBookToggler();
}