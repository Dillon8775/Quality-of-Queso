package net.dillon.qualityofqueso.mixin.client.util;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.dillon.qualityofqueso.util.recipe.RecipeNavigator;
import net.minecraft.client.InputType;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static net.dillon.dillonlib.task.ClientTasks.getScreen;
import static net.dillon.qualityofqueso.helper.MethodHelper.getRecipeBookComponent;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {

    /**
     * Keeps the hovered widget and its tooltip active when navigating recipes with the arrow keys.
     * <p>Vanilla stops hovering over widgets after both pressing and releasing an arrow key, and displays the focused widget's tooltip instead. The third call is for arrow keys.</p>
     */
    @WrapWithCondition(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setLastInputType(Lnet/minecraft/client/InputType;)V", ordinal = 2))
    private boolean keepHoveringRecipeNavigator(Minecraft minecraft, InputType inputType, @Local(argsOnly = true) KeyEvent event) {
        if (!(event.isLeft() || event.isRight()) || event.hasShiftDown() || event.hasControlDown()) {
            return true;
        }

        return !(getScreen() instanceof AbstractRecipeBookScreen<?> recipeBookScreen)
                || !((RecipeNavigator) getRecipeBookComponent(recipeBookScreen)).isNavigatorHovered();
    }
}