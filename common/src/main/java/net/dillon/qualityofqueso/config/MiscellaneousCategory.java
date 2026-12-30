package net.dillon.qualityofqueso.config;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.blay09.mods.balm.Balm;
import net.dillon.dillonlib.client.util.DebugTextAlignment;
import net.dillon.dillonlib.platform.info.Release;
import net.dillon.qualityofqueso.option.CommonOptionInstances;
import net.dillon.qualityofqueso.option.custom.general.Theme;
import net.dillon.qualityofqueso.platform.QualityOfQuesoPlatforms;
import net.dillon.qualityofqueso.util.ModOptionUtil;
import net.minecraft.network.chat.Component;

import static net.dillon.qualityofqueso.option.ClientOptionInstances.*;

/**
 * The accessibility options category for the {@link ConfigurationScreen}.
 */
public class MiscellaneousCategory {

    protected static ConfigCategory create() {
        return ConfigCategory.createBuilder()
                .name(Component.translatable("qualityofqueso.options.title.miscellaneous"))
                .tooltip(Component.translatable("qualityofqueso.options.miscellaneous.tooltip"))
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.misc.user_accessible"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.user_accessible.description")))
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.reposition_bulk_craft_button"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.reposition_bulk_craft_button.description")))
                                                .binding(true, () -> misc().repositionBulkCraftButton, v -> misc().repositionBulkCraftButton = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.perpendicular_quick_moving"))
                                                .description(OptionDescription.of(
                                                        ModOptionUtil.serverSideOption(
                                                                Component.translatable("qualityofqueso.options.perpendicular_quick_moving.description")
                                                        )
                                                ))
                                                .binding(false, () -> misc().perpendicularQuickMoving, v -> misc().perpendicularQuickMoving = v)
                                                .controller(BooleanControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.prevent_e_from_typing"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.prevent_e_from_typing.description")))
                                                .binding(true, () -> misc().preventEFromTyping, v -> misc().preventEFromTyping = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.search_inventory"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.search_inventory.description")))
                                                .binding(true, () -> misc().searchInventory, v -> misc().searchInventory = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("options.operatorItemsTab"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.operator_items_tab.description")))
                                                .binding(true, () -> misc().operatorItemsTab, v -> misc().operatorItemsTab = v)
                                                .controller(BooleanControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.optimize_item_argument"))
                                                .description(OptionDescription.of(
                                                        ModOptionUtil.serverSideOption(
                                                                Component.translatable("qualityofqueso.options.optimize_item_argument.description")
                                                        )
                                                ))
                                                .binding(false, () -> CommonOptionInstances.common().optimizeItemArgument, v -> CommonOptionInstances.common().optimizeItemArgument = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .available(mixins().itemArgumentMixins)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.beta_warning"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.beta_warning.description")))
                                                .binding(true, () -> misc().betaWarning, v -> misc().betaWarning = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .available(QualityOfQuesoPlatforms.getPlatform().release() != Release.STABLE)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.server_warnings"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.server_warnings.description")))
                                                .binding(true, () -> misc().serverWarnings, v -> misc().serverWarnings = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.ignore_fabric_tags"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.ignore_fabric_tags.description")))
                                                .binding(false, () -> misc().ignoreFabricTags, v -> misc().ignoreFabricTags = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .available(Balm.platform().name().equals("fabric"))
                                                .build()
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.misc.appearance"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.appearance.description")))
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.red_armor_tint"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.red_armor_tint.description")))
                                                .binding(false, () -> misc().redArmorTint, v -> misc().redArmorTint = v)
                                                .controller(BooleanControllerBuilder::create)
                                                .available(mixins().redArmorTintMixin)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.darker_overlay"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.darker_overlay.description")))
                                                .binding(false, () -> misc().darkerOverlay, v -> misc().darkerOverlay = v)
                                                .controller(BooleanControllerBuilder::create)
                                                .available(general().theme == Theme.VANILLA)
                                                .build()
                                )
                                .option(
                                        Option.<DebugTextAlignment>createBuilder()
                                                .name(Component.translatable("dillonlib.option.debug_text_alignment"))
                                                .description(OptionDescription.of(Component.translatable("dillonlib.option.debug_text_alignment.description")))
                                                .binding(DebugTextAlignment.AUTO, () -> misc().debugTextAlignment, v -> misc().debugTextAlignment = v)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(DebugTextAlignment.class)
                                                        .formatValue(v -> Component.translatable(v.getSerializedName())))
                                                .flag(OptionFlag.GAME_RESTART)
                                                .build()
                                )
                                .build()
                )
                .build();
    }
}