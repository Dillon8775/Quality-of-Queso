package net.dillon.qualityofqueso.container;

import net.dillon.qualityofqueso.hud.counter.ItemTracker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static net.dillon.dillonlib.task.ClientTasks.getLocalPlayer;
import static net.dillon.dillonlib.task.ClientTasks.getMinecraft;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.*;

/**
 * Leaves exactly one item behind for every stack taken out of a copper golem filtered container, so that copper golems still know what belongs in it.
 * <p>Everything here is client-side, and only uses regular slot clicks. Manually picking up a stack is never restricted.</p>
 */
public class CopperFilter {
    private static final int OUTSIDE_SLOT = -999;

    /**
     * @return if the slot belongs to an opened copper golem filtered container.
     */
    public static boolean isProtectedSlot(Slot slot) {
        LocalPlayer player = getLocalPlayer();
        return slot != null
                && player != null
                && modEnabled()
                && ContainerSyncer.isCopperFilteringActive()
                && slot.container != player.getInventory();
    }

    /**
     * @return the amount of items that management features can take out of a slot.
     */
    public static int getMovableCount(Slot slot) {
        int count = slot.getItem().getCount();
        return isProtectedSlot(slot) ? Math.max(0, count - 1) : count;
    }

    /**
     * Replaces any click that would remove an entire stack from a copper golem filtered container.
     *
     * @return {@code true} if the original click should not be performed.
     */
    public static boolean handleClick(int containerId, int slotIndex, int buttonNum, ContainerInput containerInput) {
        LocalPlayer player = getLocalPlayer();
        if (player == null || containerInput == ContainerInput.PICKUP || !ContainerSyncer.isCopperFilteringActive()) {
            return false;
        }

        AbstractContainerMenu menu = player.containerMenu;
        if (menu.containerId != containerId) {
            return false;
        }

        // Double-clicking collects from every slot at once, and cannot leave one behind
        if (containerInput == ContainerInput.PICKUP_ALL) {
            return wouldCollectFromProtectedSlot(menu);
        }

        if (slotIndex < 0 || slotIndex >= menu.slots.size()) {
            return false;
        }

        Slot slot = menu.getSlot(slotIndex);
        if (!isProtectedSlot(slot) || !slot.hasItem()) {
            return false;
        }

        if (containerInput == ContainerInput.QUICK_MOVE) {
            moveAllButOne(menu, slot, getQuickMoveTargets(menu, player));
            return true;
        }

        if (containerInput == ContainerInput.THROW) {
            // Dropping a single item is fine, as long as it's not the last one
            if (buttonNum == 0 && getMovableCount(slot) > 0) {
                return false;
            }
            dropAllButOne(menu, slot);
            return true;
        }

        if (containerInput == ContainerInput.SWAP) {
            // Swapping with an occupied slot would replace the entire stack
            if (player.getInventory().getItem(buttonNum).isEmpty()) {
                moveAllButOne(menu, slot, getHotbarTarget(menu, player, buttonNum));
            }
            return true;
        }

        return false;
    }

    /**
     * Moves everything except one item from the source slot into the target slots, filling existing stacks first.
     *
     * @return {@code true} if at least one item was moved.
     */
    public static boolean moveAllButOne(AbstractContainerMenu menu, Slot source, List<Slot> targets) {
        if (getMovableCount(source) <= 0) {
            return false;
        }

        ItemStack stack = source.getItem().copy();

        // Temporarily place the cursor stack into an empty slot
        Slot parkedSlot = null;
        ItemStack carried = menu.getCarried();
        if (!carried.isEmpty()) {
            for (Slot slot : menu.slots) {
                if (!slot.hasItem() && slot.mayPlace(carried)) {
                    parkedSlot = slot;
                    break;
                }
            }
            if (parkedSlot == null) {
                return false;
            }
        }

        List<Slot> orderedTargets = new ArrayList<>();
        List<Slot> emptyTargets = new ArrayList<>();
        for (Slot target : targets) {
            if (target == parkedSlot || !target.mayPlace(stack)) {
                continue;
            }
            if (!target.hasItem()) {
                emptyTargets.add(target);
            } else if (ItemStack.isSameItemSameComponents(target.getItem(), stack)
                    && target.getItem().getCount() < target.getMaxStackSize(stack)) {
                orderedTargets.add(target);
            }
        }
        orderedTargets.addAll(emptyTargets);

        if (orderedTargets.isEmpty()) {
            return false;
        }

        if (parkedSlot != null) {
            click(menu, parkedSlot.index, 0);
        }

        pickUpAllButOne(menu, source);
        for (Slot target : orderedTargets) {
            if (menu.getCarried().isEmpty()) {
                break;
            }
            click(menu, target.index, 0);
        }

        // Return whatever didn't fit
        if (!menu.getCarried().isEmpty()) {
            click(menu, source.index, 0);
        }

        if (parkedSlot != null) {
            click(menu, parkedSlot.index, 0);
        }

        return source.getItem().getCount() < stack.getCount();
    }

    /**
     * Drops everything except one item from the source slot.
     */
    private static void dropAllButOne(AbstractContainerMenu menu, Slot source) {
        // Just like vanilla, nothing can be thrown while the cursor is holding something
        if (getMovableCount(source) <= 0 || !menu.getCarried().isEmpty()) {
            return;
        }

        if (itemCounter().displayOnThrow) {
            ItemTracker.setBaseStack(source.getItem().copy());
        }

        pickUpAllButOne(menu, source);
        click(menu, OUTSIDE_SLOT, 0);
    }

    /**
     * Picks up the entire stack, then places one item back.
     */
    private static void pickUpAllButOne(AbstractContainerMenu menu, Slot source) {
        click(menu, source.index, 0);
        click(menu, source.index, 1);
    }

    /**
     * @return if collecting items matching the cursor stack would take from a protected slot.
     */
    private static boolean wouldCollectFromProtectedSlot(AbstractContainerMenu menu) {
        ItemStack carried = menu.getCarried();
        return !carried.isEmpty() && menu.slots.stream().anyMatch(slot ->
                slot.hasItem()
                        && isProtectedSlot(slot)
                        && ItemStack.isSameItemSameComponents(slot.getItem(), carried)
        );
    }

    /**
     * @return the player slots to quick move into, in the same order as regular quick moving.
     */
    private static List<Slot> getQuickMoveTargets(AbstractContainerMenu menu, LocalPlayer player) {
        boolean includeHotbar = mutable().isIncludingHotbar;
        List<Slot> targets = new ArrayList<>();

        for (Slot slot : menu.slots) {
            if (slot.container == player.getInventory()
                    && (includeHotbar || !Inventory.isHotbarSlot(slot.getContainerSlot()))) {
                targets.add(slot);
            }
        }

        // Perpendicular quick moving is always used when the hotbar is excluded
        if (includeHotbar && !misc().perpendicularQuickMoving) {
            Collections.reverse(targets);
        }

        return targets;
    }

    /**
     * @return the hotbar slot for a swap key, or nothing if the menu doesn't contain it (ex. the offhand).
     */
    private static List<Slot> getHotbarTarget(AbstractContainerMenu menu, LocalPlayer player, int inventorySlot) {
        return menu.slots.stream()
                .filter(slot -> slot.container == player.getInventory() && slot.getContainerSlot() == inventorySlot)
                .toList();
    }

    /**
     * Performs a regular left or right click on a slot.
     */
    private static void click(AbstractContainerMenu menu, int slotIndex, int buttonNum) {
        getMinecraft().gameMode.handleContainerInput(menu.containerId, slotIndex, buttonNum, ContainerInput.PICKUP, getLocalPlayer());
    }
}
