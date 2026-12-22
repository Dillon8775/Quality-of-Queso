package net.dillon.qualityofqueso.event;

import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.keybind.ModKeyMappings;
import net.dillon.qualityofqueso.main.ClientMain;
import net.dillon.qualityofqueso.platform.QualityOfQuesoPlatforms;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

import static net.dillon.dillonlib.task.ClientTasks.getMinecraft;

@EventBusSubscriber(modid = ModConstants.MOD_ID, value = Dist.CLIENT)
public class NeoForgeClientEvents {

    @SubscribeEvent
    public static void registerKeybindings(RegisterKeyMappingsEvent event) {
        ModKeyMappings.initKeybinds();
    }

    @SubscribeEvent
    public static void onClientJoin(ClientPlayerNetworkEvent.LoggingIn event) {
        Minecraft minecraft = getMinecraft();
        ClientMain.playerJoin(minecraft);

        if (!QualityOfQuesoPlatforms.getClientPlatform().canSendPacket(event.getPlayer())) {
            minecraft.execute(() -> ClientMain.warnModNotPresent(minecraft));
        }
    }

    @SubscribeEvent
    public static void onLevelChange(LevelEvent.Load event) {
        ClientMain.afterLevelChangeOrRespawn();
    }

    @SubscribeEvent
    public static void onClientDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientMain.playerDisconnect(Minecraft.getInstance());
    }
}