package net.dillon.qualityofqueso.util.data;

import net.dillon.qualityofqueso.debug.ModDebugScreenEntries;
import net.dillon.qualityofqueso.option.ModClientOptions;
import net.dillon.qualityofqueso.option.ModCommonOptions;
import net.dillon.qualityofqueso.option.custom.fov.Bows;
import net.dillon.qualityofqueso.option.custom.general.Theme;
import net.dillon.qualityofqueso.option.custom.general.Tooltips;
import net.dillon.qualityofqueso.option.custom.management.core.QuickDrop;
import net.dillon.qualityofqueso.option.custom.management.core.Swapping;
import net.dillon.qualityofqueso.option.custom.management.core.Transferring;
import net.dillon.qualityofqueso.option.custom.management.display.FilteringButton;
import net.dillon.qualityofqueso.option.custom.management.display.IncludeHotbarButton;
import net.dillon.qualityofqueso.option.custom.management.locked_slots.ShowLock;
import net.dillon.qualityofqueso.option.custom.searching.QuickSearch;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.network.chat.Component;

import static net.dillon.dillonlib.task.ClientTasks.resetDebugScreenEntry;
import static net.dillon.dillonlib.task.ClientTasks.setDebugEntryStatus;
import static net.dillon.qualityofqueso.helper.ModHelper.saveAndApplyChanges;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.updateClient;

/**
 * Stores a profile.
 */
public enum Profile {
    BASIC(Component.translatable("qualityofqueso.profile.basic").withStyle(ChatFormatting.BOLD)) {
        @Override
        public void configure() {
            super.configure();
            saveAndApplyChanges();
        }
    },

    INVENTORY_MACHINIST(Component.translatable("qualityofqueso.profile.inventory_machinist").withStyle(ChatFormatting.AQUA)) {
        @Override
        public void configure() {
            super.configure();
            updateClient(client -> {
                client.searching().saveSearchText = true;

                client.management().quickDrop = QuickDrop.BUTTON_OR_SHORTCUT_KEY;
                client.management().swapping = Swapping.BUTTON_OR_SHORTCUT_KEY;

                client.lockedSlots().showLock = ShowLock.EVERYWHERE;
            });
        }
    },

    PVP(Component.translatable("qualityofqueso.profile.pvp").withStyle(ChatFormatting.RED)) {
        @Override
        public void configure() {
            super.configure();
            updateClient(client -> {
                client.searching().quickSearch = QuickSearch.CREATIVE_MENU;

                client.management().transferring = Transferring.OFF;
                client.management().containerFiltering = false;

                client.display().hideBulkCraft = true;
                client.display().hideLockInventory = true;
                client.display().displayIncludeHotbar = IncludeHotbarButton.CONTAINER_SCREENS_ONLY;
                client.display().displayFiltering = FilteringButton.FILTERED_CONTAINERS_ONLY;

                client.gui().autoCloseRecipeBook = true;
                client.gui().antiRageQuit = true;
                client.gui().forceAntiRageQuit = true;

                client.enhancedDurabilityTooltips().showPercentage = true;
                client.enhancedDurabilityTooltips().showDot = true;

                client.itemCounter().alwaysShowArrowCounter = true;

                client.fovEffects().bows = Bows.QUICK_PULL;

                client.fog().allFog = false;

                client.elytraAlarm().minFallDistance = 15;

                client.dingsAndAlarms().minMobHitDingDistance = 10;
                client.dingsAndAlarms().showTimeUntilAlarmSounds = true;

                client.misc().redArmorTint = true;
            });

            ModCommonOptions.INSTANCE.update(common -> common.inventoryLocking = false);

            setDebugEntryStatus(ModDebugScreenEntries.SIMPLE_FPS, DebugScreenEntryStatus.ALWAYS_ON);
        }
    },

    EXPLORER(Component.translatable("qualityofqueso.profile.explorer").withStyle(ChatFormatting.YELLOW)) {
        @Override
        public void configure() {
            super.configure();
            updateClient(client -> {
                client.searching().itemFrameSearchRadius = 512;
                client.searching().itemFrameSearchGlowDuration = 0;

                client.fog().overworldFogIntensity = 25;
                client.fog().netherFogIntensity = 25;

                client.dingsAndAlarms().minMobHitDingDistance = 10;
            });

            setDebugEntryStatus(ModDebugScreenEntries.SIMPLE_COORDINATES, DebugScreenEntryStatus.ALWAYS_ON);
            setDebugEntryStatus(ModDebugScreenEntries.ACCURATE_FACING, DebugScreenEntryStatus.ALWAYS_ON);
            setDebugEntryStatus(ModDebugScreenEntries.ROTATION, DebugScreenEntryStatus.IN_OVERLAY);
            setDebugEntryStatus(ModDebugScreenEntries.DATE, DebugScreenEntryStatus.IN_OVERLAY);
            setDebugEntryStatus(ModDebugScreenEntries.IN_GAME_TIME, DebugScreenEntryStatus.ALWAYS_ON);
        }
    },

    TECHNICALIST(Component.translatable("qualityofqueso.profile.technicalist").withStyle(ChatFormatting.GOLD)) {
        @Override
        public void configure() {
            super.configure();
            updateClient(client -> {
                client.general().tooltips = Tooltips.OFF;

                client.searching().itemFrameSearchRadius = 512;
                client.searching().itemFrameSearchGlowDuration = 0;

                client.enhancedDurabilityTooltips().showPercentage = true;
                client.enhancedDurabilityTooltips().showDot = true;

                client.itemCounter().countEnderChest = true;
                client.itemCounter().displayTotalWithStacks = true;

                client.fog().allFog = false;

                client.dingsAndAlarms().minMobHitDingDistance = 10;
                client.dingsAndAlarms().showTimeUntilAlarmSounds = true;

                client.misc().redArmorTint = true;
            });

            setDebugEntryStatus(ModDebugScreenEntries.SIMPLE_COORDINATES, DebugScreenEntryStatus.ALWAYS_ON);
            setDebugEntryStatus(ModDebugScreenEntries.SIMPLE_FPS, DebugScreenEntryStatus.ALWAYS_ON);
            setDebugEntryStatus(ModDebugScreenEntries.ACCURATE_FACING, DebugScreenEntryStatus.ALWAYS_ON);
            setDebugEntryStatus(ModDebugScreenEntries.ROTATION, DebugScreenEntryStatus.IN_OVERLAY);
            setDebugEntryStatus(ModDebugScreenEntries.PLAY_TIME, DebugScreenEntryStatus.ALWAYS_ON);
            setDebugEntryStatus(ModDebugScreenEntries.DATE, DebugScreenEntryStatus.ALWAYS_ON);
            setDebugEntryStatus(ModDebugScreenEntries.IN_GAME_TIME, DebugScreenEntryStatus.ALWAYS_ON);

            setDebugEntryStatus(DebugScreenEntries.FPS, DebugScreenEntryStatus.NEVER);
            setDebugEntryStatus(DebugScreenEntries.PLAYER_SPEED, DebugScreenEntryStatus.ALWAYS_ON);
            setDebugEntryStatus(DebugScreenEntries.LOOKING_AT_BLOCK_STATE, DebugScreenEntryStatus.IN_OVERLAY);
        }
    };

    private final Component name;

    Profile(final Component name) {
        this.name = name;
    }

    /**
     * Configures the profile.
     */
    public void configure() {
        Theme theme = client().general().theme;
        ModClientOptions.Mutable mutable = client().mutable();

        ModClientOptions.INSTANCE.setInstance(new ModClientOptions());
        updateClient(client -> {
            client.general().theme = theme;
            client.setMutable(mutable);
            client.mutable().lastSelectedProfile = this;
        });
        ModCommonOptions.INSTANCE.update(common -> common.inventoryLocking = true);

        setDebugEntryStatus(ModDebugScreenEntries.LOCAL_TIME, DebugScreenEntryStatus.ALWAYS_ON);
        resetDebugScreenEntry(ModDebugScreenEntries.IN_GAME_TIME);
        resetDebugScreenEntry(ModDebugScreenEntries.DATE);

        resetDebugScreenEntry(ModDebugScreenEntries.SIMPLE_COORDINATES);
        resetDebugScreenEntry(ModDebugScreenEntries.SIMPLE_FPS);
        resetDebugScreenEntry(ModDebugScreenEntries.ACCURATE_FACING);
        resetDebugScreenEntry(ModDebugScreenEntries.ROTATION);
        resetDebugScreenEntry(ModDebugScreenEntries.PLAY_TIME);

        setDebugEntryStatus(DebugScreenEntries.PLAYER_SPEED, DebugScreenEntryStatus.NEVER);
        setDebugEntryStatus(DebugScreenEntries.LOOKING_AT_BLOCK_STATE, DebugScreenEntryStatus.NEVER);
    }

    /**
     * @return the profile name.
     */
    public Component getProfileName() {
        return this.name;
    }
}