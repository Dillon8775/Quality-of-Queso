package net.dillon.qualityofqueso.main;

import net.blay09.mods.balm.core.BalmRegistrars;
import net.dillon.dillonlib.client.command.ReloadConfigCommand;
import net.dillon.dillonlib.util.BaseOptions;
import net.dillon.dillonlib.util.YaclOneConfigBridge;
import net.dillon.qualityofqueso.config.ConfigurationScreen;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.option.*;
import net.dillon.qualityofqueso.sound.ModSoundEvents;
import net.dillon.qualityofqueso.util.CustomItemGroup;

import java.util.ArrayList;
import java.util.List;

import static net.dillon.dillonlib.core.DillonLibModConfigLibs.isYaclLoaded;

/**
 * The client-side entrypoint for Quality of Queso.
 */
public class ClientMain {

    /**
     * Initializes client-side features.
     */
    public static void cInitialize(BalmRegistrars registrars) {
        ModSoundEvents.registerClientSounds(registrars);

        loadClientConfigs();

        CustomItemGroup.registerCustomItemGroups();

        if (isYaclLoaded()) {
            YaclOneConfigBridge.createInitialParseBridge(ModConstants.MOD_ID, ConfigurationScreen::configScreen);
        }
    }

    /**
     * Loads all client configs.
     */
    private static void loadClientConfigs() {
        List<ModBaseOptionsHandler<?>> handlers = List.of(
                ModClientOptions.INSTANCE,
                ContainerData.INSTANCE,
                LockedContainerSlots.INSTANCE,
                LockedPlayerSlots.INSTANCE,
                MixinOptions.INSTANCE,
                CustomItemGroups.INSTANCE
        );

        List<BaseOptions<?>> instances = new ArrayList<>();
        for (ModBaseOptionsHandler<?> handler : handlers) {
            handler.load();
            instances.add(handler);
        }

        ModConstants.GLOBAL_SORTING_MODE = ModClientOptions.INSTANCE.get().sorting().currentSortingMode;

        ReloadConfigCommand.createReloadable(
                ModConstants.MOD_ID,
                instances
        );
    }
}