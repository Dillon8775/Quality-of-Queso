package net.dillon.qualityofqueso.mixin.client.util;

import net.dillon.qualityofqueso.container.ContainerSyncer;
import net.dillon.qualityofqueso.container.CopperFilter;
import net.dillon.qualityofqueso.event.management.LockedSlotEvents;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.hud.counter.ItemTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.container.ContainerSyncer.isValidBlockEntity;
import static net.dillon.qualityofqueso.helper.GuiHelper.isHoldingItem;
import static net.dillon.qualityofqueso.helper.ModConstants.DEFAULT_TRACKED_CONTAINER_COOLDOWN;
import static net.dillon.qualityofqueso.helper.ModConstants.TRACKED_CONTAINER_COOLDOWN;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.helper.SoundHelper.playBundleInsertSound;
import static net.dillon.qualityofqueso.helper.SoundHelper.playButtonInactiveSound;
import static net.dillon.qualityofqueso.hud.ModHudElement.isLockedHotbarSlot;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.*;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
    @Unique
    private ItemStack stackBeforeGuiThrow = ItemStack.EMPTY;
    @Unique
    private int slotBeforeGuiThrow = -1;

    /**
     * Leaves one item behind when taking stacks out of copper golem filtered containers.
     */
    @Inject(method = "handleContainerInput", at = @At("HEAD"), cancellable = true)
    private void leaveOneInCopperFilteredContainer(int containerId, int slotIndex, int buttonNum, ContainerInput containerInput, Player player, CallbackInfo ci) {
        if (CopperFilter.handleClick(containerId, slotIndex, buttonNum, containerInput)) {
            ci.cancel();
        }
    }

    /**
     * Tracks the item that the player is going to drop {@code from a GUI screen.}
     */
    @Inject(method = "handleContainerInput", at = @At("HEAD"))
    private void cacheStackBeforeThrowFromGUI(int containerId, int slotIndex, int buttonNum, ContainerInput containerInput, Player player, CallbackInfo ci) {
        this.stackBeforeGuiThrow = ItemStack.EMPTY;
        this.slotBeforeGuiThrow = -1;
        if (containerInput != ContainerInput.THROW || player == null || slotIndex < 0) {
            return;
        }

        try {
            this.stackBeforeGuiThrow = player.containerMenu.getSlot(slotIndex).getItem().copy();
            this.slotBeforeGuiThrow = slotIndex;
        } catch (IndexOutOfBoundsException ignored) {
        }
    }

    /**
     * Tracks items to display total count near hotbar (when thrown {@code from a GUI screen}).
     */
    @Inject(method = "handleContainerInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V"))
    private void onThrowFromGUI(int containerId, int slotIndex, int buttonNum, ContainerInput containerInput, Player player, CallbackInfo ci) {
        if (!modEnabled() || !itemCounter().displayOnThrow || containerInput != ContainerInput.THROW) {
            return;
        }

        try {
            ItemStack stack = player.containerMenu.getSlot(slotIndex).getItem();
            if (stack.isEmpty() && slotIndex == this.slotBeforeGuiThrow) {
                stack = this.stackBeforeGuiThrow;
            }
            if (stack.isEmpty() || !stack.isStackable()) {
                return;
            }

            ItemTracker.setBaseStack(stack.copy());
        } catch (IndexOutOfBoundsException e) {
        }
    }

    /**
     * Handles use-item events when right-clicking and cancels out when needed.
     */
    @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
    private void preventUseItems(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (!modEnabled() || !(player instanceof LocalPlayer localPlayer) || !localPlayer.gameMode().isSurvival() || !localPlayer.level().isClientSide()) {
            return;
        }

        // Update arrow counter tracker when using a crossbow
        ItemStack stack = localPlayer.getItemInHand(hand);
        if (itemCounter().arrowCounter
                && stack.getItem() instanceof CrossbowItem
                && CrossbowItem.isCharged(stack)
        ) {
            ChargedProjectiles chargedProjectiles = player.getItemInHand(hand).get(DataComponents.CHARGED_PROJECTILES);
            ItemTracker.setShotStack(chargedProjectiles.isEmpty() ? new ItemStack(Items.ARROW) : chargedProjectiles.itemCopies().toList().getFirst());
        }

        // Get equippable component from stack in hand
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null) {
            return;
        }

        // Get equipment slot from stack in hand
        EquipmentSlot equipmentSlot = equippable.slot();

        // Prevent locked slots from equipping
        if (equippable.swappable()
                && !stack.has(DataComponents.CONSUMABLE)
                && player.canUseSlot(equipmentSlot)
                && equippable.canBeEquippedBy(player.typeHolder())
                && LockedSlotEvents.isLockedAndEquipped(player, equipmentSlot)
        ) {
            playButtonInactiveSound();
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }

    /**
     * Prevents dropping locked hotbar slots while in-game.
     */
    @Inject(method = "dropItem", at = @At("HEAD"), cancellable = true)
    private void preventDropFromLockedSlot(LocalPlayer player, boolean all, CallbackInfo ci) {
        if (!modEnabled() || !lockedSlots().lockedSlots || !lockedSlots().preventDropping) {
            return;
        }

        if (isLockedHotbarSlot(true) && !hasAltDown()) {
            playButtonInactiveSound();
            ci.cancel();
        }
    }

    /**
     * Tracks items to display total count near hotbar (when thrown {@code in-game}).
     */
    @Inject(method = "dropItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V"), locals = LocalCapture.CAPTURE_FAILHARD)
    private void onThrowFromInGame(LocalPlayer player, boolean all, CallbackInfo ci, ServerboundPlayerActionPacket.Action action, ItemStack itemStack) {
        if (!modEnabled() || !itemCounter().displayOnThrow || !itemStack.isStackable()) {
            return;
        }

        ItemTracker.setBaseStack(itemStack.copy());
    }

    /**
     * Tracks whether or not the player has interacted with a minecart chest.
     */
    @Inject(method = "interact", at = @At("RETURN"))
    private void woah(Player player, Entity entity, EntityHitResult hitResult, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        ModConstants.INTERACTED_WITH_MINECART_CONTAINER = entity instanceof AbstractMinecartContainer;
    }

    /**
     * Filters a container when shift + left clicking on it, or copper golem filters a chest when holding a copper ingot.
     */
    @Inject(method = "startDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void filterContainer(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        Minecraft minecraft = getMinecraft();
        if (!shouldCancelForContainerFilter(minecraft, pos)) {
            return;
        }
        BlockEntity blockEntity = minecraft.level.getBlockEntity(pos);

        // Never allow breaking while attempting to filter a tracked container
        cir.cancel();
        cir.setReturnValue(false);

        // Avoid retriggering toggle while the mouse is held down.
        if (TRACKED_CONTAINER_COOLDOWN > 0) {
            return;
        }

        // Containers that copper golems don't check are filtered normally instead
        boolean copperFilter = ContainerSyncer.canCopperFilter(minecraft.level, pos)
                && (minecraft.player.getMainHandItem().is(Items.COPPER_INGOT) || minecraft.player.getOffhandItem().is(Items.COPPER_INGOT));
        boolean wasCopperFiltered = ContainerSyncer.isCopperFiltered(minecraft.level, pos);
        boolean tracked = copperFilter
                ? ContainerSyncer.toggleCopperFiltered(minecraft.level, pos)
                : ContainerSyncer.toggleTracked(minecraft.level, pos);
        boolean copperFiltered = tracked ? copperFilter : wasCopperFiltered;
        boolean isEnderChest = blockEntity instanceof EnderChestBlockEntity;
        boolean isShulkerBox = blockEntity instanceof ShulkerBoxBlockEntity;
        Component container = blockEntity instanceof ShulkerBoxBlockEntity ? Component.translatable("qualityofqueso.gui.shulker_box").withStyle(ChatFormatting.LIGHT_PURPLE)
                : blockEntity instanceof BarrelBlockEntity ? Component.translatable("qualityofqueso.gui.barrel").withStyle(ChatFormatting.GOLD)
                : isEnderChest ? Component.translatable("qualityofqueso.gui.ender_chest").withStyle(ChatFormatting.AQUA)
                  : Component.translatable("qualityofqueso.gui.chest").withStyle(ChatFormatting.GOLD);
        Component filteredContainer = copperFiltered
                ? Component.translatable("qualityofqueso.gui.copper_filtered_container").withColor(ModConstants.COPPER_COLOR)
                : Component.translatable("qualityofqueso.gui.filtered_container").withColor(ModConstants.ITEM_COLOR);
        Component filtered = Component.translatable("qualityofqueso.gui.filtered").withColor(ModConstants.ITEM_COLOR);
        String message = tracked ? "qualityofqueso.gui.save_filtered_container" : "qualityofqueso.gui.remove_filtered_container";
        if (isEnderChest) {
            if (tracked) {
                message = "qualityofqueso.gui.save_filtered_ender_chest";
            } else {
                message = "qualityofqueso.gui.remove_filtered_ender_chest";
            }
        } else if (isShulkerBox) {
            if (tracked) {
                message = "qualityofqueso.gui.save_filtered_shulker_box";
            } else {
                message = "qualityofqueso.gui.remove_filtered_shulker_box";
            }
        }
        minecraft.player.sendSystemMessage(Component.translatable(
                message,
                container.copy().withStyle(ChatFormatting.BOLD),
                isEnderChest
                        ? filteredContainer
                        : isShulkerBox
                          ? filtered : pos.getX(),
                pos.getY(),
                pos.getZ(),
                filteredContainer
        ));
        playBundleInsertSound();
        TRACKED_CONTAINER_COOLDOWN = DEFAULT_TRACKED_CONTAINER_COOLDOWN;
    }

    /**
     * Keeps held-click and creative instant-break from destroying filteredMode containers.
     */
    @Inject(method = "continueDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void preventFilterBreakOnContinue(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (!shouldCancelForContainerFilter(getMinecraft(), pos)) {
            return;
        }
        cir.cancel();
        cir.setReturnValue(false);
    }

    /**
     * Final creative break guard in case direct destroy calls bypass start/continue flow.
     */
    @Inject(method = "destroyBlock", at = @At("HEAD"), cancellable = true)
    private void preventFilterBreakOnDestroy(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!shouldCancelForContainerFilter(getMinecraft(), pos)) {
            return;
        }
        cir.cancel();
        cir.setReturnValue(false);
    }

    /**
     * Remembers container use so the next opening container screen can be identified.
     */
    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void rememberContainer(LocalPlayer player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (!modEnabled()) {
            return;
        }

        BlockEntity blockEntity = player.level().getBlockEntity(hitResult.getBlockPos());
        if (isValidBlockEntity(blockEntity)) {
            ContainerSyncer.rememberOpened(player.level(), hitResult.getBlockPos());
        } else {
            ContainerSyncer.clearPendingOpened();
        }
    }

    /**
     * @return if injection point should be canceled out after filtering.
     */
    @Unique
    private static boolean shouldCancelForContainerFilter(Minecraft minecraft, BlockPos pos) {
        if (!modEnabled() || !management().containerFiltering || minecraft.player == null || isCurrentLevelNull()
                || !minecraft.player.isShiftKeyDown() || isHoldingItem(minecraft.player, DataComponents.TOOL)) {
            return false;
        }
        return isValidBlockEntity(minecraft.level.getBlockEntity(pos));
    }
}