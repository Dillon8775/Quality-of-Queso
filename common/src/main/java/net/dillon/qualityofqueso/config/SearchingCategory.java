package net.dillon.qualityofqueso.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.keybind.ModKeyMappings;
import net.dillon.qualityofqueso.option.custom.general.Theme;
import net.dillon.qualityofqueso.option.custom.searching.QuickSearch;
import net.dillon.qualityofqueso.option.custom.searching.SearchBarAppearance;
import net.dillon.qualityofqueso.option.custom.searching.SearchBarPosition;
import net.dillon.qualityofqueso.util.ModOptionUtil;
import net.minecraft.network.chat.Component;

import java.awt.*;
import java.util.List;

import static net.dillon.dillonlib.client.util.YaclUtil.*;
import static net.dillon.qualityofqueso.config.ConfigurationScreen.configImagesPath;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.general;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.searching;
import static net.dillon.qualityofqueso.option.CommonOptionInstances.common;

/**
 * The searching options category for the {@link ConfigurationScreen}.
 */
public class SearchingCategory {

    protected static ConfigCategory create() {
        Option<Color> searchBarTextColorOption = Option.<Color>createBuilder()
                .name(Component.translatable("qualityofqueso.options.search_bar_text_color"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.search_bar_text_color.description")))
                .binding(
                        new Color(ModConstants.DEFAULT_TRANSPARENT_SEARCH_BAR_TEXT_COLOR, true),
                        () -> new Color(searching().searchBarTextColor, true),
                        v -> searching().searchBarTextColor = v.getRGB()
                )
                .controller(ColorControllerBuilder::create)
                .available(searching().searchBarAppearance.transparent())
                .build();

        Option<Boolean> underlineTextOption = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.underline_text"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.underline_text.description")))
                .binding(false, () -> searching().underlineText, v -> searching().underlineText = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Integer> itemFrameSearchRadius = Option.<Integer>createBuilder()
                .name(Component.translatable("qualityofqueso.options.item_frame_search_radius"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.item_frame_search_radius.tooltip")))
                .binding(150, () -> searching().itemFrameSearchRadius, v -> searching().itemFrameSearchRadius = v)
                .controller(o -> IntegerSliderControllerBuilder.create(o)
                        .range(20, 512)
                        .step(10)
                        .formatValue(v -> Component.literal(v + " blocks"))
                )
                .build();

        Option<Integer> itemFrameSearchGlowDuration = Option.<Integer>createBuilder()
                .name(Component.translatable("qualityofqueso.options.item_frame_search_glow_duration"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.item_frame_search_glow_duration.tooltip")))
                .binding(0, () -> searching().itemFrameSearchGlowDuration, v -> searching().itemFrameSearchGlowDuration = v)
                .controller(o -> IntegerSliderControllerBuilder.create(o)
                        .range(0, ModOptionUtil.ITEM_FRAME_GLOW_DURATION_MAX_VALUE)
                        .step(1)
                        .formatValue(ModOptionUtil::formattedItemFrameGlowDuration)
                )
                .build();

        return ConfigCategory.createBuilder()
                .name(Component.translatable("qualityofqueso.options.title.searching"))
                .tooltip(Component.translatable("qualityofqueso.options.searching.tooltip"))
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.searching"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.searching.tooltip")))
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.container_searching"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(Component.translatable("qualityofqueso.options.container_searching.description"))
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/searching/basic.gif?raw=true", "container_searching", 125))
                                                                .build()
                                                )
                                                .binding(true, () -> searching().containerSearching, v -> searching().containerSearching = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.inventory_searching"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(Component.translatable("qualityofqueso.options.inventory_searching.description"))
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/searching/inventory.gif?raw=true", "inventory_searching", 125))
                                                                .build()
                                                )
                                                .binding(true, () -> searching().inventorySearching, v -> searching().inventorySearching = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<QuickSearch>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.quick_search"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.quick_search.description")))
                                                .binding(QuickSearch.EVERYWHERE, () -> searching().quickSearch, v -> searching().quickSearch = v)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(QuickSearch.class)
                                                        .formatValue(v -> Component.literal(v.getSerializedName())))
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.save_search_text"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.save_search_text.description")))
                                                .binding(false, () -> searching().saveSearchText, v -> searching().saveSearchText = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.searching.appearance"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.searching.appearance.description")))
                                .option(
                                        Option.<SearchBarPosition>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.search_bar_position"))
                                                .description(value -> {
                                                    var builder = OptionDescription.createBuilder()
                                                            .text(Component.translatable("qualityofqueso.options.search_bar_position.description"));

                                                    return switch (value) {
                                                        case OVERLAY ->
                                                                builder.customImage(yaclImage(configImagesPath("search_bar_overlay"), 135)).build();
                                                        case TOP ->
                                                                builder.customImage(yaclImage(configImagesPath("search_bar_top"), 135)).build();
                                                    };
                                                })
                                                .binding(SearchBarPosition.OVERLAY, () -> searching().searchBarPosition, v -> searching().searchBarPosition = v)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(SearchBarPosition.class)
                                                        .formatValue(v -> Component.literal(v.getSerializedName())))
                                                .build()
                                )
                                .option(
                                        Option.<SearchBarAppearance>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.search_bar_appearance"))
                                                .description(value -> {
                                                    var builder = OptionDescription.createBuilder()
                                                            .text(Component.translatable("qualityofqueso.options.search_bar_appearance.description"));

                                                    return switch (value) {
                                                        case DEFAULT ->
                                                                builder.customImage(yaclImage(configImagesPath("search_bar_default"), 135)).build();
                                                        case VANILLA ->
                                                                builder.customImage(yaclImage(configImagesPath("search_bar_vanilla"), 135)).build();
                                                        case BLACK ->
                                                                builder.customImage(yaclImage(configImagesPath("search_bar_black"), 135)).build();
                                                    };
                                                })
                                                .binding(SearchBarAppearance.DEFAULT, () -> searching().searchBarAppearance, v -> searching().searchBarAppearance = v)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(SearchBarAppearance.class)
                                                        .formatValue(v -> Component.literal(v.getSerializedName())))
                                                .addListener((controller, event) ->
                                                        setOptionsAvailable(
                                                                event,
                                                                () -> !controller.pendingValue().black()
                                                                        && (controller.pendingValue().transparent() || general().theme == Theme.TRANSPARENT),
                                                                List.of(
                                                                        searchBarTextColorOption,
                                                                        underlineTextOption
                                                                )
                                                        )
                                                )
                                                .build()
                                )
                                .option(
                                        searchBarTextColorOption
                                ).option(
                                        underlineTextOption
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.item_frame_searching"))
                                .description(OptionDescription.of(
                                        ModOptionUtil.serverSideOption(
                                                Component.translatable("qualityofqueso.options.item_frame_searching.description",
                                                        ModOptionUtil.kumaKeyMappingAsString(ModKeyMappings.OPEN_ITEM_FRAME_SEARCH_GUI, false))
                                        )
                                ))
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.item_frame_searching"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(
                                                                        ModOptionUtil.serverSideOption(
                                                                                Component.translatable("qualityofqueso.options.item_frame_searching.description",
                                                                                        ModOptionUtil.kumaKeyMappingAsString(ModKeyMappings.OPEN_ITEM_FRAME_SEARCH_GUI, false))
                                                                        )
                                                                )
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/item_frame_searching.gif?raw=true", "item_frame_searching", 150))
                                                                .build()
                                                )
                                                .binding(true, () -> common().itemFrameSearching, v -> common().itemFrameSearching = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .addListener((controller, event) ->
                                                        setOptionsAvailable(
                                                                controller,
                                                                event,
                                                                List.of(
                                                                        itemFrameSearchRadius,
                                                                        itemFrameSearchGlowDuration
                                                                )
                                                        )
                                                )
                                                .build()
                                )
                                .option(
                                        itemFrameSearchRadius
                                )
                                .option(
                                        itemFrameSearchGlowDuration
                                )
                                .build()
                )
                .build();
    }
}