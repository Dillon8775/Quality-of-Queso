package net.dillon.qualityofqueso.mixin.client.accessor;

import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(RecipeBookPage.class)
public interface RecipeBookPageAccessor {
    @Accessor("recipeCollections")
    List<RecipeCollection> getRecipeCollections();

    @Accessor("buttons")
    List<RecipeButton> getButtons();

    @Accessor("currentPage")
    int getCurrentPageIndex();

    @Accessor("currentPage")
    void setCurrentPage(int page);

    @Invoker("updateButtonsForPage")
    void invokeUpdateButtonsForPage();
}
