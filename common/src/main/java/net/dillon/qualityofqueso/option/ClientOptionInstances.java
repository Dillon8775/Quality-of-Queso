package net.dillon.qualityofqueso.option;

import java.util.function.Consumer;

import static net.dillon.dillonlib.util.BaseOptions.guardedInstance;

/**
 * Getters for all Quality of Queso's {@code client} option instances.
 */
public class ClientOptionInstances {

    /**
     * @return the general options.
     */
    public static ModClientOptions.GeneralOptions general() {
        return client().general();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.SearchingOptions searching() {
        return client().searching();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.ManagementOptions management() {
        return client().management();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.SortingOptions sorting() {
        return client().sorting();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.LockedSlotOptions lockedSlots() {
        return client().lockedSlots();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.DisplayOptions display() {
        return client().display();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.HudOptions hud() {
        return client().hud();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.GuiOptions gui() {
        return client().gui();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.ItemCounterOptions itemCounter() {
        return client().itemCounter();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.ElytraAlarmOptions elytraAlarm() {
        return client().elytraAlarm();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.DingAndAlarmOptions dingsAndAlarms() {
        return client().dingsAndAlarms();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.EnhancedDurabilityTooltipOptions enhancedDurabilityTooltips() {
        return client().enhancedDurabilityTooltips();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.VisualTimeOptions visualTime() {
        return client().visualTime();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.FogOptions fog() {
        return client().fog();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.FovEffectOptions fovEffects() {
        return client().fovEffects();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.MiscellaneousOptions misc() {
        return client().misc();
    }

    /**
     * @return the general options.
     */
    public static ModClientOptions.Mutable mutable() {
        return client().mutable();
    }

    /**
     * @return the client-options.
     */
    public static ModClientOptions client() {
        return guardedInstance(ModClientOptions.INSTANCE.get());
    }

    /**
     * @return mixin options, unaffected by server configs.
     */
    public static MixinOptions mixins() {
        return guardedInstance(MixinOptions.INSTANCE.get());
    }

    /**
     * @return tracked containers options.
     */
    public static ContainerData containerData() {
        return guardedInstance(ContainerData.INSTANCE.get());
    }

    /**
     * @return locked player slots, respective to the client-player.
     */
    public static LockedPlayerSlots lockedPlayerSlots() {
        return LockedPlayerSlots.INSTANCE.get();
    }

    /**
     * @return locked container slots, for each container in a world.
     */
    public static LockedContainerSlots lockedContainerSlots() {
        return LockedContainerSlots.INSTANCE.get();
    }

    /**
     * @return custom item groups.
     */
    public static CustomItemGroups customItemGroups() {
        return guardedInstance(CustomItemGroups.INSTANCE.get());
    }

    /**
     * Updates the client option instance.
     */
    public static void updateClient(Consumer<ModClientOptions> client) {
        ModClientOptions.INSTANCE.update(client);
    }
}