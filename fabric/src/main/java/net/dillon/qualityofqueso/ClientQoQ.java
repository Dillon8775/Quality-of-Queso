package net.dillon.qualityofqueso;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import static net.dillon.qualityofqueso.event.FabricClientEvents.registerFabricClientEvents;
import static net.dillon.qualityofqueso.event.FabricClientEvents.registerFabricKeyBindings;

@Environment(EnvType.CLIENT)
public class ClientQoQ implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        registerFabricClientEvents();
        registerFabricKeyBindings();
    }
}