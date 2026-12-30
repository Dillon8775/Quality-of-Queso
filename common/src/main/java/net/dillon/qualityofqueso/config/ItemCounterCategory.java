package net.dillon.qualityofqueso.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.dillon.qualityofqueso.option.custom.hud.ItemCounter;
import net.minecraft.network.chat.Component;

import java.util.List;

import static net.dillon.dillonlib.client.util.YaclUtil.setOptionsAvailable;
import static net.dillon.dillonlib.client.util.YaclUtil.yaclImage;
import static net.dillon.qualityofqueso.config.ConfigurationScreen.configImagesPath;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.itemCounter;

/**
 * The item counter optons category for the {@link ConfigurationScreen}.
 */
public class ItemCounterCategory {

    protected static ConfigCategory create() {
        Option<Boolean> countContainers = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.count_containers"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.count_containers.description")))
                .binding(true, () -> itemCounter().countContainers, v -> itemCounter().countContainers = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> countEnderChest = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.count_ender_chest"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.count_ender_chest.description")))
                .binding(false, () -> itemCounter().countEnderChest, v -> itemCounter().countEnderChest = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> onlyCountMatchingItems = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.only_count_matching_items"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.only_count_matching_items.description")))
                .binding(false, () -> itemCounter().onlyCountMatchingItems, v -> itemCounter().onlyCountMatchingItems = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> displayOnPickup = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.display_on_pickup"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.display_on_pickup.description")))
                .binding(true, () -> itemCounter().displayOnPickup, v -> itemCounter().displayOnPickup = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> displayOnThrow = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.display_on_throw"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.display_on_throw.description")))
                .binding(true, () -> itemCounter().displayOnThrow, v -> itemCounter().displayOnThrow = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> displayTotalWithStacks = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.display_total_with_stacks"))
                .description(
                        OptionDescription.createBuilder()
                                .text(Component.translatable("qualityofqueso.options.display_total_with_stacks.description"))
                                .customImage(yaclImage(configImagesPath("item_counter_total_with_stacks"), 75))
                                .build()
                )
                .binding(false, () -> itemCounter().displayTotalWithStacks, v -> itemCounter().displayTotalWithStacks = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> countAllArrows = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.count_all_arrows"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.count_all_arrows.description")))
                .binding(true, () -> itemCounter().countAllArrows, v -> itemCounter().countAllArrows = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> onlyShowArrowCounter = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.only_show_arrow_counter"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.only_show_arrow_counter.description")))
                .binding(false, () -> itemCounter().onlyShowArrowCounter, v -> itemCounter().onlyShowArrowCounter = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> alwaysShowArrowCounter = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.always_show_arrow_counter"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.always_show_arrow_counter.description")))
                .binding(false, () -> itemCounter().alwaysShowArrowCounter, v -> itemCounter().alwaysShowArrowCounter = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> indicators = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.indicators"))
                .description(
                        OptionDescription.createBuilder()
                                .text(Component.translatable("qualityofqueso.options.indicators.description"))
                                .customImage(yaclImage(configImagesPath("item_counter_indicators"), 165))
                                .build()
                )
                .binding(true, () -> itemCounter().indicators, v -> itemCounter().indicators = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> arrowCounter = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.arrow_counter"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.arrow_counter.description")))
                .binding(true, () -> itemCounter().arrowCounter, v -> itemCounter().arrowCounter = v)
                .controller(BooleanControllerBuilder::create)
                .addListener((controller, event) ->
                        setOptionsAvailable(
                                controller,
                                event,
                                List.of(
                                        countAllArrows,
                                        onlyShowArrowCounter,
                                        alwaysShowArrowCounter,
                                        indicators
                                )
                        )
                )
                .build();

        return ConfigCategory.createBuilder()
                .name(Component.translatable("qualityofqueso.options.item_counter"))
                .tooltip(Component.translatable("qualityofqueso.options.item_counter.tooltip"))
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.item_counter"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.item_counter.description")))
                                .option(
                                        Option.<ItemCounter>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.item_counter"))
                                                .description(value -> {
                                                    var builder = OptionDescription.createBuilder()
                                                            .text(Component.translatable("qualityofqueso.options.item_counter.description"));

                                                    return switch (value) {
                                                        case TOTAL -> builder.customImage(yaclImage(configImagesPath("item_counter_total"), 75)).build();
                                                        case STACKS -> builder.customImage(yaclImage(configImagesPath("item_counter_stacks"), 75)).build();
                                                        default -> builder.build();
                                                    };
                                                })
                                                .binding(ItemCounter.STACKS, () -> itemCounter().itemCounter, v -> itemCounter().itemCounter = v)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(ItemCounter.class)
                                                        .formatValue(v -> Component.literal(v.getSerializedName())))
                                                .addListener((controller, event) ->
                                                        setOptionsAvailable(
                                                               event,
                                                                () -> controller.pendingValue().enabled(),
                                                                List.of(
                                                                        countContainers,
                                                                        countEnderChest,
                                                                        onlyCountMatchingItems,
                                                                        indicators,

                                                                        displayOnPickup,
                                                                        displayOnThrow,
                                                                        displayTotalWithStacks,

                                                                        arrowCounter,
                                                                        countAllArrows,
                                                                        onlyShowArrowCounter,
                                                                        alwaysShowArrowCounter
                                                                )
                                                        )
                                                )
                                                .build()
                                )
                                .option(
                                        countContainers
                                )
                                .option(
                                        countEnderChest
                                )
                                .option(
                                        onlyCountMatchingItems
                                )
                                .option(
                                        indicators
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.arrow_counter"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.arrow_counter.description")))
                                .option(
                                        arrowCounter
                                )
                                .option(
                                        countAllArrows
                                )
                                .option(
                                        onlyShowArrowCounter
                                )
                                .option(
                                        alwaysShowArrowCounter
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.item_counter.display"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.item_counter.display.description")))
                                .option(
                                        displayOnPickup
                                )
                                .option(
                                        displayOnThrow
                                )
                                .option(
                                        displayTotalWithStacks
                                )
                                .build()
                )
                .build();
    }
}