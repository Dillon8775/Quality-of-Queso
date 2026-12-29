package net.dillon.qualityofqueso.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.impl.controller.TickBoxControllerBuilderImpl;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.keybind.ModKeyMappings;
import net.dillon.qualityofqueso.platform.QualityOfQuesoPlatforms;
import net.minecraft.network.chat.Component;

import java.awt.*;
import java.util.List;

import static net.dillon.dillonlib.client.util.YaclUtil.*;
import static net.dillon.dillonlib.task.ClientTasks.getMinecraft;
import static net.dillon.qualityofqueso.config.ConfigurationScreen.configImagesPath;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.mixins;
import static net.dillon.qualityofqueso.util.ModOptionUtil.fabricOption;
import static net.dillon.qualityofqueso.util.ModOptionUtil.fullKumaKeyMappingAsString;

/**
 * The Gui options category for the {@link ConfigurationScreen}.
 */
public class GuiCategory {

    protected static ConfigCategory create() {
        boolean canUseEnhancedTooltips = QualityOfQuesoPlatforms.getPlatform().platform().fabric() && mixins().itemStackMixin;

        Option<Boolean> showDamageValue = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.show_damage_value"))
                .description(
                        OptionDescription.createBuilder()
                                .text(fabricOption(Component.translatable("qualityofqueso.options.show_damage_value.description")))
                                .customImage(yaclImage(configImagesPath("durability_value"), 152))
                                .build()
                )
                .binding(true, () -> client().enhancedDurabilityTooltips().showDamageValue, v -> client().enhancedDurabilityTooltips().showDamageValue = v)
                .controller(TickBoxControllerBuilderImpl::new)
                .available(canUseEnhancedTooltips)
                .build();

        Option<Boolean> showPercentage = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.show_percentage"))
                .description(
                        OptionDescription.createBuilder()
                                .text(fabricOption(Component.translatable("qualityofqueso.options.show_percentage.description")))
                                .customImage(yaclImage(configImagesPath("durability_percentage"), 104))
                                .build()
                )
                .binding(false, () -> client().enhancedDurabilityTooltips().showPercentage, v -> client().enhancedDurabilityTooltips().showPercentage = v)
                .controller(TickBoxControllerBuilderImpl::new)
                .available(canUseEnhancedTooltips)
                .build();

        Option<Boolean> showDot = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.show_dot"))
                .description(
                        OptionDescription.createBuilder()
                                .text(fabricOption(Component.translatable("qualityofqueso.options.show_dot.description")))
                                .customImage(yaclImage(configImagesPath("durability_dot"), 102))
                                .build()
                )
                .binding(false, () -> client().enhancedDurabilityTooltips().showDot, v -> client().enhancedDurabilityTooltips().showDot = v)
                .controller(TickBoxControllerBuilderImpl::new)
                .available(canUseEnhancedTooltips)
                .build();

        Option<Color> matchingItemsColorOption = Option.<Color>createBuilder()
                .name(Component.translatable("qualityofqueso.options.matching_items_color"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.matching_items_color.description")))
                .binding(
                        new Color(ModConstants.DEFAULT_MATCHING_ITEMS_COLOR, true),
                        () -> new Color(client().gui().matchingItemsColor, true),
                        v -> client().gui().matchingItemsColor = v.getRGB()
                )
                .controller(o -> ColorControllerBuilder.create(o)
                        .allowAlpha(true))
                .build();

        Option<Integer> antiRageCooldown = Option.<Integer>createBuilder()
                .name(Component.translatable("qualityofqueso.options.anti_rage_cooldown"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.anti_rage_cooldown.description")))
                .binding(10, () -> client().gui().antiRageCooldown, v -> client().gui().antiRageCooldown = v)
                .controller(o -> IntegerSliderControllerBuilder.create(o)
                        .range(0, 10)
                        .step(1)
                        .formatValue(v -> {
                            if (v == 0) {
                                return Component.literal("No Cooldown");
                            }

                            return Component.literal(v + " second(s)");
                        })
                )
                .build();

        Option<Boolean> forceAntiRageQuit = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.force_anti_rage_quit"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.force_anti_rage_quit.description")))
                .binding(false, () -> client().gui().forceAntiRageQuit, v -> {
                    client().gui().forceAntiRageQuit = v;
                    getMinecraft().options.quitShortcuts().set(!v);
                    getMinecraft().options.save();
                })
                .controller(TickBoxControllerBuilder::create)
                .build();

        return ConfigCategory.createBuilder()
                .name(Component.translatable("qualityofqueso.options.title.gui"))
                .tooltip(Component.translatable("qualityofqueso.options.gui.tooltip"))
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.gui.fine_tuning"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.gui.fine_tuning.description")))
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.enchantment_helper"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.enchantment_helper.description")))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(Component.translatable("qualityofqueso.options.enchantment_helper.description"))
                                                                .customImage(yaclImage(configImagesPath("enchantment_helper"), 116))
                                                                .build()
                                                )
                                                .binding(true, () -> client().gui().enchantmentHelper, v -> client().gui().enchantmentHelper = v)
                                                .controller(BooleanControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.enhanced_cursor"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.enhanced_cursor.description")))
                                                .binding(true, () -> client().gui().enhancedCursor, v -> client().gui().enhancedCursor = v)
                                                .controller(BooleanControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.quick_gui_exit"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.quick_gui_exit.description")))
                                                .binding(true, () -> client().gui().quickGuiExit, v -> client().gui().quickGuiExit = v)
                                                .controller(BooleanControllerBuilder::create)
                                                .build()
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.gui.recipe_book"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.gui.recipe_book.description")))
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.recipe_navigator"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(Component.translatable("qualityofqueso.options.recipe_navigator.description"))
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/recipe_navigator.gif?raw=true", "recipe_navigator", 150))
                                                                .build()
                                                )
                                                .binding(true, () -> client().gui().recipeNavigator, v -> client().gui().recipeNavigator = v)
                                                .controller(BooleanControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.no_recipe_book_shift"))
                                                .description(value -> OptionDescription.createBuilder()
                                                        .text(Component.translatable("qualityofqueso.options.no_recipe_book_shift.description"))
                                                        .customImage(yaclImage(configImagesPath("no_recipe_book_shift_" + (value ? "on" : "off")), 150))
                                                        .build()
                                                )
                                                .binding(false, () -> client().gui().noRecipeBookShift, v -> client().gui().noRecipeBookShift = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.auto_close_recipe_book"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.auto_close_recipe_book.description")))
                                                .binding(false, () -> client().gui().autoCloseRecipeBook, v -> client().gui().autoCloseRecipeBook = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.gui.matching_items"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.gui.matching_items.description")))
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.highlight_matching_items"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(
                                                                        Component.translatable("qualityofqueso.options.highlight_matching_items.description",
                                                                                fullKumaKeyMappingAsString(ModKeyMappings.HIGHLIGHT_MATCHING_ITEMS)
                                                                        )
                                                                )
                                                                .customImage(yaclImage(configImagesPath("highlight_matching_items"), 117))
                                                                .build()
                                                )
                                                .binding(true, () -> client().gui().highlightMatchingItems, v -> client().gui().highlightMatchingItems = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .addListener((controller, event) ->
                                                        setOptionAvailable(
                                                                controller,
                                                                event,
                                                                matchingItemsColorOption
                                                        )
                                                )
                                                .build()
                                )
                                .option(
                                        matchingItemsColorOption
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.gui.anti_rage"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.gui.anti_rage.description")))
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.anti_rage_quit"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.anti_rage_quit.description")))
                                                .binding(false, () -> client().gui().antiRageQuit, v -> client().gui().antiRageQuit = v)
                                                .controller(BooleanControllerBuilder::create)
                                                .addListener((controller, event) ->
                                                        setOptionsAvailable(
                                                                controller,
                                                                event,
                                                                List.of(
                                                                        antiRageCooldown,
                                                                        forceAntiRageQuit
                                                                )
                                                        )
                                                )
                                                .build()
                                )
                                .option(
                                        antiRageCooldown
                                )
                                .option(
                                        forceAntiRageQuit
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.gui.durability_tooltips"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.gui.durability_tooltips.description")))
                                .collapsed(!canUseEnhancedTooltips)
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.enhanced_durability_tooltips"))
                                                .description(OptionDescription.of(fabricOption(Component.translatable("qualityofqueso.options.enhanced_durability_tooltips.description"))))
                                                .binding(true, () -> client().enhancedDurabilityTooltips().enableEnhancedDurabilityTooltips, v -> client().enhancedDurabilityTooltips().enableEnhancedDurabilityTooltips = v)
                                                .controller(BooleanControllerBuilder::create)
                                                .addListener((controller, event) ->
                                                        setOptionsAvailable(
                                                            event,
                                                                () -> mixins().itemStackMixin && controller.pendingValue(),
                                                                List.of(
                                                                        showDamageValue,
                                                                        showPercentage,
                                                                        showDot
                                                                )
                                                        )
                                                )
                                                .available(canUseEnhancedTooltips)
                                                .build()
                                )
                                .option(
                                        showDamageValue
                                )
                                .option(
                                        showPercentage
                                )
                                .option(
                                        showDot
                                )
                                .build()
                )
                .build();
    }
}