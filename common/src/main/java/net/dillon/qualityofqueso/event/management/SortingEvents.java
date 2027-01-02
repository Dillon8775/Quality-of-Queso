package net.dillon.qualityofqueso.event.management;

import net.dillon.qualityofqueso.container.ContainerSyncer;
import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.option.custom.management.core.sorting.CurrentSortingMode;
import net.dillon.qualityofqueso.util.data.DeathLayoutHistory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.*;

import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.helper.ManagementHelper.isInventoryScreen;
import static net.dillon.qualityofqueso.helper.SoundHelper.playBundleInsertSound;
import static net.dillon.qualityofqueso.helper.SoundHelper.playButtonInactiveSound;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.*;

/**
 * Handles sorting features.
 */
public class SortingEvents extends ManagementEvents {

    public SortingEvents(QuesoScreenHolder screen) {
        super(screen);
    }

    /**
     * @return if a container can be sorted.
     */
    public boolean canSort() {
        if (!isInventoryScreen() && ContainerSyncer.isActiveContainerLocked()) {
            return false;
        }

        return shouldSortButtonBeActive();
    }

    /**
     * @return if the sort button should be enabled.
     */
    public boolean shouldSortButtonBeActive() {
        boolean inventory = isInventoryScreen();
        int sortStart = inventory ? 9 : 0;
        int sortEnd = inventory
                ? (mutable().isIncludingHotbar ? 45 : 36)
                : getSortableContainerSize();

        boolean hasSortableItem = false;
        for (int i = sortStart; i < sortEnd; i++) {
            Slot slot = holder().menu().getSlot(i);
            if (slot.hasItem()
                    && !isExcludedSlot(slot.index)
                    && !lockedSlotEvents().isLockedSlot(slot.index)) {
                hasSortableItem = true;
                break;
            }
        }

        return hasSortableItem
                && holder().searchFields().searchText().isEmpty()
                && getCursorStack().isEmpty();
    }

    /**
     * Attempts to sort items.
     */
    public void trySort() {
        if (canSort()) {
            sortItems();
            playBundleInsertSound();
        } else {
            playButtonInactiveSound();
        }
    }

    /**
     * @return lookup index for item order in the creative mode search tab.
     */
    private Map<Item, Integer> getCreativeSearchTabOrder() {
        Map<Item, Integer> order = new HashMap<>();
        int index = 0;

        // Mirror CreativeModeInventoryScreen initialization so search-tab order
        // exists even if creative inventory was never opened in this session.
        Minecraft minecraft = getMinecraft();
        ClientPacketListener connection = minecraft.getConnection();
        if (connection != null) {
            var lookupProvider = minecraft.level != null ? minecraft.level.registryAccess() : connection.registryAccess();
            boolean hasOpPerms = minecraft.player != null && minecraft.player.canUseGameMasterBlocks();

            if (CreativeModeTabs.tryRebuildTabContents(connection.enabledFeatures(), hasOpPerms, lookupProvider)) {
                List<ItemStack> searchItems = List.copyOf(CreativeModeTabs.searchTab().getDisplayItems());
                connection.searchTrees().updateCreativeTooltips(lookupProvider, searchItems);
                connection.searchTrees().updateCreativeTags(searchItems);
            }
        }

        for (ItemStack stack : CreativeModeTabs.searchTab().getDisplayItems()) {
            if (stack.isEmpty()) {
                continue;
            }

            // Keep the first appearance so duplicates from variants do not reorder the base item.
            if (order.putIfAbsent(stack.getItem(), index) == null) {
                index++;
            }
        }

        return order;
    }

    /**
     * Sorts all items in a container.
     */
    public void sortItems() {
        if (getLocalPlayer() == null || getMinecraft().getConnection() == null) {
            return;
        }
        if (!(getScreen() instanceof AbstractContainerScreen<?> || getScreen() instanceof InventoryScreen)) {
            return;
        }

        boolean inventoryScreen = isInventoryScreen();
        List<Integer> sortableSlots = new ArrayList<>();

        if (inventoryScreen) {
            Set<Integer> lockedPlayerSlots = lockedSlotEvents().getLockedPlayerSlots();
            int end = mutable().isIncludingHotbar ? 45 : 36;
            for (int slotIndex = 9; slotIndex < end; slotIndex++) {
                int playerSlotId = slotIndex >= 36 ? slotIndex - 36 : slotIndex;
                if (!lockedPlayerSlots.contains(playerSlotId) && !(isExcludedSlot(slotIndex) && holder().menu().getSlot(slotIndex).hasItem())) {
                    sortableSlots.add(slotIndex);
                }
            }
        } else {
            int containerSize = getSortableContainerSize();
            if (containerSize <= 0) {
                return;
            }

            Set<Integer> lockedContainerSlots = lockedSlotEvents().getLockedContainerSlots();
            for (int i = 0; i < containerSize; i++) {
                if (!lockedContainerSlots.contains(i) && !(isExcludedSlot(i) && holder().menu().getSlot(i).hasItem())) {
                    sortableSlots.add(i);
                }
            }
        }

        if (sortableSlots.isEmpty()) {
            return;
        }

        // Merge all stacks. Keep sweeping until a full pass makes no changes.
        boolean mergedAnyInPass;
        do {
            mergedAnyInPass = false;
            for (int sourcePos = 0; sourcePos < sortableSlots.size(); sourcePos++) {
                int i = sortableSlots.get(sourcePos);
                Slot source = holder().menu().slots.get(i);
                if (!source.hasItem()) {
                    continue;
                }

                ItemStack sourceStack = source.getItem();

                // Already full, skip
                int sourceMax = Math.min(sourceStack.getMaxStackSize(), source.getMaxStackSize(sourceStack));
                if (sourceStack.getCount() >= sourceMax) {
                    continue;
                }

                for (int targetPos = sourcePos + 1; targetPos < sortableSlots.size(); targetPos++) {
                    int j = sortableSlots.get(targetPos);
                    Slot target = holder().menu().slots.get(j);
                    if (!target.hasItem()) {
                        continue;
                    }

                    ItemStack targetStack = target.getItem();

                    if (!canCombine(sourceStack, targetStack)) {
                        continue;
                    }

                    int sourceBefore = source.getItem().getCount();
                    int targetBefore = target.getItem().getCount();

                    // Pick up target
                    clickSlot(j);
                    // Click source to merge
                    clickSlot(i);

                    // If cursor still has items, put them back
                    if (!getLocalPlayer().containerMenu.getCarried().isEmpty()) {
                        clickSlot(j);
                    }

                    if (source.getItem().getCount() != sourceBefore || target.getItem().getCount() != targetBefore) {
                        mergedAnyInPass = true;
                    }

                    // Stop if source is now full
                    ItemStack sourceAfter = source.getItem();
                    int sourceAfterMax = Math.min(sourceAfter.getMaxStackSize(), source.getMaxStackSize(sourceAfter));
                    if (sourceAfter.getCount() >= sourceAfterMax) {
                        break;
                    }
                }
            }
        } while (mergedAnyInPass);

        // Build list from LIVE slots AFTER merge
        List<ItemStack> stacks = new ArrayList<>();
        for (int slotIndex : sortableSlots) {
            ItemStack stack = holder().menu().slots.get(slotIndex).getItem();
            if (!stack.isEmpty()) {
                stacks.add(stack.copy());
            }
        }
        stacks = normalizeStacks(stacks);

        // Unified alphabetical sort (no stackability logic)
        Map<ItemStack, String> tagCache = new HashMap<>();

        for (ItemStack stack : stacks) {
            String tagKey = "";

            if (sorting().currentSortingMode.tag()) {
                tagKey = stack.tags()
                        .map(tag -> {
                            String location = tag.location().toString();
                            return !isFabricTag(location) ? location : "";
                        })
                        .sorted()
                        .findFirst()
                        .orElse("");
            }

            tagCache.put(stack, tagKey);
        }

        boolean countSort = sorting().currentSortingMode.count();
        boolean creativeTabSort = sorting().currentSortingMode == CurrentSortingMode.CREATIVE_MENU;
        Map<Item, Integer> creativeOrder = creativeTabSort ? getCreativeSearchTabOrder() : Collections.emptyMap();
        Comparator<ItemStack> alphaComparator = Comparator.comparing((ItemStack stack) -> tagCache.get(stack).isEmpty())
                .thenComparing(tagCache::get)
                .thenComparing(stack ->
                        stack.getCustomName() != null
                                ? stack.getCustomName().getString()
                                : stack.getItemName().getString()
                )
                .thenComparing(Comparator.comparingInt(ItemStack::getCount).reversed());

        if (creativeTabSort) {
            stacks.sort(Comparator
                    .comparingInt((ItemStack stack) -> creativeOrder.getOrDefault(stack.getItem(), Integer.MAX_VALUE))
                    .thenComparing(alphaComparator));
        } else if (countSort) {
            Comparator<ItemStack> comp = sorting().currentSortingMode == CurrentSortingMode.COUNT_DESCENDING
                    ? Comparator.comparingInt(ItemStack::getCount).reversed()
                    : Comparator.comparingInt(ItemStack::getCount);
            stacks.sort(comp.thenComparing(alphaComparator));
        } else {
            stacks.sort(alphaComparator);
        }

        // Pad with empties
        while (stacks.size() < sortableSlots.size()) {
            stacks.add(ItemStack.EMPTY);
        }

        // Perform swap-based sorting
        // Keep count as part of identity so full stacks are placed before partial stacks.
        boolean strictCountMatch = true;
        for (int targetPos = 0; targetPos < sortableSlots.size(); targetPos++) {
            int target = sortableSlots.get(targetPos);
            ItemStack desired = stacks.get(targetPos);
            ItemStack actual = holder().menu().slots.get(target).getItem();

            if (areEquivalentSortStacks(actual, desired, strictCountMatch)) {
                continue;
            }

            int source = findMatchingSlot(desired, sortableSlots, targetPos, strictCountMatch);
            if (source == -1) {
                continue;
            }

            transferEvents().swapSlots(source, target, sortableSlots);
            clearCarriedStack(sortableSlots);
        }

        clearCarriedStack(sortableSlots);
    }

    /**
     * @return the container slot count that should be sortable on the current screen.
     * Falls back for modded container screens that do not expose a direct container instance.
     */
    private int getSortableContainerSize() {
        int directSize = getContainerSize();
        if (directSize > 0) {
            return directSize;
        }

        int totalSlots = getTotalSlots();
        if (totalSlots <= 0) {
            return 0;
        }

        // Prefer locating where the player's inventory section actually begins.
        // This avoids assuming a fixed 36-slot tail on modded menus that expose extra player slots.
        if (getLocalPlayer() != null) {
            AbstractContainerMenu menu = holder().menu();
            Inventory playerInventory = getLocalPlayer().getInventory();
            for (int i = 0; i < totalSlots; i++) {
                if (menu.getSlot(i).container == playerInventory) {
                    return i;
                }
            }
        }

        // Fallback for menus that still follow vanilla-style trailing player inventory layout.
        if (totalSlots > 36) {
            return totalSlots - 36;
        }

        return totalSlots;
    }

    /**
     * Fully merges identical stacks by item+components in-memory, then expands
     * them into max-sized stacks so sorting is deterministic.
     */
    private List<ItemStack> normalizeStacks(List<ItemStack> input) {
        class StackGroup {
            final ItemStack sample;
            int total;

            StackGroup(ItemStack sample, int total) {
                this.sample = sample;
                this.total = total;
            }
        }

        List<StackGroup> groups = new ArrayList<>();
        for (ItemStack stack : input) {
            if (stack.isEmpty()) {
                continue;
            }

            StackGroup found = null;
            for (StackGroup group : groups) {
                if (ItemStack.isSameItemSameComponents(group.sample, stack)) {
                    found = group;
                    break;
                }
            }

            if (found == null) {
                groups.add(new StackGroup(stack.copy(), stack.getCount()));
            } else {
                found.total += stack.getCount();
            }
        }

        List<ItemStack> normalized = new ArrayList<>();
        for (StackGroup group : groups) {
            int max = Math.max(1, group.sample.getMaxStackSize());
            int remaining = group.total;

            while (remaining > 0) {
                int take = Math.min(max, remaining);
                normalized.add(group.sample.copyWithCount(take));
                remaining -= take;
            }
        }

        return normalized;
    }

    /**
     * Tries to never leave a stack on the cursor during/after sort.
     */
    private void clearCarriedStack(List<Integer> allowedSlots) {
        AbstractContainerMenu menu = holder().menu();
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty()) {
            return;
        }

        // Prefer merging into matching stacks first.
        for (int i : allowedSlots) {
            ItemStack slotStack = menu.slots.get(i).getItem();
            if (!canCombine(carried, slotStack)) {
                continue;
            }

            int max = Math.min(slotStack.getMaxStackSize(), menu.slots.get(i).getMaxStackSize(slotStack));
            if (slotStack.getCount() >= max) {
                continue;
            }

            clickSlot(i);
            if (menu.getCarried().isEmpty()) {
                return;
            }
            carried = menu.getCarried();
        }

        // Fallback: place in any empty slot.
        for (int i : allowedSlots) {
            if (!menu.slots.get(i).hasItem()) {
                clickSlot(i);
                if (menu.getCarried().isEmpty()) {
                    return;
                }
            }
        }
    }

    /**
     * Restores the inventory to the layout of the death that best fits the player's current items.
     */
    public void restoreLastKnownInventoryArrangement() {
        LocalPlayer player = getLocalPlayer();

        if (player == null || !isInventoryScreen()) {
            return;
        }

        // Maps actual player inventory indices to current menu slots
        Map<Integer, Slot> inventorySlots = new HashMap<>();
        for (Slot slot : holder().menu().slots) {
            if (slot.container == player.getInventory()) {
                inventorySlots.put(slot.getContainerSlot(), slot);
            }
        }

        clearCarriedStack(
                inventorySlots.values().stream()
                        .filter(slot -> slot.getContainerSlot() < Inventory.INVENTORY_SIZE)
                        .map(slot -> slot.index)
                        .sorted()
                        .toList()
        );

        DeathLayoutHistory.Match match = display().restoreInventoryArrangement.findLayout(player);
        if (match == null) {
            return;
        }

        int[] sources = match.result().sources().clone();
        for (int i = 0; i < sources.length; i++) {
            int source = sources[i];
            int target = match.targets().get(i);

            if (source == -1 || source == target) {
                continue;
            }

            ItemStack expected = inventorySlots.get(source).getItem().copy();
            int displacedTo = moveToInventorySlot(player, inventorySlots, source, target);
            if (displacedTo == -1) {
                continue;
            }

            // The click was rejected, so the remaining sources can't be trusted anymore
            if (!ItemStack.matches(expected, inventorySlots.get(target).getItem())) {
                return;
            }

            // The stack that was in the way may still be needed for another slot
            for (int j = i + 1; j < sources.length; j++) {
                if (sources[j] == target) {
                    sources[j] = displacedTo;
                }
            }
        }

        DeathLayoutHistory.markRecoveredAsRestored(player);
        playBundleInsertSound();
    }

    /**
     * Moves a stack to another player inventory slot, and moves the stack that was there out of the way.
     *
     * @return the slot that the stack in the way was moved to, or {@code -1} if nothing could be moved.
     */
    private int moveToInventorySlot(LocalPlayer player, Map<Integer, Slot> inventorySlots, int source, int target) {
        Slot sourceSlot = inventorySlots.get(source);
        Slot targetSlot = inventorySlots.get(target);
        ItemStack displaced = targetSlot.getItem();

        // For example, armor with curse of binding can't be taken off
        if (!sourceSlot.mayPickup(player)
                || !fits(targetSlot, sourceSlot.getItem())
                || !displaced.isEmpty() && !targetSlot.mayPickup(player)) {
            return -1;
        }

        if (displaced.isEmpty() || fits(sourceSlot, displaced)) {
            swapInventorySlots(player, inventorySlots, source, target);
            return source;
        }

        // The source is an armor slot which can't hold the stack in the way, so move that to an empty slot instead
        for (int empty = 0; empty < Inventory.INVENTORY_SIZE; empty++) {
            if (!inventorySlots.get(empty).hasItem()) {
                swapInventorySlots(player, inventorySlots, target, empty);
                swapInventorySlots(player, inventorySlots, source, target);
                return empty;
            }
        }

        return -1;
    }

    /**
     * @return if the whole stack can be placed in the slot.
     */
    private boolean fits(Slot slot, ItemStack stack) {
        return slot.mayPlace(stack) && stack.getCount() <= slot.getMaxStackSize(stack);
    }

    /**
     * Swaps two player inventory slots using hotbar swaps. Unlike picking up stacks, this never merges stacks or puts items into bundles.
     */
    private void swapInventorySlots(LocalPlayer player, Map<Integer, Slot> inventorySlots, int a, int b) {
        if (Inventory.isHotbarSlot(a)) {
            clickHotbarSwap(player, inventorySlots.get(b), a);
            return;
        }

        if (Inventory.isHotbarSlot(b)) {
            clickHotbarSwap(player, inventorySlots.get(a), b);
            return;
        }

        // Neither is in the hotbar, so go through a hotbar slot, which ends up with its own stack again.
        // That stack is temporarily placed in the first slot, so the first slot can't be an armor slot.
        boolean isArmorSlot = a >= Inventory.INVENTORY_SIZE && a != Inventory.SLOT_OFFHAND;
        Slot first = inventorySlots.get(isArmorSlot ? b : a);
        Slot second = inventorySlots.get(isArmorSlot ? a : b);

        clickHotbarSwap(player, first, 0);
        clickHotbarSwap(player, second, 0);
        clickHotbarSwap(player, first, 0);
    }

    /**
     * Swaps a slot with a hotbar slot, like pressing a number key.
     */
    private void clickHotbarSwap(LocalPlayer player, Slot slot, int hotbarSlot) {
        getMinecraft().gameMode.handleContainerInput(holder().menu().containerId, slot.index, hotbarSlot, ContainerInput.SWAP, player);
    }

    /**
     * Finds a slot matching the target merging slot.
     *
     * @return the slot index.
     */
    private int findMatchingSlot(ItemStack target, List<Integer> sortableSlots, int startPos, boolean strictCountMatch) {
        if (target.isEmpty()) {
            return -1;
        }

        for (int i = startPos + 1; i < sortableSlots.size(); i++) {
            int slotIndex = sortableSlots.get(i);
            ItemStack stack = holder().menu().slots.get(slotIndex).getItem();
            if (areEquivalentSortStacks(stack, target, strictCountMatch)) {
                return slotIndex;
            }
        }
        return -1;
    }

    /**
     * @return if stacks match, and handles bundling.
     */
    private boolean areEquivalentSortStacks(ItemStack a, ItemStack b, boolean strictCountMatch) {
        if (a.isEmpty() || b.isEmpty()) {
            return a.isEmpty() && b.isEmpty();
        }
        boolean sameItem = isBundle(a) || isBundle(b)
                ? ItemStack.isSameItemSameComponents(a, b)
                : ItemStack.isSameItem(a, b);
        return sameItem && (!strictCountMatch || a.getCount() == b.getCount());
    }
}
