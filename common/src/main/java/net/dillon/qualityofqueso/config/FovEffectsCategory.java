package net.dillon.qualityofqueso.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.dillon.qualityofqueso.option.custom.fov.Bows;
import net.dillon.qualityofqueso.option.custom.fov.Potions;
import net.dillon.qualityofqueso.platform.ModReferences;
import net.minecraft.network.chat.Component;

import java.util.List;

import static net.dillon.dillonlib.client.util.YaclUtil.setOptionAvailable;
import static net.dillon.dillonlib.client.util.YaclUtil.setOptionsAvailable;
import static net.dillon.dillonlib.task.ClientTasks.getMinecraft;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.mixins;

/**
 * The Fov effects options category for the {@link ConfigurationScreen}.
 */
public class FovEffectsCategory {
    public static final boolean allowed = mixins().fovEffectsMixin && !ModReferences.isFovChangerLoaded();

    /**
     * @return a fov effect option.
     */
    private static <T> Option<T> fovEffectOption(Option.Builder<T> option) {
        return option.available(allowed).build();
    }

    public static ConfigCategory create() {
        Option<Double> globalFovModifier = Option.<Double>createBuilder()
                .name(Component.translatable("qualityofqueso.options.fov_effects.generic_fov_modifier"))
                .description(
                        OptionDescription.of(
                                Component.translatable("options.fovEffectScale.tooltip")
                                        .copy().append(Component.literal("\n§7§o(default Minecraft setting)"))
                        )
                )
                .binding(1.0D, () -> getMinecraft().options.fovEffectScale().get(), v -> {
                    getMinecraft().options.fovEffectScale().set(v);
                    getMinecraft().options.save();
                })
                .controller(o -> DoubleSliderControllerBuilder.create(o)
                        .range(0.0D, 1.0D)
                        .step(0.01D)
                        .formatValue(v -> v == 0
                                ? Component.literal("§7OFF")
                                : Component.literal((int) (v * 100) + "%"))
                )
                .build();

        Option<Integer> sprintingEffect = fovEffectOption(
                Option.<Integer>createBuilder()
                        .name(Component.translatable("qualityofqueso.options.fov_effects.sprinting_effect"))
                        .description(OptionDescription.of(Component.translatable("qualityofqueso.options.fov_effects.sprinting_effect.description")))
                        .binding(100, () -> client().fovEffects().sprintingEffect, v -> client().fovEffects().sprintingEffect = v)
                        .controller(o -> IntegerSliderControllerBuilder.create(o)
                                .range(100, 200)
                                .step(1)
                                .formatValue(v -> Component.literal(v + "%"))
                        )
        );

        Option<Boolean> toggleSprinting = fovEffectOption(
                Option.<Boolean>createBuilder()
                        .name(Component.translatable("qualityofqueso.options.fov_effects.toggle_sprinting"))
                        .description(OptionDescription.of(Component.translatable("qualityofqueso.options.fov_effects.toggle_sprinting.description")))
                        .binding(true, () -> client().fovEffects().toggleSprinting, v -> client().fovEffects().toggleSprinting = v)
                        .controller(TickBoxControllerBuilder::create)
                        .addListener((controller, event) ->
                                setOptionAvailable(
                                        event,
                                        () -> allowed && controller.pendingValue(),
                                        sprintingEffect
                                )
                        )
        );

        Option<Potions> potions = fovEffectOption(
                Option.<Potions>createBuilder()
                        .name(Component.translatable("qualityofqueso.options.fov_effects.potions"))
                        .description(OptionDescription.of(Component.translatable("qualityofqueso.options.fov_effects.potions.description")))
                        .binding(Potions.ENABLED, () -> client().fovEffects().potions, v -> client().fovEffects().potions = v)
                        .controller(o -> EnumControllerBuilder.create(o)
                                .enumClass(Potions.class)
                                .formatValue(v -> Component.literal(v.getSerializedName())))
        );

        Option<Bows> bows = fovEffectOption(
                Option.<Bows>createBuilder()
                        .name(Component.translatable("qualityofqueso.options.fov_effects.bows"))
                        .description(OptionDescription.of(Component.translatable("qualityofqueso.options.fov_effects.bows.description")))
                        .binding(Bows.ENABLED, () -> client().fovEffects().bows, v -> client().fovEffects().bows = v)
                        .controller(o -> EnumControllerBuilder.create(o)
                                .enumClass(Bows.class)
                                .formatValue(v -> Component.literal(v.getSerializedName())))
        );

        Option<Boolean> flying = fovEffectOption(
                Option.<Boolean>createBuilder()
                        .name(Component.translatable("qualityofqueso.options.fov_effects.flying"))
                        .description(OptionDescription.of(Component.translatable("qualityofqueso.options.fov_effects.flying.description")))
                        .binding(true, () -> client().fovEffects().flying, v -> client().fovEffects().flying = v)
                        .controller(TickBoxControllerBuilder::create)
        );

        Option<Boolean> fluids = fovEffectOption(
                Option.<Boolean>createBuilder()
                        .name(Component.translatable("qualityofqueso.options.fov_effects.fluids"))
                        .description(OptionDescription.of(Component.translatable("qualityofqueso.options.fov_effects.fluids.description")))
                        .binding(true, () -> client().fovEffects().fluids, v -> client().fovEffects().fluids = v)
                        .controller(TickBoxControllerBuilder::create)
        );

        return ConfigCategory.createBuilder()
                .name(Component.translatable("qualityofqueso.options.title.fov_effects"))
                .tooltip(allowed
                        ? Component.translatable("qualityofqueso.options.fov_effects.tooltip")
                        : Component.translatable("qualityofqueso.options.fov_effects.disabled")
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.fov_effects.generic"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.fov_effects.generic.description")))
                                .option(
                                        globalFovModifier
                                )
                                .option(
                                        fovEffectOption(
                                                Option.<Boolean>createBuilder()
                                                        .name(Component.translatable("qualityofqueso.options.fov_effects.lock_fov"))
                                                        .description(OptionDescription.of(Component.translatable("qualityofqueso.options.fov_effects.lock_fov.description")))
                                                        .binding(false, () -> client().fovEffects().lockFov, v -> client().fovEffects().lockFov = v)
                                                        .controller(TickBoxControllerBuilder::create)
                                                        .addListener((controller, event) ->
                                                                setOptionsAvailable(
                                                                        event,
                                                                        () -> allowed && !controller.pendingValue(),
                                                                        List.of(
                                                                                globalFovModifier,

                                                                                toggleSprinting,
                                                                                sprintingEffect,

                                                                                potions,
                                                                                bows,
                                                                                flying,
                                                                                fluids
                                                                        )
                                                                )
                                                        )
                                        )
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.fov_effects.sprinting"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.fov_effects.sprinting.description")))
                                .option(
                                        toggleSprinting
                                )
                                .option(
                                        sprintingEffect
                                )
                                .collapsed(!allowed)
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.fov_effects.other"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.fov_effects.other.description")))
                                .option(
                                        potions
                                )
                                .option(
                                        bows
                                )
                                .option(
                                        flying
                                )
                                .option(
                                        fluids
                                )
                                .collapsed(!allowed)
                                .build()
                )
                .build();
    }
}