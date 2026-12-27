package net.dillon.qualityofqueso.mixin.client.hud;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.cursor.CursorType;
import net.dillon.qualityofqueso.util.recipe.RecipeBookToggleGetter;
import net.dillon.qualityofqueso.util.recipe.RecipeNavigator;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import static net.dillon.dillonlib.task.ClientTasks.getScreen;
import static net.dillon.qualityofqueso.helper.MethodHelper.getRecipeBookComponent;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetMixin {
    @Shadow
    public abstract boolean isHovered();

    /**
     * Stops the vanilla recipe book toggle button tooltip from replacing the Recipe Navigator tooltip.
     * <p>Tooltips of focused widgets always replace other tooltips, and the toggle button stays focused after opening the recipe book with it.</p>
     */
    @ModifyExpressionValue(method = "extractTooltipForNextRenderPass", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/AbstractWidget;isFocused()Z"))
    private boolean prioritizeRecipeNavigatorTooltip(boolean original) {
        if (!original
                || !this.isHovered()
                || !modEnabled()
                || !client().gui().recipeNavigator
                || !(getScreen() instanceof RecipeBookToggleGetter screen)
                || screen.getRecipeBookToggler() != (Object) this) {
            return original;
        }

        return false;
    }

    /**
     * Changes the cursor of the recipe book toggle button when the recipe book is open, since it can be used to navigate recipes.
     */
    @ModifyArg(method = "handleCursor", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;requestCursor(Lcom/mojang/blaze3d/platform/cursor/CursorType;)V"))
    private CursorType changeToggleButtonCursor(CursorType original) {
        if (!modEnabled()
                || !client().gui().recipeNavigator
                || !client().gui().enhancedCursor
                || !(getScreen() instanceof AbstractRecipeBookScreen<?> recipeBookScreen)
                || ((RecipeBookToggleGetter) recipeBookScreen).getRecipeBookToggler() != (Object) this
                || !getRecipeBookComponent(recipeBookScreen).isVisible()) {
            return original;
        }

        return ((RecipeNavigator) getRecipeBookComponent(recipeBookScreen)).getNavigatorCursor();
    }
}
