package net.dillon.qualityofqueso.mixin.client.util;

import com.mojang.authlib.GameProfile;
import net.dillon.qualityofqueso.hud.counter.ItemTracker;
import net.dillon.qualityofqueso.main.ClientEvents;
import net.dillon.qualityofqueso.sound.OtherSoundEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.dillon.qualityofqueso.helper.GuiHelper.*;
import static net.dillon.qualityofqueso.helper.ModConstants.PLAYER_FALL_DISTANCE;
import static net.dillon.qualityofqueso.helper.ModConstants.SHOULD_WARN_OF_ELYTRA;
import static net.dillon.qualityofqueso.helper.ModHelper.equipmentSlots;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.helper.SoundHelper.playDingSound;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin extends AbstractClientPlayer {
    @Shadow
    @Final
    protected Minecraft minecraft;
    @Unique
    private int elytraWarningCooldown;
    @Unique
    private final boolean[] playedDing = new boolean[4];
    @Unique
    private int armorTimesToPlay;
    @Unique
    private int armorDingCooldown;

    public LocalPlayerMixin(ClientLevel level, GameProfile gameProfile) {
        super(level, gameProfile);
    }

    /**
     * Clears the armor status hud when respawning.
     */
    @Inject(method = "respawn", at = @At("TAIL"))
    private void resetArmorStateWhenRespawning(CallbackInfo ci) {
        if (!modEnabled()) {
            return;
        }

        ClientEvents.afterLevelChangeOrRespawn();
    }

    /**
     * Tracks arrows to display total count near hotbar after firing a bow.
     */
    @Inject(method = "stopUsingItem", at = @At("HEAD"))
    private void onBowUse(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        if (!modEnabled() || player.isCreative() || !player.level().isClientSide() || !client().itemCounter().arrowCounter) {
            return;
        }

        ItemStack useItem = player.getUseItem();
        if (!(useItem.getItem() instanceof ProjectileWeaponItem) || BowItem.getPowerForTime(player.getTicksUsingItem()) < 0.1F) {
            return;
        }

        if (useItem.getItem() instanceof CrossbowItem crossbowItem && !CrossbowItem.isCharged(crossbowItem.getDefaultInstance())) {
            return;
        }

        ItemStack projectile = player.getProjectile(useItem);

        if (!hasInfinity(useItem)) {
            ItemTracker.setShotStack(projectile.isEmpty() ? new ItemStack(Items.ARROW) : projectile.copyWithCount(1));
        }
    }

    /**
     * Warns when the player is falling far enough to need an elytra while one exists in inventory but is not equipped. Also implements armor ding effects.
     */
    @Inject(method = "tick", at = @At("TAIL"))
    private void playDingSounds(CallbackInfo ci) {
        if (!modEnabled()) {
            return;
        }

        LocalPlayer player = (LocalPlayer) (Object) this;

        if (client().dingsAndAlarms().armorDing) {
            boolean triggeredNewLowArmor = false;
            for (int i = 0; i < this.playedDing.length; i++) {
                EquipmentSlot slot = equipmentSlots()[i];
                ItemStack stack = this.getItemBySlot(slot);

                boolean lowDurability = getItemHealthPercentage(stack) < 0.11F;

                // First screenTick entering low durability
                if (lowDurability && !this.playedDing[i]) {
                    this.playedDing[i] = true;
                    triggeredNewLowArmor = true;
                }

                // Reset when durability is no longer low
                if (!lowDurability) {
                    this.playedDing[i] = false;
                }
            }

            if (triggeredNewLowArmor) {
                this.armorTimesToPlay = 3;
            }

            if (this.armorDingCooldown > 0) {
                this.armorDingCooldown--;
            }

            // Play one shared ding queue for armor warnings
            if (this.armorTimesToPlay > 0 && this.armorDingCooldown == 0) {
                playDingSound(OtherSoundEvents.ARMOR_DING_DINGING);
                this.armorTimesToPlay--;
                this.armorDingCooldown = 3;
            }
        }

        if (!client().elytraAlarm().elytraAlarm.enabled()) {
            this.elytraWarningCooldown = 0;
            return;
        }

        boolean hasElytraEquipped = player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA);
        boolean playerHasElytra = false;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.is(Items.ELYTRA)) {
                playerHasElytra = true;
                break;
            }
        }

        PLAYER_FALL_DISTANCE = player.fallDistance;

        SHOULD_WARN_OF_ELYTRA = playerHasElytra
                && !hasElytraEquipped
                && !player.onGround()
                && !player.isFallFlying()
                && !player.getAbilities().mayfly
                && !player.getAbilities().flying
                && (player.gameMode() == GameType.SURVIVAL || player.gameMode() == GameType.ADVENTURE)
                && PLAYER_FALL_DISTANCE >= client().elytraAlarm().minElytraAlarmFallDistance;

        for (String itemName : client().elytraAlarm().elytraAlarmBlacklistedItems) {
            if (isHoldingItem(player, itemName)) {
                SHOULD_WARN_OF_ELYTRA = false;
                break;
            }
        }

        if (!SHOULD_WARN_OF_ELYTRA || client().elytraAlarm().elytraAlarm.indicatorOnly()) {
            this.elytraWarningCooldown = 0;
            return;
        }

        if (this.elytraWarningCooldown <= 0) {
            playDingSound(OtherSoundEvents.ELYTRA_ALARM_RINGING);
            this.elytraWarningCooldown = client().elytraAlarm().elytraAlarmSoundDelayTicks;
            return;
        }

        this.elytraWarningCooldown--;
    }
}