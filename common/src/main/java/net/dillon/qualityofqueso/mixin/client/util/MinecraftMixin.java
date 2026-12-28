package net.dillon.qualityofqueso.mixin.client.util;

import net.dillon.qualityofqueso.event.management.LockedSlotEvents;
import net.dillon.qualityofqueso.keybind.ModKeyMappings;
import net.dillon.qualityofqueso.screen.ItemFrameSearchScreen;
import net.dillon.qualityofqueso.sound.BundleInsertFailSoundEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.dillon.dillonlib.task.ClientTasks.openScreen;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.helper.SoundHelper.playButtonInactiveSound;
import static net.dillon.qualityofqueso.keybind.ModKeyMappings.OPEN_ITEM_FRAME_SEARCH_GUI;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    @Final
    public Options options;
    @Shadow
    @Nullable
    public LocalPlayer player;

    /**
     * Prevents the swap item key from swapping out an item in a locked offhand slot while in-game.
     */
    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void preventSwappingLockedOffhand(CallbackInfo ci) {
        if (!modEnabled() || player == null) {
            return;
        }

        // Open item frame search GUI
        if (ModKeyMappings.canSearchItemFrames()) {
            while (OPEN_ITEM_FRAME_SEARCH_GUI.isActiveAndDown()) {
                openScreen(new ItemFrameSearchScreen(null));
            }
        }

        // Prevent equipping of locked player slots
        if (LockedSlotEvents.isLockedAndEquipped(player, EquipmentSlot.OFFHAND)) {
            // Consume the clicks before vanilla does, so that the swap packet is never sent
            while (this.options.keySwapOffhand.consumeClick()) {
                playButtonInactiveSound(BundleInsertFailSoundEvents.SWAP_REJECTED);
            }
        }
    }
}