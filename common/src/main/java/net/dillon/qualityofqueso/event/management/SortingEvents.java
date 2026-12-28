package net.dillon.qualityofqueso.event.management;

import net.dillon.qualityofqueso.container.ContainerSyncer;
import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.option.custom.management.core.sorting.CurrentSortingMode;
import net.dillon.qualityofqueso.sound.BundleInsertFailSoundEvents;
import net.dillon.qualityofqueso.sound.BundleInsertSoundEvents;
import net.dillon.qualityofqueso.util.data.CachedInventorySlot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.*;

import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.helper.ManagementHelper.isInventoryScreen;
import static net.dillon.qualityofqueso.helper.SoundHelper.playBundleInsertSound;
import static net.dillon.qualityofqueso.helper.SoundHelper.playButtonInactiveSound;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.containerData;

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
                ? (client().management().isIncludingHotbar ? 45 : 36)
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
            playBundleInsertSound(BundleInsertSoundEvents.ITEMS_SORTED);
        } else {
            playButtonInactiveSound(BundleInsertFailSoundEvents.SORT_REJECTED);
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
            int end = client().management().isIncludingHotbar ? 45 : 36;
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

            if (client().sorting().currentSortingMode.tag()) {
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

        boolean countSort = client().sorting().currentSortingMode.count();
        boolean creativeTabSort = client().sorting().currentSortingMode == CurrentSortingMode.CREATIVE_MENU;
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
            Comparator<ItemStack> comp = client().sorting().currentSortingMode == CurrentSortingMode.COUNT_DESCENDING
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
     * Restores the inventory to its previously cached layout.
     */
    public void restoreLastKnownInventoryArrangement() {
        LocalPlayer player = getLocalPlayer();

        if (player == null || !isInventoryScreen() || containerData().cachedInventoryBeforeLastDeath.isEmpty()) {
            return;
        }

        AbstractContainerMenu menu = holder().menu();
        Inventory inventory = player.getInventory();

        // Maps actual player inventory indices to current menu slot indices
        Map<Integer, Integer> inventoryToMenu = new HashMap<>();
        List<Integer> availableSlots = new ArrayList<>();

        for (Slot slot : menu.slots) {
            if (slot.container != inventory) {
                continue;
            }

            inventoryToMenu.put(slot.getContainerSlot(), slot.index);
            availableSlots.add(slot.index);
        }

        for (CachedInventorySlot cached : containerData().cachedInventoryBeforeLastDeath) {
            // Cached slot is an inventory index, not a menu index
            Integer target = inventoryToMenu.get(cached.slot());

            if (target == null || !availableSlots.contains(target)) {
                continue;
            }

            // Check whether the desired stack is already in the correct slot
            if (cached.matches(player, menu.getSlot(target).getItem())) {
                availableSlots.remove(target);
                continue;
            }

            int source = -1;

            // Find the exact serialized stack elsewhere in the inventory
            for (int slotIndex : availableSlots) {
                if (slotIndex == target) {
                    continue;
                }

                if (cached.matches(player, menu.getSlot(slotIndex).getItem())) {
                    source = slotIndex;
                    break;
                }
            }

            if (source == -1) {
                continue;
            }

            // Swap the stack into its original position
            transferEvents().swapSlots(source, target, availableSlots);

            // Only mark the destination as restored if the swap actually worked
            if (cached.matches(player, menu.getSlot(target).getItem())) {
                availableSlots.remove(target);
            }

            clearCarriedStack(availableSlots);
        }

        clearCarriedStack(availableSlots);

        ModConstants.DIED = false;
        playBundleInsertSound(BundleInsertSoundEvents.ITEMS_SORTED);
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
