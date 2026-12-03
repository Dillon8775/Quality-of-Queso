package net.dillon.qualityofqueso.util;

import net.dillon.dillonlib.core.DillonLibModConfigLibs;
import net.dillon.dillonlib.core.DillonLibModReferences;
import net.dillon.dillonlib.mixinplugin.MixinPluginUtil;
import net.dillon.dillonlib.mixinplugin.PredicateEntry;
import net.dillon.qualityofqueso.option.MixinOptions;
import net.dillon.qualityofqueso.platform.ModReferences;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class QualityOfQuesoMixinPlugin extends MixinPluginUtil {

    @Override
    public Logger logger() {
        return LoggerFactory.getLogger("Quality of Queso/Mixin");
    }

    @Override
    public String mixinDirectory() {
        return "net.dillon.qualityofqueso.mixin.";
    }

    @Override
    public List<PredicateEntry> entries() {
        return List.of(
                PredicateEntry.ofWarn(
                        PredicateEntry.single("fix.AbstractContainerScreenFix"),
                        DillonLibModReferences.isModLoaded(ModReferences.VIAFABRICPLUS),
                        "ViaFabricPlus is loaded. To prevent a game crash"
                ),
                PredicateEntry.ofWarn(
                        PredicateEntry.multiple(
                                "client.accessor.YaclCategoryTabAcccessor",
                                "client.accessor.YaclScrollableNavigationBarInvoker",
                                "client.screen.YaclCategoryTabMixin"
                        ),
                        !DillonLibModConfigLibs.isYaclLoaded(),
                        "YACL is not loaded"
                ),
                PredicateEntry.ofWarn(
                        PredicateEntry.fabricAndNeoForge(
                                "client.%sCameraMixin",
                                "client.%sFogRendererMixin"
                        ),
                        !MixinOptions.INSTANCE.get().fogMixins,
                        "FOG_MIXINS are disabled"
                ),
                PredicateEntry.ofWarn(
                        PredicateEntry.single("client.util.AbstractClientPlayerMixin"),
                        !MixinOptions.INSTANCE.get().fovEffectsMixin || ModReferences.isFovChangerLoaded(),
                        "Fov Changer mod is loaded, or FOV_EFFECTS_MIXIN is disabled."
                ),
                PredicateEntry.ofWarn(
                        PredicateEntry.single("client.render.EquipmentLayerRendererMixin"),
                        !MixinOptions.INSTANCE.get().redArmorTintMixin,
                        "RED_ARMOR_TINT_MIXIN is disabled"
                ),
                PredicateEntry.ofDebug(
                        PredicateEntry.single("client.util.ClientClockManagerMixin"),
                        !MixinOptions.INSTANCE.get().clockManagerMixin,
                        "CLOCK_MANAGER_MIXIN is disabled"
                ),
                PredicateEntry.ofDebug(
                        PredicateEntry.ddouble(
                                "main.ItemArgumentMixin",
                                "main.ItemParserMixin"
                        ),
                        !MixinOptions.INSTANCE.get().itemArgumentMixins,
                        "ITEM_ARGUMENT_MIXINS are disabled"
                ),
                PredicateEntry.ofDebug(
                        PredicateEntry.single("fabric.FabricItemStackMixin"),
                        !MixinOptions.INSTANCE.get().itemStackMixin,
                        "ITEM_STACK_MIXIN is disabled"
                )
        );
    }
}