package net.dillon.qualityofqueso.event.management;

import com.mojang.blaze3d.platform.InputConstants;
import net.dillon.qualityofqueso.container.ContainerSyncer;
import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.helper.GuiHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.Set;

import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.helper.GuiHelper.blitLockOverlay;
import static net.dillon.qualityofqueso.helper.ManagementHelper.*;
import static net.dillon.qualityofqueso.helper.MethodHelper.kumaMousePressed;
import static net.dillon.qualityofqueso.helper.ModKeyMappingHelper.*;
import static net.dillon.qualityofqueso.keybind.ModKeyMappings.LOCK_SLOT;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.lockedSlots;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.management;

/**
 * Handles locked slot colors, overlays, and functions.
 */
public class LockedSlotEvents extends ManagementEvents {

    public LockedSlotEvents(QuesoScreenHolder screen) {
        super(screen);
    }

    /**
     * @return the set of locked container slots.
     */
    public Set<Integer> getLockedContainerSlots() {
        return lockedSlots().lockedSlots ? ContainerSyncer.getLockedSlots(true) : Collections.emptySet();
    }

    /**
     * @return the set of locked player slots.
     */
    public Set<Integer> getLockedPlayerSlots() {
        return lockedSlots().lockedSlots ? ContainerSyncer.getLockedSlots(false) : Collections.emptySet();
    }

    /**
     * @return if the slot passed in is "locked".
     */
    public boolean isLockedSlot(int slotIndex) {
        boolean containerSlot = isContainerScreen() && slotIndex < getContainerSize();
        if (containerSlot) {
            return getLockedContainerSlots().contains(slotIndex);
        } else {
            int playerSlotId = toPlayerLockSlotId(slotIndex);
            return playerSlotId != -1 && getLockedPlayerSlots().contains(playerSlotId);
        }
    }

    /**
     * Works both in-game and in any screen, unlike {@link #isLockedSlot(int)}.
     *
     * @return if the armor or offhand slot is locked and has an item in it. Empty locked slots can still be equipped to.
     */
    public static boolean isLockedAndEquipped(Player player, EquipmentSlot equipmentSlot) {
        if (!lockedSlots().lockedSlots || player.isSpectator()) {
            return false;
        }

        int playerSlotId = switch (equipmentSlot) {
            case FEET -> 36;
            case LEGS -> 37;
            case CHEST -> 38;
            case HEAD -> 39;
            case OFFHAND -> 40;
            default -> -1;
        };
        return playerSlotId != -1
                && !player.getItemBySlot(equipmentSlot).isEmpty()
                && ContainerSyncer.getLockedSlots(false).contains(playerSlotId);
    }

    /**
     * @return if the user is attempting to drop an entire locked slot stack.
     */
    public boolean droppingEntireLockedSlotStack(SlotWidget hoveredSlotWidget) {
        return hasCtrlDown() && droppingLockedSlotStack(hoveredSlotWidget);
    }

    /**
     * @return if the user is attempting to drop a locked slot stack.
     */
    public boolean droppingLockedSlotStack(SlotWidget hoveredSlotWidget) {
        return hoveredSlotWidget != null && hasDropOnlyOneItemModifierDown() && isLockedSlot(hoveredSlotWidget.slot().index);
    }

    /**
     * @return if a locked slot drop full stack is valid.
     */
    public boolean shouldCancelDrop(SlotWidget hoveredSlotWidget) {
        if (droppingEntireLockedSlotStack(hoveredSlotWidget)
                ? droppingEntireLockedSlotStack(hoveredSlotWidget) && canScrollMoveAndHasScrollModifierDown()
                : canScrollMoveAndHasScrollModifierDown() && !hasDropOnlyOneItemModifierDown()) {
            return !(canScrollMoveAndHasScrollModifierDown() && hasDropOnlyOneItemModifierDown() && hasAltDown());
        }
        return false;
    }

    /**
     * Renders a lock overlay near the cursor.
     */
    public void renderLockOverlayNearCursor(GuiGraphicsExtractor graphics, LockType lockType) {
        blitLockOverlay(graphics, lockType, graphics.mouseX() - 8, graphics.mouseY() + 1);
    }

    /**
     * Renders a slot as locked.
     */
    public void renderLockedSlot(GuiGraphicsExtractor graphics, Slot slot, boolean lockOnly) {
        boolean containerSlot = isContainerScreen() && slot.index < getContainerSize();
        boolean locked;
        if (containerSlot) {
            locked = getLockedContainerSlots().contains(slot.index);
        } else {
            int playerSlotId = toPlayerLockSlotId(slot.index);
            locked = playerSlotId != -1 && getLockedPlayerSlots().contains(playerSlotId);
        }
        if (locked) {
            if (lockOnly) {
                if (slot.hasItem()) {
                    GuiHelper.blitLockOverlay(graphics, slot.x - 3, slot.y + 9);
                }
            } else {
                graphics.fill(slot.x - 1, slot.y - 1, slot.x + 17, slot.y + 17, lockedSlots().lockedSlotColor);
            }
        }
    }

    /**
     * Selects and/or locks slots in a container or player inventory.
     */
    public void selectOrLockSlot(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        SlotWidget hoveredSlotWidget = holder().getHoveredSlotWidget();

        if (hoveredSlotWidget == null) {
            return;
        }

        Slot slot = hoveredSlotWidget.slot();

        boolean notExcluding = hasAltDown() && !hasShiftDown();
        boolean lockingSlot = kumaMousePressed(LOCK_SLOT, event);

        if (isValidScreen() && lockedSlots().lockedSlots && notExcluding && hasLockSlotModifierDown() && lockingSlot) {
            if (holder().getLastLockedSlotIndex() != slot.index) {
                if (holder().getLockDragAction() == 0) {
                    holder().setLockDragAction(isLockedSlot(slot.index) ? -1 : 1);
                }

                boolean shouldLock = holder().getLockDragAction() == 1;
                boolean slotLocked = isLockedSlot(slot.index);
                boolean containerSlot = isContainerScreen() && slot.index < getContainerSize();
                boolean shouldToggle = shouldLock != slotLocked;

                if (shouldToggle) {
                    if (containerSlot) {
                        ContainerSyncer.toggleLockedSlot(true, slot.index);
                    } else {
                        int playerSlotId = toPlayerLockSlotId(slot.index);
                        if (playerSlotId != -1) {
                            ContainerSyncer.toggleLockedSlot(false, playerSlotId);
                        }
                    }
                }

                holder().setLastLockedSlotIndex(slot.index);
            }
        }

        if (!management().dragSorting) {
            return;
        } else if (!lockingSlot) {
            if (notExcluding && !holder().getExcludedAll()) {
                for (Slot s : holder().menu().slots) {
                    holder().excludedSlots().add(s.index);
                }
                holder().setExcludedAll(true);
            } else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
                if (notExcluding) {
                    holder().excludedSlots().add(slot.index);
                } else {
                    holder().excludedSlots().remove(slot.index);
                }
            } else if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                if (notExcluding) {
                    holder().excludedSlots().remove(slot.index);
                } else {
                    holder().excludedSlots().add(slot.index);
                }
            }
        }

        cir.setReturnValue(true);
    }

    /**
     * Maps a screen-specific slot index to a stable player lock-slot id.
     * Hotbar slots map to 0-8, main inventory to 9-35, armor to 36-39 (feet to head), and offhand to 40.
     * These match the slot indices used by the player's {@code Inventory}.
     *
     * @return -1 for non-player slots (crafting/etc).
     */
    private int toPlayerLockSlotId(int slotIndex) {
        if (isInventoryScreen()) {
            if (slotIndex >= 36 && slotIndex < INVENTORY_OFFHAND_SLOT_INDEX) {
                return slotIndex - 36;
            }
            if (slotIndex >= 9 && slotIndex <= 35) {
                return slotIndex;
            }
            if (isArmorSlot(slotIndex)) {
                // Armor is ordered head to feet (5-8) in the menu, but feet to head (36-39) in the inventory
                return 44 - slotIndex;
            }
            if (isOffhandSlot(slotIndex)) {
                return 40;
            }
            return -1;
        }

        int totalSlots = getTotalSlots();
        int hotbarStart = totalSlots - 9;
        int playerMainStart = totalSlots - 36;
        if (slotIndex >= hotbarStart && slotIndex < totalSlots) {
            return slotIndex - hotbarStart;
        }
        if (slotIndex >= playerMainStart && slotIndex < hotbarStart) {
            return 9 + (slotIndex - playerMainStart);
        }
        return -1;
    }
}