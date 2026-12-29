package net.dillon.qualityofqueso.main;

import net.blay09.mods.balm.core.BalmRegistrars;
import net.dillon.dillonlib.command.ReloadClientConfigCommand;
import net.dillon.dillonlib.task.CommonTasks;
import net.dillon.dillonlib.util.BaseOptions;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.hud.counter.ItemTracker;
import net.dillon.qualityofqueso.option.*;
import net.dillon.qualityofqueso.sound.ModSoundEvents;
import net.dillon.qualityofqueso.util.data.CustomItemGroup;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.helper.ModConstants.MOD_INFO;
import static net.dillon.qualityofqueso.helper.ModHelper.*;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.updateClient;

/**
 * The client entrypoint for the mod.
 */
public class ClientMain {

    /**
     * Initializes the client of the mod.
     */
    protected static void cInitialize(BalmRegistrars registrars) {
        ModSoundEvents.registerClientSounds(registrars);

        loadClientConfigs();

        CustomItemGroup.registerCustomItemGroups();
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

        if (!(new HashSet<>(client().management().horizontalButtonLayout).containsAll(ModClientOptions.DEFAULT_HORIZONTAL_BUTTON_LAYOUT))) {
            updateClient(client -> client.management().horizontalButtonLayout = ModClientOptions.DEFAULT_HORIZONTAL_BUTTON_LAYOUT);
            ModConstants.LOGGER.warn("Horizontal button layout is missing entries, resetting");
        }

        if (!(new HashSet<>(client().management().verticalButtonLayout).containsAll(ModClientOptions.DEFAULT_VERTICAL_BUTTON_LAYOUT))) {
            updateClient(client -> client.management().verticalButtonLayout = ModClientOptions.DEFAULT_VERTICAL_BUTTON_LAYOUT);
            ModConstants.LOGGER.warn("Vertical button layout is missing entries, resetting");
        }

        ModConstants.GLOBAL_SORTING_MODE = ModClientOptions.INSTANCE.get().sorting().currentSortingMode;

        ReloadClientConfigCommand.createReloadableForClient(
                ModConstants.MOD_ID,
                instances
        );
    }

    /**
     * Calls when a player changes dimensions or respawns.
     */
    public static void afterLevelChangeOrRespawn() {
        resetArmorHudState();
        ItemTracker.reset();
    }

    /**
     * Calls when a player disconnects from a world.
     */
    public static void playerDisconnect(Minecraft minecraft) {
        afterLevelChangeOrRespawn();
        ModClientOptions.INSTANCE.save();
    }

    /**
     * Calls when a player joins a world.
     */
    public static void playerJoin(Minecraft minecraft) {
        if (isOnServer() && client().gui().forceAntiRageQuit) {
            client().gui().antiRageQuit = true;
            saveAndApplyChanges();
        }

        executeIfClientPlayer(localPlayer -> {
            if (client().misc().serverWarnings && isOnServer()) {
                for (String server : client().mutable().bannedServers) {
                    String serverIp = getCurrentServerIp(false);

                    if (serverIp.contains(server)) {
                        localPlayer.sendSystemMessage(Component.translatable("qualityofqueso.gui.banned_server",
                                Component.literal(serverIp).withStyle(ChatFormatting.DARK_RED)));
                    }
                }
            }

            if (CustomItemGroup.ERROR_PARSING_FILE) {
                localPlayer.sendSystemMessage(Component.translatable("qualityofqueso.custom_item_group_file_parse_failed")
                        .withStyle(ChatFormatting.RED)
                        .withStyle(
                                Style.EMPTY
                                        .withHoverEvent(
                                                new HoverEvent.ShowText(Component.literal(CustomItemGroup.PARSING_ERROR))
                                        )
                                        .withClickEvent(
                                                new ClickEvent.OpenFile(CustomItemGroup.filePath())
                                        )
                        )
                );
            }

            CommonTasks.sendUpdateMessage(MOD_INFO, localPlayer, TextColor.GOLD.getValue());
        });

        sendClientPreferencesToServer();
    }

    /**
     * Warns the user that certain features won't be available because the server doesn't have the mod installed.
     */
    public static void warnModNotPresent(Minecraft minecraft) {
        if (!modEnabled()) {
            return;
        }

        if (client().misc().serverWarnings && minecraft.player != null) {
            minecraft.player.sendSystemMessage(Component.translatable("qualityofqueso.gui.mod_not_installed"));
        }
    }
}