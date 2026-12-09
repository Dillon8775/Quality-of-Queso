package net.dillon.qualityofqueso;

import net.dillon.qualityofqueso.main.ServerMain;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
public class ServerQoQ implements DedicatedServerModInitializer {

    @Override
    public void onInitializeServer() {
        ServerMain.sInitialize();
    }
}