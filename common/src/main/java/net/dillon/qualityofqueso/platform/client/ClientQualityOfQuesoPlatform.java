package net.dillon.qualityofqueso.platform.client;

import com.mojang.brigadier.CommandDispatcher;
import net.dillon.dillonlib.client.component.button.PlatformMenuButton;
import net.dillon.dillonlib.command.feedback.ClientCommandFeedback;
import net.dillon.dillonlib.platform.client.ClientModPlatform;
import net.dillon.qualityofqueso.command.QuesoAlarmCommand;
import net.dillon.qualityofqueso.command.QuesoCustomItemGroupsCommand;
import net.dillon.qualityofqueso.command.QuesoStopwatchCommand;
import net.dillon.qualityofqueso.command.QuesoTimerCommand;
import net.dillon.qualityofqueso.debug.*;
import net.dillon.qualityofqueso.helper.ButtonHelper;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.helper.ModHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

import java.util.List;
import java.util.function.Function;

public abstract class ClientQualityOfQuesoPlatform extends ClientModPlatform {

    @Override
    public String modId() {
        return ModConstants.MOD_ID;
    }

    @Override
    public abstract boolean canSendPacket(LocalPlayer localPlayer);

    @Override
    public void clientRuntimeTick(Minecraft minecraft, LocalPlayer localPlayer) {
        if (!ModHelper.modEnabled()) {
            return;
        }

        // Tick all runtime events
        ModHelper.tickRuntime(minecraft);
    }

    @Override
    public void clientGameTick(Minecraft minecraft, LocalPlayer localPlayer) {
        if (!ModHelper.modEnabled()) {
            return;
        }

        // Tick all game events
        ModHelper.tickGame();
    }

    @Override
    public <S> void registerClientCommands(CommandDispatcher<S> dispatcher, Function<S, ClientCommandFeedback> feedback, CommandBuildContext commandRegistryAccess) {
        dispatcher.register(QuesoAlarmCommand.create(feedback));
        dispatcher.register(QuesoStopwatchCommand.create(feedback));
        dispatcher.register(QuesoTimerCommand.create(feedback));
        dispatcher.register(QuesoCustomItemGroupsCommand.create(feedback));
    }

    @Override
    public void registerDebugEntries(WritableRegistry<DebugScreenEntry> registry) {
        Registry.register(registry, ModDebugScreenEntries.DATE.entry(), new DateDebugEntry());
        Registry.register(registry, ModDebugScreenEntries.IN_GAME_TIME.entry(), new InGameTimeDebugEntry());
        Registry.register(registry, ModDebugScreenEntries.LOCAL_TIME.entry(), new RealLifeTimeDebugEntry());
        Registry.register(registry, ModDebugScreenEntries.ALARMS_AND_TIMERS.entry(), new AlarmsAndTimersDebugEntry());
        Registry.register(registry, ModDebugScreenEntries.SIMPLE_COORDINATES.entry(), new SimpleCoordinatesDebugEntry());
        Registry.register(registry, ModDebugScreenEntries.SIMPLE_FPS.entry(), new SimpleFpsDebugEntry());
        Registry.register(registry, ModDebugScreenEntries.ROTATION.entry(), new RotationDebugEntry());
        Registry.register(registry, ModDebugScreenEntries.ACCURATE_FACING.entry(), new AccurateFacingDebugEntry());
        Registry.register(registry, ModDebugScreenEntries.PLAY_TIME.entry(), new PlayTimeDebugEntry());
        Registry.register(registry, ModDebugScreenEntries.POTION_EFFECTS.entry(), new PotionEffectsDebugEntry());
        ModDebugScreenEntries.createProfile();
    }

    @Override
    public List<PlatformMenuButton> menuButtons() {
        return List.of(
                PlatformMenuButton.builder(ButtonHelper.createMainMenuButton())
                        .build()
        );
    }
}