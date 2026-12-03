package net.dillon.qualityofqueso.mixin.client.accessor;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.gui.YACLScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(YACLScreen.CategoryTab.class)
public interface YaclCategoryTabAccessor {
    @Accessor("category")
    ConfigCategory getCategory();
}