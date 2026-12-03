package net.dillon.qualityofqueso.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.network.chat.Component;

import java.util.List;

import static net.dillon.qualityofqueso.config.ConfigurationScreen.setOptionAvailable;
import static net.dillon.qualityofqueso.config.ConfigurationScreen.setOptionsAvailable;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.mixins;

/**
 * The fog options category for the {@link ConfigurationScreen}.
 */
public class FogCategory {
    public static final boolean allowed = mixins().fogMixins;

    /**
     * @return a fog option.
     */
    private static <T> Option<T> fogOption(Option.Builder<T> option) {
        return option.available(allowed).build();
    }

    public static ConfigCategory create() {
        Option<Integer> overworldFogIntensity = fogOption(
                Option.<Integer>createBuilder()
                        .name(Component.translatable("qualityofqueso.options.overworld_fog_intensity"))
                        .description(OptionDescription.of(Component.translatable("qualityofqueso.options.overworld_fog_intensity.description")))
                        .binding(100, () -> client().fog().overworldFogIntensity, v -> client().fog().overworldFogIntensity = v)
                        .controller(o -> IntegerSliderControllerBuilder.create(o)
                                .range(25, 150)
                                .step(1)
                                .formatValue(v -> Component.literal(v + "%"))
                        )
        );

        Option<Integer> netherFogIntensity = fogOption(
                Option.<Integer>createBuilder()
                        .name(Component.translatable("qualityofqueso.options.nether_fog_intensity"))
                        .description(OptionDescription.of(Component.translatable("qualityofqueso.options.nether_fog_intensity.description")))
                        .binding(100, () -> client().fog().netherFogIntensity, v -> client().fog().netherFogIntensity = v)
                        .controller(o -> IntegerSliderControllerBuilder.create(o)
                                .range(5, 100)
                                .step(1)
                                .formatValue(v -> Component.literal(v + "%"))
                        )
        );

        Option<Boolean> overworldFog = fogOption(
                Option.<Boolean>createBuilder()
                        .name(Component.translatable("qualityofqueso.options.overworld_fog"))
                        .description(OptionDescription.of(Component.translatable("qualityofqueso.options.overworld_fog.description")))
                        .binding(true, () -> client().fog().overworldFog, v -> client().fog().overworldFog = v)
                        .controller(TickBoxControllerBuilder::create)
                        .addListener((controller, event) ->
                                setOptionAvailable(
                                        event,
                                        () -> allowed && controller.pendingValue(),
                                        overworldFogIntensity
                                )
                        )
        );

        Option<Boolean> netherFog = fogOption(
                Option.<Boolean>createBuilder()
                        .name(Component.translatable("qualityofqueso.options.nether_fog"))
                        .description(OptionDescription.of(Component.translatable("qualityofqueso.options.nether_fog.description")))
                        .binding(true, () -> client().fog().netherFog, v -> client().fog().netherFog = v)
                        .controller(TickBoxControllerBuilder::create)
                        .addListener((controller, event) ->
                                setOptionAvailable(
                                        event,
                                        () -> allowed && controller.pendingValue(),
                                        netherFogIntensity
                                )
                        )
        );

        return ConfigCategory.createBuilder()
                .name(Component.translatable("qualityofqueso.options.title.fog"))
                .tooltip(allowed
                        ? Component.translatable("qualityofqueso.options.fog.tooltip")
                        : Component.translatable("qualityofqueso.options.fog.disabled")
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.title.fog"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.fog.tooltip")))
                                .option(
                                        fogOption(
                                                Option.<Boolean>createBuilder()
                                                        .name(Component.translatable("qualityofqueso.options.all_fog"))
                                                        .description(OptionDescription.of(Component.translatable("qualityofqueso.options.all_fog.description")))
                                                        .binding(true, () -> client().fog().allFog, v -> client().fog().allFog = v)
                                                        .controller(BooleanControllerBuilder::create)
                                                        .addListener((controller, event) ->
                                                                setOptionsAvailable(
                                                                        event,
                                                                        () -> allowed && controller.pendingValue(),
                                                                        List.of(
                                                                                overworldFog,
                                                                                netherFog,
                                                                                overworldFogIntensity,
                                                                                netherFogIntensity
                                                                        )
                                                                )
                                                        )
                                        )
                                )
                                .option(
                                        overworldFog
                                )
                                .option(
                                        netherFog
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.fog.intensity"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.fog.intensity.description")))
                                .option(
                                        overworldFogIntensity
                                )
                                .option(
                                        netherFogIntensity
                                )
                                .collapsed(!allowed)
                                .build()
                )
                .build();
    }
}