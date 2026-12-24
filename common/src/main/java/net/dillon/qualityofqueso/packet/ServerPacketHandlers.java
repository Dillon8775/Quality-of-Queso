package net.dillon.qualityofqueso.packet;

import net.blay09.mods.balm.Balm;
import net.dillon.dillonlib.annotation.Dill;
import net.dillon.dillonlib.annotation.DillEnv;
import net.dillon.dillonlib.task.CommonTasks;
import net.dillon.qualityofqueso.container.ShulkerBlockEntityHolder;
import net.dillon.qualityofqueso.packet.clientbound.SyncShulkerStateS2CPacket;
import net.dillon.qualityofqueso.packet.serverbound.*;
import net.dillon.qualityofqueso.server.DedicatedServerStorage;
import net.dillon.qualityofqueso.server.LockedInventoryStorage;
import net.dillon.qualityofqueso.server.PendingManualPickup;
import net.dillon.qualityofqueso.sound.OtherSoundEvents;
import net.dillon.qualityofqueso.util.tracker.GlowCountdown;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static net.dillon.qualityofqueso.container.ShulkerSyncer.*;
import static net.dillon.qualityofqueso.option.CommonOptionInstances.common;
import static net.dillon.qualityofqueso.option.ModClientOptions.getFormattedGlowDuration;
import static net.dillon.qualityofqueso.sound.ModSoundEvents.getSoundFromRegistration;

/**
 * Server-safe packet handlers used during common packet registration.
 * This class must remain free of client-only Minecraft imports.
 */
@Dill(env = DillEnv.DEDICATED_SERVER)
public class ServerPacketHandlers {

    /**
     * Plays feedback sound at the player's location.
     */
    private static void playSound(ServerPlayer player, OtherSoundEvents otherSoundEvent, float volume) {
        CommonTasks.playSoundFromLiving(player, getSoundFromRegistration(otherSoundEvent.sound()), SoundSource.PLAYERS, volume, 1.0F);
    }

    /**
     * Handles C2S glow-search packet payloads.
     */
    public static void handleGlowPacket(ServerPlayer player, GlowSearchC2SPacket packet) {
        handleGlowPacket(player, packet.query(), packet.matchCase(), packet.clear(), packet.timer(), packet.radius());
    }

    /**
     * Stores the sender's client preference values in dedicated server state.
     */
    public static void handleClientToServerOptions(ServerPlayer player, ClientPreferencesC2SPacket packet) {
        DedicatedServerStorage.INCLUDE_HOTBAR.set(player.getUUID(), packet.includeHotbar());
        DedicatedServerStorage.PERPENDICULAR_QUICK_MOVING.set(player.getUUID(), packet.perpendicularQuickMoving());
        DedicatedServerStorage.LOCKED_INVENTORY.set(player.getUUID(), packet.lockInventory());
    }

    /**
     * Performs manual pickup by allowing one-shot touch on the targeted item entity.
     */
    public static void handleManualItemPickupIntent(ServerPlayer player, ManualItemPickupC2SPacket packet) {
        if (!LockedInventoryStorage.isLockedInventory(player.getUUID()) || !player.isShiftKeyDown()) {
            return;
        }

        if (player.level().getEntity(packet.entityId()) instanceof ItemEntity itemEntity) {
            DedicatedServerStorage.PENDING_MANUAL_PICKUP.set(player.getUUID(), new PendingManualPickup(itemEntity.getId(), player.level().getGameTime() + 2L));
            itemEntity.playerTouch(player);
        }
    }

    /**
     * Responds to a shulker-state request with authoritative server data.
     */
    public static void handleRequestShulkerState(ServerPlayer player, RequestShulkerStateC2SPacket packet) {
        if (player == null || packet == null) {
            return;
        }

        BlockEntity blockEntity = player.level().getBlockEntity(packet.pos());
        if (!(blockEntity instanceof ShulkerBoxBlockEntity shulkerBoxBlockEntity)) {
            return;
        }
        if (!(shulkerBoxBlockEntity instanceof ShulkerBlockEntityHolder shulkerBlockEntityHolder)) {
            return;
        }

        Balm.networking().sendTo(player, new SyncShulkerStateS2CPacket(
                packet.pos(),
                shulkerBlockEntityHolder.getSortingMode(),
                shulkerBlockEntityHolder.getFilteringMode(),
                shulkerBlockEntityHolder.isTagFiltered(),
                shulkerBlockEntityHolder.isLocked(),
                itemsToCsv(shulkerBlockEntityHolder.getFilterItems()),
                intsToCsv(shulkerBlockEntityHolder.getLockedSlots())
        ));
    }

    /**
     * Applies incoming shulker-state updates and sends canonical state back to the player.
     */
    public static void handleUpdateShulkerState(ServerPlayer player, UpdateShulkerStateC2SPacket packet) {
        if (player == null || packet == null) {
            return;
        }

        BlockEntity blockEntity = player.level().getBlockEntity(packet.pos());
        if (!(blockEntity instanceof ShulkerBoxBlockEntity shulkerBoxBlockEntity)) {
            return;
        }
        if (!(shulkerBoxBlockEntity instanceof ShulkerBlockEntityHolder shulkerBlockEntityHolder)) {
            return;
        }

        ShulkerBlockEntityHolder.writeShulkerBlockEntityHolder(
                shulkerBlockEntityHolder,
                shulkerBoxBlockEntity,
                packet.sortingMode(),
                packet.filteringMode(),
                packet.tagMode(),
                packet.locked(),
                parseItemsCsv(packet.filterItemsCsv()),
                parseIntsCsv(packet.lockedSlotsCsv())
        );

        Balm.networking().sendTo(player, new SyncShulkerStateS2CPacket(
                packet.pos(),
                shulkerBlockEntityHolder.getSortingMode(),
                shulkerBlockEntityHolder.getFilteringMode(),
                shulkerBlockEntityHolder.isTagFiltered(),
                shulkerBlockEntityHolder.isLocked(),
                itemsToCsv(shulkerBlockEntityHolder.getFilterItems()),
                intsToCsv(shulkerBlockEntityHolder.getLockedSlots())
        ));
    }

    /**
     * Bridges S2C shulker sync handling to the client-only handler without
     * directly referencing client classes from common/server classloading paths.
     */
    public static void handleSyncShulkerState(Player player, SyncShulkerStateS2CPacket packet) {
        if (player == null || packet == null || !player.level().isClientSide()) {
            return;
        }

        try {
            Class<?> handlerClass = Class.forName("net.dillon.qualityofqueso.packet.ClientPacketHandlers");
            handlerClass
                    .getMethod("handleSyncShulkerState", Player.class, SyncShulkerStateS2CPacket.class)
                    .invoke(null, player, packet);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to dispatch client shulker sync handler.", e);
        }
    }

    /**
     * Applies glow or clear behavior to nearby item frames based on payload options.
     */
    public static void handleGlowPacket(ServerPlayer player, String query, boolean matchCase, boolean clear, int timer, int radius) {
        if (!common().enableMod || !common().itemFrameSearching) {
            return;
        }

        ServerLevel world = player.level();
        Vec3 playerPos = player.position();

        List<ItemFrame> nearbyFrames = world.getEntitiesOfClass(ItemFrame.class,
                new AABB(playerPos.add(-radius, -radius, -radius), playerPos.add(radius, radius, radius)),
                frame -> {
                    String[] terms = query.split(",");

                    if (clear) {
                        return true;
                    }

                    ItemStack stack = frame.getItem();
                    if (stack.isEmpty()) {
                        return false;
                    }

                    String rawItemName = stack.getHoverName().getString().toLowerCase();
                    for (String term : terms) {
                        String trimmed = term.trim().toLowerCase();
                        if (matchCase ? rawItemName.matches(trimmed) : rawItemName.contains(trimmed)) {
                            return true;
                        }
                    }
                    return false;
                });

        int searched = 0;
        for (ItemFrame frame : nearbyFrames) {
            boolean alreadyGlowing = frame.isCurrentlyGlowing();
            frame.setGlowingTag(!clear);
            searched++;
            if (clear && !alreadyGlowing) {
                searched--;
            }

            if (!clear && timer != 0) {
                ((GlowCountdown) frame).startGlowCountdown(timer);
            }
        }

        if (clear) {
            player.sendSystemMessage(Component.translatable("qualityofqueso.item_frame_searcher.cleared", searched).withStyle(ChatFormatting.BLUE), false);
            playSound(player, OtherSoundEvents.ITEM_FRAMES_GLOW_REMOVED, 1.0F);
            return;
        }

        if (nearbyFrames.isEmpty()) {
            player.sendSystemMessage(matchCase ?
                    Component.translatable("qualityofqueso.item_frame_searcher.found_none.match_case", searched, query).withStyle(ChatFormatting.RED) :
                    Component.translatable("qualityofqueso.item_frame_searcher.found_none", searched, query).withStyle(ChatFormatting.RED), false);
            playSound(player, OtherSoundEvents.ITEM_FRAME_SEARCH_FAILED, 2.0F);
            return;
        }

        if (timer == 0) {
            player.sendSystemMessage(matchCase ?
                    Component.translatable("qualityofqueso.item_frame_searcher.without_timer.match_case", searched, query).withStyle(ChatFormatting.GREEN) :
                    Component.translatable("qualityofqueso.item_frame_searcher.without_timer", searched, query).withStyle(ChatFormatting.GREEN));
        } else {
            String formattedTime = getFormattedGlowDuration(timer);
            player.sendSystemMessage(matchCase ?
                    Component.translatable("qualityofqueso.item_frame_searcher.with_timer.match_case", searched, query, formattedTime).withStyle(ChatFormatting.GREEN) :
                    Component.translatable("qualityofqueso.item_frame_searcher.with_timer", searched, query, formattedTime).withStyle(ChatFormatting.GREEN), false);
        }
        playSound(player, OtherSoundEvents.ITEM_FRAMES_FOUND, 1.0F);
    }
}