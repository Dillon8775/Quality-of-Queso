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

import static net.dillon.dillonlib.client.util.YaclUtil.fixedSizeImage;
import static net.dillon.dillonlib.client.util.YaclUtil.setOptionsAvailable;
import static net.dillon.qualityofqueso.config.ConfigurationScreen.configImagesPath;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

/**
 * The item counter optons category for the {@link ConfigurationScreen}.
 */
public class ItemCounterCategory {

    protected static ConfigCategory create() {
        Option<Boolean> countContainers = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.count_containers"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.count_containers.description")))
                .binding(true, () -> client().itemCounter().countContainers, v -> client().itemCounter().countContainers = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> countEnderChest = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.count_ender_chest"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.count_ender_chest.description")))
                .binding(false, () -> client().itemCounter().countEnderChest, v -> client().itemCounter().countEnderChest = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> onlyCountMatchingItems = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.only_count_matching_items"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.only_count_matching_items.description")))
                .binding(false, () -> client().itemCounter().onlyCountMatchingItems, v -> client().itemCounter().onlyCountMatchingItems = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> displayOnPickup = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.display_on_pickup"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.display_on_pickup.description")))
                .binding(true, () -> client().itemCounter().displayOnPickup, v -> client().itemCounter().displayOnPickup = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> displayOnThrow = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.display_on_throw"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.display_on_throw.description")))
                .binding(true, () -> client().itemCounter().displayOnThrow, v -> client().itemCounter().displayOnThrow = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> displayTotalWithStacks = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.display_total_with_stacks"))
                .description(
                        OptionDescription.createBuilder()
                                .text(Component.translatable("qualityofqueso.options.display_total_with_stacks.description"))
                                .customImage(fixedSizeImage(configImagesPath("item_counter_total_with_stacks"), 75, 32))
                                .build()
                )
                .binding(false, () -> client().itemCounter().displayTotalWithStacks, v -> client().itemCounter().displayTotalWithStacks = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> countAllArrows = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.count_all_arrows"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.count_all_arrows.description")))
                .binding(true, () -> client().itemCounter().countAllArrows, v -> client().itemCounter().countAllArrows = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> onlyShowArrowCounter = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.only_show_arrow_counter"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.only_show_arrow_counter.description")))
                .binding(false, () -> client().itemCounter().onlyShowArrowCounter, v -> client().itemCounter().onlyShowArrowCounter = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> alwaysShowArrowCounter = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.always_show_arrow_counter"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.always_show_arrow_counter.description")))
                .binding(false, () -> client().itemCounter().alwaysShowArrowCounter, v -> client().itemCounter().alwaysShowArrowCounter = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> indicators = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.indicators"))
                .description(
                        OptionDescription.createBuilder()
                                .text(Component.translatable("qualityofqueso.options.indicators.description"))
                                .customImage(fixedSizeImage(configImagesPath("item_counter_indicators"), 165, 106))
                                .build()
                )
                .binding(true, () -> client().itemCounter().indicators, v -> client().itemCounter().indicators = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> arrowCounter = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.arrow_counter"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.arrow_counter.description")))
                .binding(true, () -> client().itemCounter().arrowCounter, v -> client().itemCounter().arrowCounter = v)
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
                                                        case TOTAL -> builder.customImage(fixedSizeImage(configImagesPath("item_counter_total"), 75, 27)).build();
                                                        case STACKS -> builder.customImage(fixedSizeImage(configImagesPath("item_counter_stacks"), 75, 27)).build();
                                                        default -> builder.build();
                                                    };
                                                })
                                                .binding(ItemCounter.STACKS, () -> client().itemCounter().itemCounter, v -> client().itemCounter().itemCounter = v)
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

                                                                        displayOnPickup,
                                                                        displayOnThrow,
                                                                        displayTotalWithStacks,

                                                                        arrowCounter,
                                                                        countAllArrows,
                                                                        onlyShowArrowCounter,
                                                                        alwaysShowArrowCounter,
                                                                        indicators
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
                                .option(
                                        indicators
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