package net.dillon.qualityofqueso.util;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;

import static net.dillon.qualityofqueso.option.ClientOptionInstances.*;
import static net.dillon.qualityofqueso.util.ModOptionUtil.*;

/**
 * Options displayed in different Quality of Queso menus.
 */
public class ListOptions {
    private static final String POSITION_CONTROLLER_X_TRANSLATION = "qualityofqueso.options.position_controller_x";
    private static final String POSITION_CONTROLLER_Y_TRANSLATION = "qualityofqueso.options.position_controller_y";

    public static OptionInstance<Boolean> overrideClientTime() {
        return createClientBooleanOption("qualityofqueso.options.override_client_time", true, visualTime().overrideClientTime,
                (options, value) -> options.visualTime().overrideClientTime = value
        );
    }

    public static OptionInstance<Boolean> displayVisualClock() {
        return createClientBooleanOption("qualityofqueso.options.display_visual_clock", true, visualTime().displayVisualClock,
                (options, value) -> options.visualTime().displayVisualClock = value
        );
    }

    public static OptionInstance<Integer> vTime() {
        return new OptionInstance<>("qualityofqueso.options.visual_time",
                OptionInstance.cachedConstantTooltip(Component.translatable("qualityofqueso.options.visual_time.tooltip")),
                (optionText, value) -> Options.genericValueLabel(optionText, Component.literal(formatMinecraftTime(value * 5))),
                new OptionInstance.IntRange(0, 287), visualTime().visualTime, value -> visualTime().visualTime = value);
    }

    public static OptionInstance<Integer> visualTimeSpeed() {
        return createIntegerOption(
                "qualityofqueso.options.visual_time_speed",
                (optionText, value) -> {
                    if (value == 0) {
                        return Options.genericValueLabel(optionText, Component.literal("Freeze"));
                    } else {
                        return Options.genericValueLabel(optionText, Component.literal(value + "%"));
                    }
                },
                0,
                100,
                visualTime().visualTimeSpeed,
                (options, value) -> options.visualTime().visualTimeSpeed = value
        );
    }

    public static OptionInstance<Boolean> syncLocalTime() {
        return createClientBooleanOption("qualityofqueso.options.sync_local_time", true, visualTime().syncLocalTime,
                (options, value) -> options.visualTime().syncLocalTime = value
        );
    }

    public static OptionInstance<Integer> armorStatusXPosition() {
        return createIntegerOption(
                POSITION_CONTROLLER_X_TRANSLATION,
                ModOptionUtil::posFormatted,
                -1200,
                1200,
                hud().armorStatusPosition[0],
                (options, value) -> options.hud().armorStatusPosition[0] = value
        );
    }

    public static OptionInstance<Integer> armorStatusYPosition() {
        return createIntegerOption(
                POSITION_CONTROLLER_Y_TRANSLATION,
                ModOptionUtil::invertedPosFormat,
                -1200,
                25,
                hud().armorStatusPosition[1],
                (options, value) -> options.hud().armorStatusPosition[1] = value
        );
    }

    public static OptionInstance<Integer> itemCounterXPosition() {
        return createIntegerOption(
                POSITION_CONTROLLER_X_TRANSLATION,
                ModOptionUtil::posFormatted,
                -1200,
                1200,
                itemCounter().itemCounterPosition[0],
                (options, value) -> options.itemCounter().itemCounterPosition[0] = value
        );
    }

    public static OptionInstance<Integer> itemCounterYPosition() {
        return createIntegerOption(
                POSITION_CONTROLLER_Y_TRANSLATION,
                ModOptionUtil::invertedPosFormat,
                -1200,
                25,
                itemCounter().itemCounterPosition[1],
                (options, value) -> options.itemCounter().itemCounterPosition[1] = value
        );
    }

    public static OptionInstance<Integer> visualClockXPosition() {
        return createIntegerOption(
                POSITION_CONTROLLER_X_TRANSLATION,
                ModOptionUtil::posFormatted,
                -1200,
                25,
                visualTime().visualClockPosition[0],
                (options, value) -> options.visualTime().visualClockPosition[0] = value
        );
    }

    public static OptionInstance<Integer> visualClockYPosition() {
        return createIntegerOption(
                POSITION_CONTROLLER_Y_TRANSLATION,
                ModOptionUtil::invertedPosFormat,
                -1200,
                25,
                visualTime().visualClockPosition[1],
                (options, value) -> options.visualTime().visualClockPosition[1] = value
        );
    }

    public static OptionInstance<Integer> otherElementsYPosition() {
        return createIntegerOption(
                POSITION_CONTROLLER_Y_TRANSLATION,
                ModOptionUtil::invertedPosFormat,
                -1200,
                25,
                hud().otherElementsY,
                (options, value) -> options.hud().otherElementsY = value
        );
    }

    public static OptionInstance<Integer> itemFrameSearchGlowDuration() {
        return createIntegerOption(
                "qualityofqueso.options.item_frame_search_glow_duration",
                (optionText, value) -> Options.genericValueLabel(optionText, formattedItemFrameGlowDuration(value)),
                0,
                ITEM_FRAME_GLOW_DURATION_MAX_VALUE,
                searching().itemFrameSearchGlowDuration,
                (options, value) -> options.searching().itemFrameSearchGlowDuration = value
        );
    }

    public static OptionInstance<Integer> itemFrameSearchRadius() {
        return new OptionInstance<>("qualityofqueso.options.item_frame_search_radius",
                OptionInstance.cachedConstantTooltip(Component.translatable("qualityofqueso.options.item_frame_search_radius.tooltip")),
                (optionText, value) -> Options.genericValueLabel(optionText, Component.literal(value + " blocks")),
                new OptionInstance.IntRange(10, 256).xmap(value -> value * 2, value -> value / 2, true), searching().itemFrameSearchRadius, value -> searching().itemFrameSearchRadius = value);
    }
}