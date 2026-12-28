package net.dillon.qualityofqueso.event.management;

import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.sound.BundleInsertFailSoundEvents;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import static net.dillon.dillonlib.task.ClientTasks.getLocalPlayer;
import static net.dillon.qualityofqueso.helper.ManagementHelper.*;
import static net.dillon.qualityofqueso.helper.ModKeyMappingHelper.hasSelectSlotsModifierDown;
import static net.dillon.qualityofqueso.helper.SoundHelper.playButtonInactiveSound;
import static net.dillon.qualityofqueso.helper.SoundHelper.playQuickEquipSound;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

/**
 * Handles quick equip feature and methods.
 */
public class QuickEquipEvents extends ManagementEvents {

    public QuickEquipEvents(QuesoScreenHolder screen) {
        super(screen);
    }

    /**
     * @return {@code true} if the hovered item is a {@code quickly equippable item.}
     */
    public boolean isQuicklyEquippable(ItemStack stack) {
        return isEquippable(stack) || isNotEquippable(stack);
    }

    /**
     * @return if {@code stack} is equippable.
     */
    public boolean isEquippable(ItemStack stack) {
        return stack.has(DataComponents.EQUIPPABLE);
    }

    /**
     * @return if {@code stack} is not equippable, but preferred in the offhand.
     */
    public boolean isNotEquippable(ItemStack stack) {
        return stack.has(DataComponents.DEATH_PROTECTION) || stack.has(DataComponents.MAP_DECORATIONS);
    }

    /**
     * Finds the equippable slot for a {@code player.}
     */
    private int findEquipmentSlotForPlayer(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> 5;
            case CHEST -> 6;
            case LEGS -> 7;
            case FEET -> 8;
            case OFFHAND -> 45;
            default -> -1;
        };
    }

    /**
     * Finds the equippable slot for a {@code mountable entity.}
     */
    private int findEquipmentSlotForMountable(EquipmentSlot slot) {
        return switch (slot) {
            case SADDLE -> 0;
            case BODY -> 1;
            default -> -1;
        };
    }

    /**
     * @return if the equipment slot is a mountable equipment slot.
     */
    private boolean isMountableSlot(EquipmentSlot slot) {
        return slot == EquipmentSlot.BODY || slot == EquipmentSlot.SADDLE;
    }

    /**
     * @return the slot index of the item to equip.
     */
    private int findSlotToEquip(AbstractContainerMenu menu, EquipmentSlot slot) {
        return isMountingMenu(menu) ? findEquipmentSlotForMountable(slot) : findEquipmentSlotForPlayer(slot);
    }

    /**
     * @return the equipment slot that {@code stack} would be quickly equipped to.
     */
    private EquipmentSlot getTargetEquipmentSlot(ItemStack stack) {
        return isNotEquippable(stack) ? EquipmentSlot.OFFHAND : stack.get(DataComponents.EQUIPPABLE).slot();
    }

    /**
     * @return if quick equipping {@code stack} would swap out an item in a locked armor or offhand slot.
     */
    public boolean wouldSwapLockedSlot(ItemStack stack) {
        // Armor and offhand slots can only be locked from the inventory screen
        if (!isInventoryScreen() || !isQuicklyEquippable(stack)) {
            return false;
        }

        int targetSlot = findEquipmentSlotForPlayer(getTargetEquipmentSlot(stack));
        return targetSlot != -1
                && holder().menu().getSlot(targetSlot).hasItem()
                && lockedSlotEvents().isLockedSlot(targetSlot);
    }

    /**
     * Quickly equips the hovered item, based on the current menu.
     */
    public void quickEquipItem() {
        AbstractContainerMenu menu = holder().menu();
        if (!client().management().quickEquip || !getCursorStack().isEmpty() || holder().getHoveredSlotWidget() == null || !isValidMenuForQuickEquipping(menu) || (client().management().dragSorting && hasSelectSlotsModifierDown())) {
            return;
        }

        // Get the screens hovered slot
        SlotWidget hoveredSlotWidget = holder().getHoveredSlotWidget();

        if (hoveredSlotWidget == null) {
            return;
        }

        Slot hoveredSlot = hoveredSlotWidget.slot();
        ItemStack stack = hoveredSlot.getItem();

        if (isOffhandSlot(hoveredSlot.index) && !isEquippable(stack)) {
            return;
        }

        // Never swap out items in locked armor or offhand slots
        if (wouldSwapLockedSlot(stack)) {
            playButtonInactiveSound(BundleInsertFailSoundEvents.SWAP_REJECTED);
            return;
        }

        // Check if item isn't equippable
        boolean notEquippable = isNotEquippable(stack);

        // Get the target equipment slot for the hovered item
        EquipmentSlot targetEquipmentSlot = getTargetEquipmentSlot(stack);

        // Get the player's currently equipped stack, based on hovered item
        ItemStack equippedStack = getLocalPlayer().getItemBySlot(targetEquipmentSlot);

        if (equippedStack.isEmpty() && !notEquippable && !isMountableSlot(targetEquipmentSlot) && !isMountingMenu(menu)) {
            // Default to quick move if slot is empty, only do this if valid equipment slot for player (excluding body and saddle), and excluding death protection items
            sendClickSlotPacket(hoveredSlot.index, ContainerInput.QUICK_MOVE);
        } else {
            // Get target equipment slot for either player or mountable
            int targetSlot = findSlotToEquip(menu, targetEquipmentSlot);
            // Ensure we only quick equip if the slot is valid, and the hovered slot is not an equipment slot
            if (targetSlot != -1 && targetSlot != hoveredSlot.index) {
                sendSwapSlotPacket(hoveredSlot.index, targetSlot);
            }
        }

        // Play sound if not equippable
        if (notEquippable) {
            playQuickEquipSound();
        }
    }
}