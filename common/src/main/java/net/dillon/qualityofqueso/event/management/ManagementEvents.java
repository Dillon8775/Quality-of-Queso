package net.dillon.qualityofqueso.event.management;

import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.dillon.qualityofqueso.container.ContainerSyncer;
import net.dillon.qualityofqueso.event.ModEvent;
import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.option.eum.management.FilteringMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.client.gui.screens.inventory.DispenserScreen;
import net.minecraft.client.gui.screens.inventory.HopperScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.HashedPatchMap;
import net.minecraft.network.HashedStack;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.helper.ManagementHelper.*;
import static net.dillon.qualityofqueso.helper.MethodHelper.*;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.helper.ModKeyMappingHelper.*;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

/**
 * Holds all management, searching and other feature event classes.
 */
public class ManagementEvents implements ModEvent {
    private final QuesoScreenHolder screen;

    private SearchEvents searchEvents;
    private TransferEvents transferEvents;
    private LockedSlotEvents lockedSlotEvents;
    private SortingEvents sortingEvents;
    private WidgetEvents widgetEvents;
    private QuickEquipEvents quickEquipEvents;
    private ExtractingEvents extractingEvents;

    public ManagementEvents(QuesoScreenHolder screen) {
        this.screen = screen;
    }

    /**
     * The current searching instance to use.
     * <p>For accessing search fields, use {@link WidgetEvents}.</p>
     */
    public SearchEvents searchEvents() {
        if (searchEvents == null) {
            searchEvents = new SearchEvents(screen);
        }
        return searchEvents;
    }

    /**
     * @return the current transferring instance to use.
     */
    public TransferEvents transferEvents() {
        if (transferEvents == null) {
            transferEvents = new TransferEvents(screen);
        }
        return transferEvents;
    }

    /**
     * @return the current locked slot instance to use.
     */
    public LockedSlotEvents lockedSlotEvents() {
        if (lockedSlotEvents == null) {
            lockedSlotEvents = new LockedSlotEvents(screen);
        }
        return lockedSlotEvents;
    }

    /**
     * @return the current sorting instance to use.
     */
    public SortingEvents sortingEvents() {
        if (sortingEvents == null) {
            sortingEvents = new SortingEvents(screen);
        }
        return sortingEvents;
    }

    /**
     * @return the widget instance to use.
     */
    public WidgetEvents widgetEvents() {
        if (widgetEvents == null) {
            widgetEvents = new WidgetEvents(screen);
        }
        return widgetEvents;
    }

    /**
     * @return the current quick equip instance to use.
     */
    public QuickEquipEvents quickEquipEvents() {
        if (quickEquipEvents == null) {
            quickEquipEvents = new QuickEquipEvents(screen);
        }
        return quickEquipEvents;
    }

    /**
     * @return the current extracting event instance to use.
     */
    public ExtractingEvents extractingEvents() {
        if (extractingEvents == null) {
            extractingEvents = new ExtractingEvents(screen);
        }
        return extractingEvents;
    }

    /**
     * @return current screen's cursor stack.
     */
    public ItemStack getCursorStack() {
        return holder().menu().getCarried();
    }

    /**
     * @return the current {@code container size.}
     */
    public int getContainerSize() {
        return holder().container() == null ? 0 : holder().container().getContainerSize();
    }

    /**
     * @return the total size of the {@code screen's slots.}
     */
    public int getTotalSlots() {
        return holder().menu().slots.size();
    }

    /**
     * @return the fromInventory (size) that should be searched.
     */
    public int getInventorySize() {
        return client().misc().searchInventory ? holder().menu().slots.size() : holder().container() == null ? 0 : holder().container().getContainerSize();
    }

    /**
     * @return if the tag is a fabric tag.
     * <p>Automatically returns {@code true} if "ignore fabric tags" is disabled.</p>
     */
    public boolean isFabricTag(String tagLocation) {
        return client().misc().ignoreFabricTags && tagLocation.startsWith("c:");
    }

    /**
     * @return if the slot is a player inventory slot.
     */
    public boolean isPlayerInventorySlot(Slot slot) {
        return slot.container == getLocalPlayer().getInventory();
    }

    /**
     * @return if the stack is a bundle.
     */
    public boolean isBundle(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ItemTags.BUNDLES);
    }

    /**
     * @return if the click can quickly move an item.
     */
    public boolean canQuickMove(MouseButtonEvent event) {
        return modEnabled()
                && event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && !isExcludingOrLockingSlots()
                && holder().managementButtons().getAlwaysQuickMove() != null
                && !transferEvents().canSingularMove()
                ? client().isAlwaysQuickMove() || event.hasShiftDown()
                : event.hasShiftDown();
    }

    /**
     * @return {@code true} if a slot is found from the query, indicating if a button should be enabled or not.
     */
    public boolean shouldButtonBeActive(boolean isPlayerInventory, @Nullable Inventory playerInventory) {
        return shouldButtonBeActive(isPlayerInventory, playerInventory, true, false);
    }

    /**
     * @param isPlayerInventory means button status is directed towards the transfer inventory button
     * @return if the button should be enabled.
     */
    public boolean shouldButtonBeActive(boolean isPlayerInventory, @Nullable Inventory playerInventory, boolean applyFillWhatsPresentFilter, boolean applyFillStacksFilter) {
        if (holder().container() == null || (isPlayerInventory && playerInventory == null)) {
            return false;
        }

        boolean toInventory = !isPlayerInventory;
        int size = isPlayerInventory ? playerInventory.getNonEquipmentItems().size() : holder().container().getContainerSize();
        int filledSlots = 0;

        // Determine the size to iterate through for container-side scans only.
        if (!isPlayerInventory) {
            if (screen instanceof BrewingStandScreen brewingScreen) {
                size = brewingStand(brewingScreen).getContainerSize() - 2;
            } else if (screen instanceof AbstractFurnaceScreen<?> abstractFurnaceScreen
                    && !abstractFurnaceScreen.getMenu().getResultSlot().hasItem()) {
                return false;
            } else if (screen instanceof DispenserScreen dispenserScreen) {
                size = dispenser(dispenserScreen).getContainerSize();
            } else if (screen instanceof HopperScreen hopperScreen) {
                size = hopper(hopperScreen).getContainerSize();
            }
        }

        // Loop through all slots
        for (int i = 0; i < size; i++) {
            Slot slot = holder().menu().getSlot(i);
            ItemStack stack = isPlayerInventory ? playerInventory.getItem(i) : slot.getItem();
            ItemStack cursorStack = getCursorStack();
            boolean isShulkerScreen = isShulkerBoxScreen();
            boolean isCursorShulker = isShulkerScreen && holder().menu().getCarried().is(ItemTags.SHULKER_BOXES);
            boolean isStackShulker = isShulkerScreen && stack.is(ItemTags.SHULKER_BOXES);

            // Skip stacks that are not what the user is attempting to drop
            SlotWidget hoveredSlotWidget = holder().getHoveredSlotWidget();
            if (hoveredSlotHasItem(hoveredSlotWidget) && hasAllQuickDropModifiersDown() && !stack.is(hoveredSlotWidget.slot().getItem().getItem())) {
                continue;
            }

            // Skip slots that are not already present
            if (applyFillWhatsPresentFilter && shouldApplyMatchingFilter() && !isPresent(toInventory, !cursorStack.isEmpty() ? cursorStack : stack)) {
                continue;
            }

            // Skip locked slots
            if (isPlayerInventory) {
                if (lockedSlotEvents().getLockedPlayerSlots().contains(i)) {
                    continue;
                }
            } else if (lockedSlotEvents().isLockedSlot(slot.index)) {
                continue;
            }

            // Test if cursor stacks are present
            if (!cursorStack.isEmpty()) {
                boolean canMoveCursorStack = false;
                for (int k = 0; k < getTotalSlots(); k++) {
                    if (isPlayerInventory && holder().menu().getSlot(k).index < holder().container().getContainerSize()) {
                        continue;
                    } else if (!isPlayerInventory && holder().menu().getSlot(k).index > holder().container().getContainerSize()) {
                        continue;
                    }

                    if (canMoveCursorItem(holder().menu().getSlot(k), true, isPlayerInventory)) {
                        canMoveCursorStack = true;
                        break;
                    }
                }

                if (canMoveCursorStack && !isCursorShulker) {
                    filledSlots++;
                }
            } else {
                // Test if any stack is present
                if (!stack.isEmpty() && !isStackShulker) {
                    filledSlots++;
                }
            }
        }
        return filledSlots != 0
                && !areAllSlotsUnavailable(applyFillWhatsPresentFilter, isPlayerInventory, toInventory, isPlayerInventory ? playerInventory : null)
                && (!applyFillStacksFilter || !shouldFillStacksOnly() || hasFillStacksTransferCandidate(isPlayerInventory, playerInventory, toInventory, applyFillWhatsPresentFilter));
    }

    /**
     * @return {@code true} if all slots are grayed out, or {@code unavailable.}
     */
    public boolean areAllSlotsUnavailable(boolean applyFillWhatsPresentFilter, boolean isPlayerInventory, boolean toInventory, @Nullable Inventory playerInventory) {
        int foundQueries = 0;

        if (isPlayerInventory) {
            for (Slot slot : holder().menu().slots) {
                if (slot.container != playerInventory) {
                    continue;
                }

                if (isExcludedSlot(slot.index)) {
                    continue;
                }

                if (searchEvents().search(holder().searchFields().searchText(), slot, false)) {
                    if (!lockedSlotEvents().isLockedSlot(slot.index) && !(isShulkerBoxScreen() && slot.getItem().is(ItemTags.SHULKER_BOXES))) {
                        if (!applyFillWhatsPresentFilter || !shouldApplyMatchingFilter() || isPresent(toInventory, slot.getItem())) {
                            foundQueries++;
                        }
                    }
                }
            }
        } else {
            for (int i = 0; i < holder().container().getContainerSize(); i++) {
                Slot slot = holder().menu().getSlot(i);

                if (lockedSlotEvents().isLockedSlot(slot.index)) {
                    continue;
                }

                if (isExcludedSlot(slot.index)) {
                    continue;
                }

                if (searchEvents().search(holder().searchFields().searchText(), slot, false)) {
                    foundQueries++;
                }
            }
        }

        return foundQueries == 0;
    }

    /**
     * @return if the user is attempting to exclude or lock slots.
     */
    public boolean isExcludingOrLockingSlots() {
        return isValidScreen()
                && (hasSelectSlotsModifierDown() || hasExcludeSlotsModifierDown())
                && getHoveredSlot(holder().screen()) != null
                && holder().menu().getCarried().isEmpty();
    }

    /**
     * @return {@code true} if the slot is valid to move.
     */
    public boolean isHotbarSlot(int totalSlots, int slotIndex) {
        // If we're in the last 9 slots and hotbar is disabled, return false
        return slotIndex >= totalSlots - 9;
    }

    /**
     * @return {@code true} if the slot is a hotbar slot in the fromInventory.
     */
    public boolean isInventoryHotbarSlot(boolean isInventoryScreen, int slotIndex) {
        // Index 36-44 are hotbar slots in INVENTORY screen.
        return isInventoryScreen && slotIndex <= 44 && slotIndex >= 36;
    }

    /**
     * @return {@code true} if the slot should be excluded entirely.
     */
    public boolean isExcludedInventorySlot(int slotIndex) {
        // Index 5-8 are armor slots. Index 45 is offhand slot. NEVER drop those items.
        return isInventoryScreen() && (slotIndex <= 8 && slotIndex >= 5 || slotIndex == 45);
    }

    /**
     * @return {@code true} if any slot (with the range provided) is filled.
     * <p>{@code default start = 9, default end = 36}</p>
     */
    public boolean isAnySlotFilled(boolean checkHotbar, int start, int end) {
        for (int i = start; i < (client().management().includingHotbar && checkHotbar ? end + 9 : end); i++) {
            Slot slot = holder().menu().getSlot(i);
            if (slot.hasItem()) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return if a slot should be skipped.
     */
    public boolean isExcludedSlot(int slotId) {
        for (int id : holder().excludedSlots()) {
            if (slotId == id) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return if a stack can be combined/merged.
     */
    public boolean canCombine(ItemStack a, ItemStack b) {
        if (a.isEmpty() || b.isEmpty()) {
            return false;
        }
        if (!a.isStackable()) {
            return false;
        }
        if (!ItemStack.isSameItem(a, b)) {
            return false;
        }
        return ItemStack.isSameItemSameComponents(a, b);
    }

    /**
     * Handles smart-moving actions.
     */
    public boolean canMoveCursorItem(Slot fromSlot, boolean ignoreComponents, boolean isPlayerInventory) {
        // Cannot move excluded hotbar slot
        if (!client().management().includingHotbar && isPlayerInventory && isHotbarSlot(getTotalSlots(), fromSlot.index)) {
            return false;
        }

        ItemStack fromStack = fromSlot.getItem();
        if (hasShiftDown() && !ignoreComponents) {
            return ItemStack.isSameItemSameComponents(fromStack.copy(), getCursorStack());
        }
        return ItemStack.isSameItem(fromStack.copy(), getCursorStack());
    }

    /**
     * @return if a stack is in a tag.
     */
    public boolean areStacksInSameTag(ItemStack fromStack, ItemStack toStack) {
        return fromStack.tags().anyMatch(tag -> !isFabricTag(tag.location().toString()) && toStack.is(tag));
    }

    /**
     * @return if two stacks match under the current fill filter mode.
     */
    public boolean matchesFillFilter(ItemStack fromStack, ItemStack toStack) {
        boolean areMatching = fromStack.getItem() == toStack.getItem();
        if (ContainerSyncer.IS_TRACKED_CONTAINER && client().management().containerFiltering && ContainerSyncer.CURRENT_FILTER_TYPE.tag()) {
            return areStacksInSameTag(fromStack, toStack) || areMatching;
        }
        return areMatching;
    }

    /**
     * @return true if the item is present in the opposing inventory/container.
     */
    public boolean isPresent(boolean toInventory, ItemStack sourceStack) {
        if (!isContainerScreen()
                && !isShulkerBoxScreen()
                && !isDropperDispenserOrHopperScreen()) {
            return true;
        }

        if (ContainerSyncer.IS_TRACKED_CONTAINER && client().management().containerFiltering) {
            if (ContainerSyncer.CURRENT_FILTER_MODE == FilteringMode.CURRENT_STACKS) {
                return true;
            }
            return toInventory || itemMatchesPlaceholder(sourceStack);
        }

        int containerSize = getContainerSize();
        int slotSize = getTotalSlots();
        for (int i = (toInventory ? containerSize : 0); i < (toInventory ? slotSize : containerSize); i++) {
            ItemStack opposingStack = holder().menu().getSlot(i).getItem();
            if (!opposingStack.isEmpty() && matchesFillFilter(sourceStack, opposingStack)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return true if the stack matches any placeholder in the current tracked container.
     */
    public boolean itemMatchesPlaceholder(ItemStack sourceStack) {
        if (!ContainerSyncer.IS_TRACKED_CONTAINER || !client().management().containerFiltering) {
            return false;
        }

        for (ItemStack placeholderStack : ContainerSyncer.getCurrentPlaceholderStacks()) {
            if (!placeholderStack.isEmpty() && matchesFillFilter(sourceStack, placeholderStack)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return if stacks match, and handles bundling.
     */
    public boolean areEquivalentSortStacks(ItemStack a, ItemStack b, boolean strictCountMatch) {
        if (a.isEmpty() || b.isEmpty()) {
            return a.isEmpty() && b.isEmpty();
        }
        boolean sameItem = isBundle(a) || isBundle(b)
                ? ItemStack.isSameItemSameComponents(a, b)
                : ItemStack.isSameItem(a, b);
        return sameItem && (!strictCountMatch || a.getCount() == b.getCount());
    }

    /**
     * Performs the {@code click action} to sort items.
     */
    public void clickSlot(int slotId) {
        getMinecraft().gameMode.handleContainerInput(
                holder().menu().containerId,
                slotId,
                0,
                ContainerInput.PICKUP,
                getLocalPlayer()
        );
    }

    /**
     * Sends a "swap slot" click packet.
     */
    public void sendSwapSlotPacket(int source, int index) {
        sendClickSlotPacket(source, ContainerInput.PICKUP);
        sendClickSlotPacket(index, ContainerInput.PICKUP);
        sendClickSlotPacket(source, ContainerInput.PICKUP);
    }

    /**
     * Sends a click slot packet.
     */
    public void sendClickSlotPacket(int slotIndex, ContainerInput containerInput) {
        Minecraft minecraft = getMinecraft();
        ClientPacketListener packetListener = minecraft.getConnection();

        if (minecraft.player == null || packetListener == null) {
            return;
        }

        var handler = minecraft.player.containerMenu;
        int syncId = handler.containerId;
        int stateId = handler.getStateId();

        if (containerInput == ContainerInput.THROW) {
            ItemStack clickedStack = handler.getSlot(slotIndex).getItem();
            if (!clickedStack.isEmpty()) {
                minecraft.gameMode.handleContainerInput(syncId, slotIndex, hasDropOnlyOneItemModifierDown() ? 0 : 1, containerInput, minecraft.player);
            }
            return;
        }

        ItemStack carriedStack = handler.getCarried();
        ItemStack clickedStack = handler.getSlot(slotIndex).getItem();

        HashedPatchMap.HashGenerator hasher = packetListener.decoratedHashOpsGenenerator();

        HashedStack carriedHash = HashedStack.create(carriedStack, hasher);
        HashedStack clickedHash = HashedStack.create(clickedStack, hasher);

        Int2ObjectOpenHashMap<HashedStack> modifiedStacks = new Int2ObjectOpenHashMap<>();
        modifiedStacks.put(slotIndex, clickedHash);

        ServerboundContainerClickPacket packet = new ServerboundContainerClickPacket(
                syncId,
                stateId,
                (short) slotIndex,
                (byte) 0,
                containerInput,
                modifiedStacks,
                carriedHash
        );

        packetListener.send(packet);
    }

    /**
     * @return {@code true} if at least one source stack can fill an existing matching destination stack.
     */
    public boolean hasFillStacksTransferCandidate(boolean isPlayerInventory, @Nullable Inventory playerInventory, boolean toInventory, boolean applyFillWhatsPresentFilter) {
        ItemStack cursorStack = getCursorStack();
        int containerSize = getContainerSize();
        int totalSlots = getTotalSlots();
        int toStart = toInventory ? containerSize : 0;
        int toEnd = toInventory ? totalSlots : containerSize;

        if (!isContainerScreen()
                && !isShulkerBoxScreen()
                && !isDropperDispenserOrHopperScreen()) {
            return true;
        }

        for (Slot sourceSlot : holder().menu().slots) {
            if (isPlayerInventory && sourceSlot.container != playerInventory) {
                continue;
            }
            if (!isPlayerInventory && sourceSlot.index >= containerSize) {
                continue;
            }
            if (sourceSlot.getItem().isEmpty()) {
                continue;
            }
            if (isExcludedSlot(sourceSlot.index)) {
                continue;
            }
            if (!searchEvents().search(holder().searchFields().searchText(), sourceSlot, false)) {
                continue;
            }
            if (lockedSlotEvents().isLockedSlot(sourceSlot.index)) {
                continue;
            }
            if (isShulkerBoxScreen() && sourceSlot.getItem().is(ItemTags.SHULKER_BOXES)) {
                continue;
            }
            if (applyFillWhatsPresentFilter
                    && shouldApplyMatchingFilter()
                    && !isPresent(toInventory, !cursorStack.isEmpty() ? cursorStack : sourceSlot.getItem())) {
                continue;
            }
            if (!cursorStack.isEmpty() && !canMoveCursorItem(sourceSlot, false, isPlayerInventory)) {
                continue;
            }
            if (getDestinationFreeSpaceForStack(sourceSlot.getItem(), toStart, toEnd) > 0) {
                return true;
            }
        }

        return false;
    }

    /**
     * @return true when matching-only filtering should be applied.
     */
    public boolean shouldApplyMatchingFilter() {
        if (ContainerSyncer.IS_TRACKED_CONTAINER && client().management().containerFiltering) {
            return ContainerSyncer.CURRENT_FILTER_MODE == FilteringMode.MATCHING;
        }
        return client().isFiltering();
    }

    /**
     * @return true when fill-stacks-only behavior should be applied.
     */
    public boolean shouldFillStacksOnly() {
        if (ContainerSyncer.IS_TRACKED_CONTAINER && client().management().containerFiltering) {
            return ContainerSyncer.CURRENT_FILTER_MODE == FilteringMode.CURRENT_STACKS;
        }
        return client().isFillingCurrentStacks();
    }

    /**
     * @return total free space in matching destination stacks in the target range.
     */
    public int getDestinationFreeSpaceForStack(ItemStack sourceStack, int toStart, int toEnd) {
        int totalFreeSpace = 0;
        for (int j = toStart; j < toEnd; j++) {
            Slot toSlot = holder().menu().getSlot(j);
            ItemStack toStack = toSlot.getItem();
            if (toStack.isEmpty()) {
                continue;
            }
            if (ContainerSyncer.IS_TRACKED_CONTAINER
                    && client().management().containerFiltering
                    && ContainerSyncer.CURRENT_FILTER_MODE == FilteringMode.CURRENT_STACKS
                    && !itemMatchesPlaceholder(toStack)) {
                continue;
            }
            if (!ItemStack.isSameItemSameComponents(sourceStack, toStack)) {
                continue;
            }
            int maxStackSize = Math.min(toStack.getMaxStackSize(), toSlot.getMaxStackSize(toStack));
            int freeSpace = maxStackSize - toStack.getCount();
            if (freeSpace > 0) {
                totalFreeSpace += freeSpace;
            }
        }
        return totalFreeSpace;
    }

    /**
     * @return {@code true} if the container (or inventory) is full, including/excluding hotbar slots.
     */
    public boolean isContainerFull(boolean inventory) {
        AbstractContainerMenu menu = holder().menu();
        var options = client();

        int containerSize = getContainerSize();

        int inventorySize = options.management().includingHotbar ? 36 : 27;
        int inventoryEnd = containerSize + inventorySize;

        int fromStart = inventory ? containerSize : 0;
        int fromEnd = inventory ? inventoryEnd : containerSize;

        int toStart = inventory ? 0 : containerSize;
        int toEnd = inventory ? containerSize : inventoryEnd;

        int checkStart = inventory ? containerSize : 0;
        int checkEnd = inventory ? inventoryEnd : containerSize;

        int filledSlots = 0;
        Map<Object, Integer> componentFreeSpace = new HashMap<>();
        for (int i = checkStart; i < checkEnd; i++) {
            ItemStack stack = menu.getSlot(i).getItem();
            if (stack.isEmpty()) {
                continue;
            }

            int free = stack.getMaxStackSize() - stack.getCount();
            if (free > 0) {
                componentFreeSpace.merge(stack.getComponents(), free, Math::max);
            }
        }

        for (int i = fromStart; i < fromEnd; i++) {
            Slot fromSlot = menu.getSlot(i);
            ItemStack fromItem = fromSlot.getItem();

            if (fromSlot.hasItem()) {
                filledSlots++;
            }

            if (fromItem.isEmpty()) {
                continue;
            }

            for (int k = toStart; k < toEnd; k++) {
                ItemStack toItem = menu.getSlot(k).getItem();
                if (toItem.isEmpty()) {
                    continue;
                }

                if (ItemStack.isSameItem(toItem, fromItem)) {
                    Integer free = componentFreeSpace.get(toItem.getComponents());
                    if (free != null && free > 0) {
                        return false;
                    }
                }
            }
        }

        return filledSlots == (inventory ? inventorySize : containerSize);
    }

    /**
     * @return the temporary slots (specifically for bundles).
     */
    public int findTemporaryEmptySlotForBundle(int a, int b, List<Integer> allowedSlots) {
        for (int i : allowedSlots) {
            if (i == a || i == b) {
                continue;
            }

            if (!holder().menu().slots.get(i).hasItem()) {
                return i;
            }
        }
        return -1;
    }

    /**
     * @return a temporary empty slot for parking the carried stack.
     */
    public int findTemporaryEmptySlotForCursor() {
        for (Slot slot : holder().menu().slots) {
            if (slot.hasItem()) {
                continue;
            }
            if (isExcludedSlot(slot.index)) {
                continue;
            }
            if (client().lockedSlots().lockedSlots && lockedSlotEvents().isLockedSlot(slot.index)) {
                continue;
            }
            return slot.index;
        }
        return -1;
    }

    @Override
    public QuesoScreenHolder holder() {
        return this.screen;
    }
}