package net.dillon.qualityofqueso.event.mouse;

import com.mojang.blaze3d.platform.InputConstants;
import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.event.management.ManagementEvents;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.dillon.qualityofqueso.helper.ManagementHelper.hoveredSlotHasItem;
import static net.dillon.qualityofqueso.helper.ModKeyMappingHelper.hasAttemptedToLockSelectOrDeselect;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.management;

/**
 * Handles mouse dragging events.
 */
public class MouseDraggedEvents extends ManagementEvents {

    public MouseDraggedEvents(QuesoScreenHolder screen) {
        super(screen);
    }

    /**
     * All mouse dragged events.
     */
    public void handle(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        handleSingularMovingAndLockingOrSelectingSlots(event, cir);
    }

    /**
     * Handles drag-sorting, and selecting/locking slots when dragging the mouse.
     */
    private void handleSingularMovingAndLockingOrSelectingSlots(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (isExcludingOrLockingSlots() && hasAttemptedToLockSelectOrDeselect(event)) {
            lockedSlotEvents().selectOrLockSlot(event, cir);
        }

        SlotWidget hoveredSlotWidget = holder().getHoveredSlotWidget();

        if (!hoveredSlotHasItem(hoveredSlotWidget)) {
            return;
        }

        Slot hoveredSlot = hoveredSlotWidget.slot();

        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && !transferEvents().canSingularMove()
                && !isExcludingOrLockingSlots()
                && !lockedSlotEvents().isLockedSlot(hoveredSlot.index)
                && !isExcludedSlot(hoveredSlot.index)
                && (client().isConstantQuickMoving() || (management().dragMoving && event.hasShiftDown()))) {
            sendClickSlotPacket(hoveredSlot.index, ContainerInput.QUICK_MOVE);
        }
    }
}