package net.dillon.qualityofqueso;

import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.main.ServerMain;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(value = ModConstants.MOD_ID, dist = Dist.DEDICATED_SERVER)
public class ServerQoQ {

    public ServerQoQ(ModContainer container, IEventBus modEventBus) {
        ServerMain.sInitialize();
    }
}