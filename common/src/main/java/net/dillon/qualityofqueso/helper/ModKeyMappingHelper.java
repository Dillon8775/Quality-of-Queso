package net.dillon.qualityofqueso.helper;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.MouseButtonEvent;

import static net.dillon.dillonlib.client.balm.BalmHelper.*;
import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.keybind.ModKeyMappings.*;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.*;

/**
 * A helper class for Quality of Queso's keybinds.
 */
public class ModKeyMappingHelper {

    /**
     * @return the user's current drop keybinding.
     */
    public static KeyMapping getDropKey() {
        return getMinecraft().options.keyDrop;
    }

    /**
     * @return if the user has the quick drop keys held down.
     * <p>
     * Automatically returns {@code true} if quick drop has no modifiers.
     */
    public static boolean hasAllQuickDropModifiersDown() {
        return kumaAllModifiersDown(QUICK_DROP);
    }

    /**
     * @return if the user has the shift key down, to only drop one of each item via quick dropping.
     */
    public static boolean hasDropOnlyOneItemModifierDown() {
        return hasShiftDown();
    }

    /**
     * @return if the management modifier key is held down.
     */
    public static boolean hasAnyManagementModifierDown() {
        return (management().transferring.enabled() && (kumaAnyModifierDown(MOVE_TO_CONTAINER) || kumaAnyModifierDown(MOVE_TO_INVENTORY)))
                || (sorting().sorting.enabled() && kumaAnyModifierDown(SORT))
                || (management().quickDrop.enabled() && hasAllQuickDropModifiersDown())
                || (management().swapping.enabled() && kumaAnyModifierDown(SWAP_ITEMS));
    }

    /**
     * @return if the user has the {@code scroll move modifier} key down.
     */
    public static boolean canScrollMoveAndHasScrollModifierDown() {
        return management().scrollMoving && hasCtrlDown();
    }

    /**
     * @return if the user has attempted to lock, unlock, select or deselect a slot.
     */
    public static boolean hasAttemptedToLockSelectOrDeselect(MouseButtonEvent event) {
        return event.button() == InputConstants.MOUSE_BUTTON_LEFT || event.button() == InputConstants.MOUSE_BUTTON_RIGHT
                || (lockedSlots().lockedSlots && kumaMousePressed(LOCK_SLOT, event));
    }

    /**
     * @return if the lock/unlock slot modifier key is down.
     * <p>
     * Automatically returns {@code true} if the lock slot key has {@code no modifiers}.
     */
    public static boolean hasLockSlotModifierDown() {
        return lockedSlots().lockedSlots && kumaAnyModifierDown(LOCK_SLOT);
    }

    /**
     * @return if the user has the keybind to {@code select} slots down, via drag sorting.
     */
    public static boolean hasSelectSlotsModifierDown() {
        return hasAltDown();
    }

    /**
     * @return if the user has the keybind to {@code exclude slots} down, via drag sorting.
     */
    public static boolean hasExcludeSlotsModifierDown() {
        return hasAltDown() && hasShiftDown();
    }
}