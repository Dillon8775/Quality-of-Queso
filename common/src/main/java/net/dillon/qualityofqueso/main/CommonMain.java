package net.dillon.qualityofqueso.main;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.dillon.dillonlib.annotation.Dill;
import net.dillon.dillonlib.annotation.DillEnv;
import net.dillon.dillonlib.command.ReloadCommonConfigCommand;
import net.dillon.dillonlib.platform.Platforms;
import net.dillon.dillonlib.platform.info.Release;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.option.ModCommonOptions;
import net.dillon.qualityofqueso.packet.ServerPacketHandlers;
import net.dillon.qualityofqueso.packet.clientbound.SyncShulkerStateS2CPacket;
import net.dillon.qualityofqueso.packet.serverbound.*;
import net.dillon.qualityofqueso.platform.QualityOfQuesoPlatforms;
import net.dillon.qualityofqueso.sound.ModSoundEvents;

import java.util.Set;
import java.util.TreeSet;

/**
 * The common entrypoint for them mod.
 */
@Dill(env = DillEnv.COMMON)
public class CommonMain {
    public static Set<String> MOD_IDS = new TreeSet<>();

    /**
     * Initializes the common side of the mod, and client if environment is running on client.
     */
    public static void initializeAndC(BalmRegistrars registrars) {
        if (Platforms.getUniversalPlatform().isEnvironmentClient()) {
            ClientMain.cInitialize(registrars);
        }

        ModSoundEvents.registerCommonSounds(registrars);

        registerPackets();
        loadCommonConfigs();

        QualityOfQuesoPlatforms.getPlatformHelper().addModIds();

        ModConstants.LOGGER.info("Quality of Queso version {} (for {}) loaded successfully!", QualityOfQuesoPlatforms.getPlatform().modVersion(), Balm.platform().name());

        if (QualityOfQuesoPlatforms.getPlatform().release() == Release.BETA) {
            ModConstants.LOGGER.warn("Please be aware that this version of Quality of Queso is marked as beta, use at your own risk!");
        } else if (QualityOfQuesoPlatforms.getPlatform().release() == Release.ALPHA) {
            ModConstants.LOGGER.error("Please note that this version of Quality of Queso is in the alpha state, so there will be unknown bugs. Use at your own risk!");
        }

        if (ModConstants.MOD_INFO.hasUpdate()) {
            ModConstants.LOGGER.warn("A newer version of Quality of Queso is available. Download it here: https://modrinth.com/mod/quality-of-queso/versions");
        }
    }

    /**
     * Loads all common configs.
     */
    private static void loadCommonConfigs() {
        ModCommonOptions.INSTANCE.load();

        ReloadCommonConfigCommand.createReloadableForCommon(
                ModConstants.MOD_ID,
                ModCommonOptions.INSTANCE
        );
    }

    /**
     * Register all packets for the mod.
     */
    private static void registerPackets() {
        Balm.networking().allowClientAndServerOnly(ModConstants.MOD_ID);
        Balm.networking().defineNetworkVersion(ModConstants.MOD_ID, ModConstants.NETWORK_VERSION);

        Balm.networking().registerServerboundPacket(
                GlowSearchC2SPacket.PACKET_TYPE,
                GlowSearchC2SPacket.class,
                GlowSearchC2SPacket.CODEC,
                ServerPacketHandlers::handleGlowPacket
        );

        Balm.networking().registerServerboundPacket(
                ClientPreferencesC2SPacket.PACKET_TYPE,
                ClientPreferencesC2SPacket.class,
                ClientPreferencesC2SPacket.CODEC,
                ServerPacketHandlers::handleClientToServerOptions
        );

        Balm.networking().registerServerboundPacket(
                ManualItemPickupC2SPacket.PACKET_TYPE,
                ManualItemPickupC2SPacket.class,
                ManualItemPickupC2SPacket.CODEC,
                ServerPacketHandlers::handleManualItemPickupIntent
        );

        Balm.networking().registerServerboundPacket(
                RequestShulkerStateC2SPacket.PACKET_TYPE,
                RequestShulkerStateC2SPacket.class,
                RequestShulkerStateC2SPacket.CODEC,
                ServerPacketHandlers::handleRequestShulkerState
        );

        Balm.networking().registerServerboundPacket(
                UpdateShulkerStateC2SPacket.PACKET_TYPE,
                UpdateShulkerStateC2SPacket.class,
                UpdateShulkerStateC2SPacket.CODEC,
                ServerPacketHandlers::handleUpdateShulkerState
        );

        Balm.networking().registerClientboundPacket(
                SyncShulkerStateS2CPacket.PACKET_TYPE,
                SyncShulkerStateS2CPacket.class,
                SyncShulkerStateS2CPacket.CODEC,
                ServerPacketHandlers::handleSyncShulkerState
        );
    }
}