package net.dillon.qualityofqueso.main;

import net.dillon.dillonlib.client.component.builder.TextBuilder;
import net.dillon.dillonlib.command.ReloadClientConfigCommand;
import net.dillon.dillonlib.task.CommonTasks;
import net.dillon.dillonlib.util.BaseOptions;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.hud.counter.ItemTracker;
import net.dillon.qualityofqueso.keybind.ModKeyMappings;
import net.dillon.qualityofqueso.option.*;
import net.dillon.qualityofqueso.util.data.CustomItemGroup;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.TextColor;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static net.dillon.dillonlib.client.balm.BalmHelper.fullKumaKeyMappingAsString;
import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.helper.ModConstants.MOD_INFO;
import static net.dillon.qualityofqueso.helper.ModHelper.*;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.*;

/**
 * The client entrypoint for the mod.
 */
public class ClientMain {

    /**
     * Initializes the client of the mod.
     */
    protected static void cInitialize() {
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

        if (!(new HashSet<>(management().horizontalButtonLayout).containsAll(ModClientOptions.DEFAULT_HORIZONTAL_BUTTON_LAYOUT))) {
            updateClient(client -> client.management().horizontalButtonLayout = ModClientOptions.DEFAULT_HORIZONTAL_BUTTON_LAYOUT);
            ModConstants.LOGGER.warn("Horizontal button layout is missing entries, resetting");
        }

        if (!(new HashSet<>(management().verticalButtonLayout).containsAll(ModClientOptions.DEFAULT_VERTICAL_BUTTON_LAYOUT))) {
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
        if (isOnServer() && gui().forceAntiRageQuit) {
            gui().antiRageQuit = true;
            saveAndApplyChanges();
        }

        executeIfClientPlayer(localPlayer -> {
            if (!mutable().welcomed) {
                localPlayer.sendSystemMessage(
                        TextBuilder.create(
                                Component.translatable("qualityofqueso.welcome", fullKumaKeyMappingAsString(ModKeyMappings.OPEN_QUALITY_OF_QUESO_MAIN_MENU)))
                                .clickEvent(
                                        new ClickEvent.OpenUrl(URI.create(MOD_INFO.link()))
                                )
                                .build(ChatFormatting.GOLD)
                );
                updateClient(client -> client.mutable().welcomed = true);
            }

            if (misc().serverWarnings && isOnServer()) {
                for (String server : mutable().bannedServers) {
                    String serverIp = getCurrentServerIp(false);

                    if (serverIp.contains(server)) {
                        localPlayer.sendSystemMessage(Component.translatable("qualityofqueso.gui.banned_server",
                                Component.literal(serverIp).withStyle(ChatFormatting.DARK_RED)));
                    }
                }
            }

            if (CustomItemGroup.ERROR_PARSING_FILE) {
                localPlayer.sendSystemMessage(
                        TextBuilder.create(Component.translatable("qualityofqueso.custom_item_group_file_parse_failed"))
                                .hoverAndClickEvent(
                                        new HoverEvent.ShowText(Component.literal(CustomItemGroup.PARSING_ERROR)),
                                        new ClickEvent.OpenFile(CustomItemGroup.filePath())
                                )
                                .build(ChatFormatting.RED)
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

        if (misc().serverWarnings && minecraft.player != null) {
            minecraft.player.sendSystemMessage(Component.translatable("qualityofqueso.gui.mod_not_installed"));
        }
    }
}