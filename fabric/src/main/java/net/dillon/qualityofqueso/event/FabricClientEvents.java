package net.dillon.qualityofqueso.event;

import net.dillon.qualityofqueso.keybind.ModKeyMappings;
import net.dillon.qualityofqueso.main.ClientMain;
import net.dillon.qualityofqueso.platform.QualityOfQuesoPlatforms;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

@Environment(EnvType.CLIENT)
public class FabricClientEvents {

    /**
     * Registers all {@code keybindings.}
     */
    public static void registerFabricKeyBindings() {
        ModKeyMappings.initKeybinds();
    }

    /**
     * Registers all {@code client-side events.}
     */
    public static void registerFabricClientEvents() {
        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> ClientMain.afterLevelChangeOrRespawn());

        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> ClientMain.playerDisconnect(client));

        ClientPlayConnectionEvents.JOIN.register((listener, sender, client) -> {
            ClientMain.playerJoin(client);

            if (!QualityOfQuesoPlatforms.getClientPlatform().canSendPacket(client.player)) {
                ClientMain.warnModNotPresent(client);
            }
        });
    }
}