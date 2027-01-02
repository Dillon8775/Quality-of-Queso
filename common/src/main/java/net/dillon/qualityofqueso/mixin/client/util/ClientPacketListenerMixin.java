package net.dillon.qualityofqueso.mixin.client.util;

import net.dillon.qualityofqueso.hud.counter.ItemTracker;
import net.dillon.qualityofqueso.util.data.DeathLayoutHistory;
import net.dillon.qualityofqueso.util.tracker.MobHitDingTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.dillon.dillonlib.task.ClientTasks.getLocalPlayer;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.dingsAndAlarms;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.itemCounter;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Shadow
    private ClientLevel level;

    /**
     * Records the player inventory with the corresponding slots to the player can easily re-organize their inventory upon restoring all items.
     */
    @Inject(method = "handlePlayerCombatKill", at = @At("HEAD"))
    private void cacheInventorySlots(ClientboundPlayerCombatKillPacket packet, CallbackInfo ci) {
        // This method is first called on the network thread, and then again on the main thread
        if (!Minecraft.getInstance().isSameThread()) {
            return;
        }

        LocalPlayer player = getLocalPlayer();
        if (player == null || packet.playerId() != player.getId()) {
            return;
        }
        DeathLayoutHistory.capture(player);
    }

    /**
     * Tracks the item that was {@code picked up} to display near the hotbar.
     */
    @Inject(method = "handleTakeItemEntity", at = @At("HEAD"))
    private void trackPickedUpItem(ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
        if (!modEnabled() || !itemCounter().displayOnPickup) {
            return;
        }

        if (packet == null) {
            return;
        }

        if (this.level.getEntity(packet.playerId()) == null || this.level.getEntity(packet.itemId()) == null) {
            return;
        }

        Entity entity = this.level.getEntity(packet.itemId());

        LocalPlayer player = getLocalPlayer();
        if (player == null) {
            return;
        }

        if (this.level.getEntity(packet.playerId()) == null) {
            return;
        }

        try {
            if (this.level.getEntity(packet.playerId()).getId() != player.getId()) {
                return;
            }
        } catch (NullPointerException e) {
            throw new NullPointerException("Unable to send item pickup status because \"ClientLevel.getEntity(int)\" is null.");
        }

        ItemStack stack ;
        if (entity instanceof ItemEntity itemEntity) {
            stack = itemEntity.getItem();
        } else if (entity instanceof AbstractArrow arrow) {
            stack = arrow.getPickupItemStackOrigin();
        } else {
            return;
        }

        if (!stack.isStackable()) {
            return;
        }
        ItemTracker.setBaseStack(stack);
    }

    /**
     * Queues the {@code mob, hit, ding!} sound effect when hitting a mob from a certain amount of blocks away.
     */
    @Inject(method = "handleDamageEvent", at = @At("HEAD"))
    private void playMobHitDing(ClientboundDamageEventPacket packet, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!modEnabled() || !dingsAndAlarms().mobHitDing || minecraft.player == null) {
            return;
        }

        Entity hitEntity = this.level.getEntity(packet.entityId());
        if (!(hitEntity instanceof LivingEntity)) {
            return;
        }

        DamageSource source = packet.getSource(this.level);
        Entity sourceEntity = source.getEntity();
        Entity directEntity = source.getDirectEntity();
        if (!(directEntity instanceof AbstractArrow) || sourceEntity == null || !sourceEntity.getUUID().equals(minecraft.player.getUUID())) {
            return;
        }

        double minDistance = dingsAndAlarms().minMobHitDingDistance;
        if (minecraft.player.distanceToSqr(hitEntity) >= minDistance * minDistance) {
            // Evaluate kill state one screenTick later, after the client receives health/death updates.
            MobHitDingTracker.queueHit(hitEntity.getId(), this.level.getGameTime() + 1L, hitEntity instanceof Player);
        }
    }
}