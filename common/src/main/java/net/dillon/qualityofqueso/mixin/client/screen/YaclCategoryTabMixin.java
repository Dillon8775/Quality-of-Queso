package net.dillon.qualityofqueso.mixin.client.screen;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.gui.YACLScreen;
import net.dillon.qualityofqueso.config.FogCategory;
import net.dillon.qualityofqueso.config.FovEffectsCategory;
import net.dillon.qualityofqueso.mixin.client.accessor.YaclCategoryTabAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(YACLScreen.CategoryTab.class)
public class YaclCategoryTabMixin {

    /**
     * Ensures that the Fov effects category is disabled if fov modification is not allowed.
     */
    @Inject(method = "getTabTitle", at = @At("RETURN"), cancellable = true)
    private void qoq$hideDebugCategory(CallbackInfoReturnable<Component> cir) {
        YaclCategoryTabAccessor accessor = (YaclCategoryTabAccessor) this;

        if (!FovEffectsCategory.allowed && this.categoryEquals(accessor, FovEffectsCategory.create())) {
            this.applyStrikethrough(cir);
        }

        if (!FogCategory.allowed && this.categoryEquals(accessor, FogCategory.create())) {
            this.applyStrikethrough(cir);
        }
    }

    /**
     * @return if a category is equal to a created category.
     */
    @Unique
    private boolean categoryEquals(YaclCategoryTabAccessor accessor, ConfigCategory category) {
        return accessor.getCategory().name().equals(category.name());
    }

    /**
     * @return strikethrough text.
     */
    @Unique
    private void applyStrikethrough(CallbackInfoReturnable<Component> cir) {
        cir.setReturnValue(
                cir.getReturnValue().copy()
                        .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.STRIKETHROUGH)
        );
    }
}