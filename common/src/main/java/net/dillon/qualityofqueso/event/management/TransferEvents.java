package net.dillon.qualityofqueso.event.management;

import net.dillon.qualityofqueso.container.ContainerSyncer;
import net.dillon.qualityofqueso.container.CopperFilter;
import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.option.custom.management.stored.FilteringMode;
import net.dillon.qualityofqueso.server.DedicatedServerStorage;
import net.dillon.qualityofqueso.widget.management.SwapButton;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;

import java.util.*;

import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.helper.ManagementHelper.*;
import static net.dillon.qualityofqueso.helper.MethodHelper.performClickSlot;
import static net.dillon.qualityofqueso.helper.ModConstants.MOVE_AMOUNT;
import static net.dillon.qualityofqueso.helper.ModKeyMappingHelper.*;
import static net.dillon.qualityofqueso.helper.SoundHelper.*;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.*;

/**
 * Handles transferring/basic management related things.
 */
public class TransferEvents extends ManagementEvents {
    private static final int MERCHANT_RESULT_SLOT = 2;

    public TransferEvents(QuesoScreenHolder screen) {
        super(screen);
    }

    /**
     * Helper method to drop all selected items in the respective inventory/container.
     */
    public void dropItems() {
        boolean dropFromInventory = isInventoryScreen();
        moveItems(true, true, dropFromInventory, false);
    }

    /**
     * Helper method to transfer all selected items in the respective inventory/container.
     */
    public void transferItems(boolean toInventory, boolean canSingleMove) {
        moveItems(toInventory, false, false, canSingleMove);
    }

    /**
     * @return if the user can single move an item.
     */
    public boolean canSingularMove() {
        return management().scrollMoving && canScrollMoveAndHasScrollModifierDown();
    }

    /**
     * @return if the user can singular quick drop an item.
     */
    public boolean canSingularQuickDrop(KeyEvent event) {
        return management().scrollMoving
                && event.key() == boundedKey(getDropKey()).getValue()
                && hasDropOnlyOneItemModifierDown()
                && hoveredSlotHasItem(holder().getHoveredSlotWidget());
    }

    /**
     * Performs a singular drop on an item.
     */
    public void performSingularDrop(SlotWidget hoveredSlotWidget) {
        if (hoveredSlotWidget == null) {
            return;
        }

        Slot hoveredSlot = hoveredSlotWidget.slot();

        for (int i = 0; i < MOVE_AMOUNT; i++) {
            sendClickSlotPacket(hoveredSlot.index, ContainerInput.THROW);
        }
    }

    /**
     * @return if the stack has a fuel component.
     */
    private boolean isFuel(ItemStack stack) {
        return stack.has(DataComponents.COOKING_FUEL) || stack.has(DataComponents.BREWING_FUEL);
    }

    /**
     * Transfers items from one container to another.
     */
    public void moveItems(boolean toInventory, boolean drop, boolean fromInventory, boolean canSingleMove) {
        int totalSlots = getTotalSlots();
        int playerStorageStart = findPlayerStorageStartIndex();
        int playerStorageEnd = findPlayerStorageEndIndexExclusive();
        int containerSize = getContainerSize();
        SlotWidget hoveredSlotWidget = holder().getHoveredSlotWidget();
        ItemStack hoveredDropFilter = drop && hoveredSlotHasItem(hoveredSlotWidget) ? hoveredSlotWidget.slot().getItem().copy() : ItemStack.EMPTY;

        int containerEnd = playerStorageStart != -1 ? playerStorageStart : Math.max(0, Math.min(containerSize, totalSlots));
        int effectivePlayerStart = playerStorageStart != -1 ? playerStorageStart : containerEnd;
        int effectivePlayerEnd = playerStorageEnd > effectivePlayerStart ? playerStorageEnd : totalSlots;

        int fromStart = toInventory ? 0 : effectivePlayerStart;
        int fromEnd = toInventory ? containerEnd : effectivePlayerEnd;
        int toStart = toInventory ? effectivePlayerStart : 0;
        int toEnd = toInventory ? effectivePlayerEnd : containerEnd;

        if (drop && fromInventory) {
            fromStart = effectivePlayerStart;
            fromEnd = effectivePlayerEnd;
        }

        if (isBrewingStandScreen()) {
            fromStart = 0;
            fromEnd = 3;
        }

        if (isFurnaceScreen()) {
            fromStart = 2;
            fromEnd = 3;
        }

        boolean movedItem = false;
        boolean singleMoveMode = canSingleMove && !drop && canScrollMoveAndHasScrollModifierDown();
        ItemStack cursorFilterStack = getCursorStack().copy();
        boolean canSingleWithCursor = cursorFilterStack.isEmpty() || findTemporaryEmptySlotForCursor() != -1;

        // Normal logic (dropping and quick move)
        for (int i = fromStart; i < fromEnd; i++) {
            Slot fromSlot = holder().menu().getSlot(i);
            ItemStack fromStack = fromSlot.getItem();

            // Skip player-chosen excluded slots
            if (isExcludedSlot(fromSlot.index)) {
                continue;
            }

            if (searchEvents().isFilteredBySearch(fromSlot, false)) {
                continue; // Then skip container slot if query not found via search
            } else if (!mutable().isIncludingHotbar) {
                if (drop) {
                    if (isExcludedInventorySlot(fromSlot.index) || isInventoryHotbarSlot(isInventoryScreen(), fromSlot.index)) {
                        continue; // If dropping from InventoryScreen, and it's an excluded slot AND fromInventory hotbar slot, skip slot and continue
                    }
                } else if (!toInventory && isHotbarSlot(fromEnd, fromSlot.index)) {
                    continue; // Otherwise, check if it's a hotbar slot in normal container
                }
            }

            if (lockedSlots().lockedSlots && lockedSlotEvents().isLockedSlot(fromSlot.index)) { // Skip locked slots (always)
                continue;
            } else if (!drop && shouldApplyMatchingFilter() && !isPresent(toInventory, fromStack)) { // Skip items that aren't already present/filteredMode
                continue;
            } else if (drop && !hoveredDropFilter.isEmpty() && !fromSlot.getItem().is(hoveredDropFilter.getItem())) { // Only drop items matching the initially hovered item
                continue;
            }

            if (CopperFilter.getMovableCount(fromSlot) > 0) {
                ItemStack cursorStack = getCursorStack();
                // Only transfer items if the query matches whatever the cursor is holding
                ContainerInput slotActionType = drop ? ContainerInput.THROW : ContainerInput.QUICK_MOVE;

                if (shouldFillStacksOnly() && !drop) {
                    if (!cursorStack.isEmpty() && !canMoveCursorItem(fromSlot, false, toInventory)) {
                        continue;
                    }

                    int movableAmount = Math.min(fromStack.getCount(), getDestinationFreeSpaceForStack(fromStack, toStart, toEnd));
                    if (movableAmount <= 0) {
                        continue;
                    }

                    if (moveSingleFromSourceSlot(
                            fromSlot,
                            toStart,
                            toEnd,
                            movableAmount,
                            toInventory,
                            cursorStack,
                            !cursorStack.isEmpty(),
                            false
                    )) {
                        movedItem = true;
                    }
                    continue;
                }

                if (singleMoveMode && canSingleWithCursor) {
                    if (moveSingleFromSourceSlot(
                            fromSlot,
                            toStart,
                            toEnd,
                            MOVE_AMOUNT,
                            toInventory,
                            cursorFilterStack,
                            !cursorFilterStack.isEmpty(),
                            true
                    )) {
                        movedItem = true;
                    }
                } else if (!cursorStack.isEmpty()) {
                    if (canMoveCursorItem(fromSlot, false, toInventory)) {
                        sendClickSlotPacket(i, slotActionType);
                        movedItem = true;
                    }
                }
                // If cursor has nothing in it, move all items over
                else {
                    for (int k = 0; k < (drop ? MOVE_AMOUNT : 1); k++) {
                        sendClickSlotPacket(i, slotActionType);
                    }
                    movedItem = true;
                }
            }
        }

        if (movedItem) {
            if (drop) {
                playBundleDropContentsSound();
            } else {
                playBundleInsertSound();
            }
        } else {
            if (drop) {
                playButtonInactiveSound();
            } else {
                playButtonInactiveSound();
            }
        }
    }

    /**
     * Moves half of the hovered stack into the opposite inventory.
     *
     * @return {@code true} if at least one item was moved.
     */
    public boolean moveHalfFromSourceSlot(Slot sourceSlot, boolean toInventory) {
        if (sourceSlot == null || !sourceSlot.hasItem()) {
            return false;
        }

        int amount = (sourceSlot.getItem().getCount() + 1) / 2;
        int totalSlots = getTotalSlots();

        int toStart;
        int toEnd;

        if (isInventoryScreen()) {
            // Inventory screen: 1-4 crafting grid, 9-44 player storage
            toStart = toInventory ? 9 : 1;
            toEnd = toInventory ? Math.min(totalSlots, 45) : 5;
        } else {
            int containerSize = getContainerBoundaryForSingleMove();

            toStart = toInventory ? containerSize : 0;
            toEnd = toInventory ? totalSlots : containerSize;
        }

        ItemStack cursorStack = getCursorStack();

        return moveSingleFromSourceSlot(
                sourceSlot,
                toStart,
                toEnd,
                amount,
                toInventory,
                ItemStack.EMPTY,
                !cursorStack.isEmpty(),
                true
        );
    }

    /**
     * Moves one item matching the hovered stack based on scroll direction.
     *
     * <p>Scrolling up transfers from inventory to container.
     * Scrolling down transfers from container to inventory.</p>
     *
     * @return {@code true} if the scroll was handled.
     */
    public boolean tryMoveSingleFromScroll(SlotWidget hoveredSlotWidget, double scrollY) {
        if (!management().scrollMoving
                || !hoveredSlotHasItem(hoveredSlotWidget)
                || scrollY == 0) {
            return false;
        }

        Slot hoveredSlot = hoveredSlotWidget.slot();

        if (hoveredSlot.index == 0 && (isCraftingScreen() || isInventoryScreen())) {
            return moveSingleCraftingResult(hoveredSlot);
        }

        if (hoveredSlot.index == MERCHANT_RESULT_SLOT && isMerchantScreen()) {
            return moveSingleTradeResult(hoveredSlot);
        }

        boolean toContainer = scrollY > 0;
        boolean toInventory = !toContainer;
        int totalSlots = getTotalSlots();
        int fromStart;
        int fromEnd;
        int toStart;
        int toEnd;

        if (isInventoryScreen()) {
            // Inventory screen layout:
            // 0 result, 1-4 crafting input, 5-8 armor, 9-35 inventory, 36-44 hotbar, 45 offhand.
            int playerStorageStart = 9;
            int playerStorageEnd = Math.min(totalSlots, 45);
            int craftingStart = 1;
            int craftingEnd = Math.min(totalSlots, 5);

            if (toContainer) {
                fromStart = playerStorageStart;
                fromEnd = playerStorageEnd;
                toStart = craftingStart;
                toEnd = craftingEnd;
            } else {
                fromStart = craftingStart;
                fromEnd = craftingEnd;
                toStart = playerStorageStart;
                toEnd = playerStorageEnd;
            }
        } else {
            int containerSize = getContainerBoundaryForSingleMove();
            if (containerSize <= 0) {
                return false;
            }

            fromStart = toContainer ? containerSize : 0;
            fromEnd = toContainer ? totalSlots : containerSize;
            toStart = toContainer ? 0 : containerSize;
            toEnd = toContainer ? containerSize : totalSlots;
        }

        ItemStack targetItem = hoveredSlot.getItem();
        int hoveredIndex = hoveredSlot.index;
        boolean allowEmptyTargets = true;

        if (hoveredIndex >= fromStart
                && hoveredIndex < fromEnd
                && canUseScrollSourceSlot(hoveredSlot, targetItem, toContainer, totalSlots)) {
            if (tryMoveIntoPreferredSlot(hoveredSlot, toContainer, targetItem)) {
                return true;
            }

            return moveSingleFromSourceSlot(
                    hoveredSlot,
                    toStart,
                    toEnd,
                    1,
                    toInventory,
                    targetItem,
                    !getCursorStack().isEmpty(),
                    allowEmptyTargets,
                    true,
                    null
            );
        }

        for (int i = fromStart; i < fromEnd; i++) {
            Slot sourceSlot = holder().menu().getSlot(i);
            if (sourceSlot.index == hoveredIndex || !canUseScrollSourceSlot(sourceSlot, targetItem, toContainer, totalSlots)) {
                continue;
            }

            if (tryMoveIntoPreferredSlot(sourceSlot, toContainer, targetItem)) {
                return true;
            }

            Slot preferredTarget = hoveredIndex >= toStart && hoveredIndex < toEnd
                    ? hoveredSlot
                    : null;

            return moveSingleFromSourceSlot(
                    sourceSlot,
                    toStart,
                    toEnd,
                    1,
                    toInventory,
                    targetItem,
                    !getCursorStack().isEmpty(),
                    allowEmptyTargets,
                    true,
                    preferredTarget
            );
        }
        return false;
    }

    /**
     * Moves one item between the cursor stack and the hovered bundle.
     *
     * <p>Scrolling up inserts into the bundle.
     * Scrolling down takes out of the bundle.</p>
     *
     * @return {@code true} if the scroll was handled, even if nothing can be moved, so that the bundle's selected item doesn't change instead.
     */
    public boolean tryMoveSingleWithBundle(SlotWidget hoveredSlotWidget, double scrollY) {
        ItemStack cursorStack = getCursorStack();
        if (scrollY == 0
                || !hoveredSlotHasItem(hoveredSlotWidget)
                || !(hoveredSlotWidget.slot().getItem().getItem() instanceof BundleItem)) {
            return false;
        }

        Slot bundleSlot = hoveredSlotWidget.slot();

        // With an empty cursor, scrolling moves the bundle itself, unless the user was already moving items with this bundle
        if (cursorStack.isEmpty() && bundleSlot != holder().getActiveBundleSlot()) {
            return false;
        }
        holder().setActiveBundleSlot(bundleSlot);

        BundleContents contents = bundleSlot.getItem().get(DataComponents.BUNDLE_CONTENTS);
        boolean hardLocked = lockedSlots().lockedSlots && lockedSlots().hardLockSlots && lockedSlotEvents().isLockedSlot(bundleSlot.index);

        if (contents == null || hardLocked || !bundleSlot.allowModification(getLocalPlayer())) {
            return true;
        }

        if (scrollY > 0) {
            insertSingleIntoBundle(bundleSlot, contents, cursorStack);
        } else {
            takeSingleFromBundle(bundleSlot, contents, cursorStack);
        }
        return true;
    }

    /**
     * Forgets the last used bundle once the mouse is no longer over it.
     */
    public void updateActiveBundle() {
        if (holder().getActiveBundleSlot() == null) {
            return;
        }

        SlotWidget hoveredSlotWidget = holder().getHoveredSlotWidget();
        if (hoveredSlotWidget == null || hoveredSlotWidget.slot() != holder().getActiveBundleSlot()) {
            holder().setActiveBundleSlot(null);
        }
    }

    /**
     * Moves one item from the cursor stack into a bundle.
     */
    private void insertSingleIntoBundle(Slot bundleSlot, BundleContents contents, ItemStack cursorStack) {
        if (cursorStack.isEmpty() || contents.asMutable().tryInsert(cursorStack.copyWithCount(1)) == 0) {
            return;
        }

        // Clicking a bundle inserts as much as possible, so the last item can simply be clicked in
        if (cursorStack.getCount() == 1) {
            clickSlot(bundleSlot.index);
            return;
        }

        // The rest of the cursor stack must be able to sit in the bundle's slot for a moment
        if (!bundleSlot.mayPlace(cursorStack) || cursorStack.getCount() > bundleSlot.getMaxStackSize(cursorStack)) {
            return;
        }

        int temp = findTemporaryEmptyStorageSlot(cursorStack);
        if (temp == -1) {
            return;
        }

        // Place one item into the temporary slot
        clickSlot(temp, 1);
        // Swap the cursor stack with the bundle (right-clicking never inserts)
        clickSlot(bundleSlot.index, 1);
        // Pick up the single item with the bundle
        clickSlot(temp);
        // Swap the bundle back with the cursor stack
        clickSlot(bundleSlot.index, 1);
    }

    /**
     * Takes one item matching the cursor stack out of a bundle, or the selected/first item if the cursor is empty.
     */
    private void takeSingleFromBundle(Slot bundleSlot, BundleContents contents, ItemStack cursorStack) {
        boolean cursorEmpty = cursorStack.isEmpty();
        if (contents.isEmpty() || (!cursorEmpty && cursorStack.getCount() >= cursorStack.getMaxStackSize())) {
            return;
        }

        // Bundles take out the selected item, or the first one if nothing is selected
        int selectedIndex = Math.max(contents.getSelectedItemIndex(), 0);
        List<ItemStack> bundleStacks = contents.itemCopies().toList();
        int takeIndex = -1;
        if (cursorEmpty) {
            takeIndex = selectedIndex;
        } else {
            for (int i = 0; i < bundleStacks.size(); i++) {
                if (ItemStack.isSameItemSameComponents(bundleStacks.get(i), cursorStack)) {
                    takeIndex = i;
                    break;
                }
            }
        }
        if (takeIndex == -1) {
            return;
        }

        ItemStack takenStack = bundleStacks.get(takeIndex);
        boolean needsTemp = !cursorEmpty || takenStack.getCount() > 1;
        int temp = needsTemp ? findTemporaryEmptyStorageSlot(takenStack) : -1;
        if (needsTemp && temp == -1) {
            return;
        }

        if (takeIndex != selectedIndex) {
            if (getMinecraft().getConnection() == null) {
                return;
            }
            BundleItem.toggleSelectedItem(bundleSlot.getItem(), takeIndex);
            getMinecraft().getConnection().send(new ServerboundSelectBundleItemPacket(bundleSlot.index, takeIndex));
        }

        // Park the cursor stack, since items can only be taken out with an empty cursor
        if (!cursorEmpty) {
            clickSlot(temp);
        }
        // Take the entire stack out of the bundle
        clickSlot(bundleSlot.index, 1);
        if (!needsTemp) {
            return;
        }
        // Add one item to the parked stack
        clickSlot(temp, 1);
        // Put the rest back into the bundle
        if (!getCursorStack().isEmpty()) {
            clickSlot(bundleSlot.index);
        }
        // Pick the parked stack back up
        clickSlot(temp);
    }

    /**
     * Tries to move into preferred GUI slots first, when applicable.
     */
    private boolean tryMoveIntoPreferredSlot(Slot sourceSlot, boolean toContainer, ItemStack targetItem) {
        if (!toContainer) {
            return false;
        }

        if (isCurrentLevelNull()) {
            return false;
        }

        if (holder().screen() instanceof AbstractFurnaceScreen<?> && isFuel(sourceSlot.getItem())) {
            // Furnace Slots: 0=input, 1=fuel, 2=result.
            return moveSingleFromSourceSlot(
                    sourceSlot,
                    1,
                    2,
                    1,
                    false,
                    targetItem,
                    !getCursorStack().isEmpty(),
                    true,
                    true,
                    null
            );
        }

        if (holder().screen() instanceof BrewingStandScreen && targetItem.is(Items.BLAZE_POWDER)) {
            // Brewing Slots: 0=input, 4=fuel, 5=last.
            return moveSingleFromSourceSlot(
                    sourceSlot,
                    4,
                    5,
                    1,
                    false,
                    targetItem,
                    !getCursorStack().isEmpty(),
                    true,
                    true,
                    null
            );
        }

        if (holder().screen() instanceof EnchantmentScreen && targetItem.is(Items.LAPIS_LAZULI)) {
            // Enchantment Slots: 0=input, 1=lapis.
            return moveSingleFromSourceSlot(
                    sourceSlot,
                    1,
                    2,
                    1,
                    false,
                    targetItem,
                    !getCursorStack().isEmpty(),
                    true,
                    true,
                    null
            );
        }

        return false;
    }

    /**
     * Single moves an item out of the crafting result slot.
     */
    private boolean moveSingleCraftingResult(Slot resultSlot) {
        if (!resultSlot.hasItem() || !getCursorStack().isEmpty()) {
            return false;
        }

        int totalSlots = getTotalSlots();
        int playerStart;
        int playerEnd;

        if (isInventoryScreen()) {
            playerStart = 9;
            playerEnd = Math.min(totalSlots, 45);
        } else {
            playerStart = getContainerBoundaryForSingleMove();
            playerEnd = totalSlots;
        }

        // Take exactly one crafted result (vanilla handles all crafting logic)
        performClickSlot(
                holder().screen(),
                resultSlot.index,
                0,
                ContainerInput.PICKUP
        );

        // If crafting failed or nothing was picked up
        ItemStack carried = getCursorStack();
        if (carried.isEmpty()) {
            return false;
        }

        // Try to place into existing stacks first
        for (int i = playerStart; i < playerEnd; i++) {
            Slot slot = holder().menu().getSlot(i);

            if (!slot.hasItem()) {
                continue;
            }
            if (!slot.mayPlace(carried)) {
                continue;
            }
            if (!ItemStack.isSameItemSameComponents(slot.getItem(), carried)) {
                continue;
            }

            int max = Math.min(slot.getMaxStackSize(), slot.getMaxStackSize(slot.getItem()));
            if (slot.getItem().getCount() >= max) {
                continue;
            }

            performClickSlot(
                    holder().screen(),
                    slot.index,
                    0,
                    ContainerInput.PICKUP
            );

            break;
        }

        // If still carrying item(s), place into empty slot
        if (!getCursorStack().isEmpty()) {
            for (int i = playerStart; i < playerEnd; i++) {
                Slot slot = holder().menu().getSlot(i);

                if (slot.hasItem()) {
                    continue;
                }
                if (!slot.mayPlace(getCursorStack())) {
                    continue;
                }

                performClickSlot(
                        holder().screen(),
                        slot.index,
                        0,
                        ContainerInput.PICKUP
                );

                break;
            }
        }

        // If still not placed, return to cursor safety net
        if (!getCursorStack().isEmpty()) {

            performClickSlot(
                    holder().screen(),
                    resultSlot.index,
                    0,
                    ContainerInput.PICKUP
            );
        }

        return true;
    }

    /**
     * Performs exactly one trade and moves the result into the player's inventory.
     *
     * <p>The result slot never accepts items back, and clicking it again would trade again,
     * so nothing is picked up unless the entire result fits.</p>
     */
    private boolean moveSingleTradeResult(Slot resultSlot) {
        LocalPlayer player = getLocalPlayer();
        if (player == null || !resultSlot.hasItem() || !getCursorStack().isEmpty()) {
            return false;
        }

        ItemStack result = resultSlot.getItem().copy();
        List<Slot> matchingSlots = new ArrayList<>();
        List<Slot> emptySlots = new ArrayList<>();
        int room = 0;

        for (int i = MERCHANT_RESULT_SLOT + 1; i < getTotalSlots(); i++) {
            Slot slot = holder().menu().getSlot(i);
            if (!slot.mayPlace(result)) {
                continue;
            }

            if (!slot.hasItem()) {
                emptySlots.add(slot);
                room += slot.getMaxStackSize(result);
            } else if (ItemStack.isSameItemSameComponents(slot.getItem(), result)) {
                int slotRoom = slot.getMaxStackSize(result) - slot.getItem().getCount();
                if (slotRoom > 0) {
                    matchingSlots.add(slot);
                    room += slotRoom;
                }
            }
        }

        if (room < result.getCount()) {
            return false;
        }

        // Fill from the end of the hotbar like vanilla, unless perpendicular quick moving is enabled
        if (!DedicatedServerStorage.PERPENDICULAR_QUICK_MOVING.get(player.getUUID())) {
            Collections.reverse(matchingSlots);
            Collections.reverse(emptySlots);
        }

        // Take the result of one trade (vanilla handles the payment)
        performClickSlot(holder().screen(), resultSlot.index, 0, ContainerInput.PICKUP);
        if (getCursorStack().isEmpty()) {
            return false;
        }

        // Existing stacks first, then empty slots
        List<Slot> targets = new ArrayList<>(matchingSlots);
        targets.addAll(emptySlots);
        for (Slot target : targets) {
            if (getCursorStack().isEmpty()) {
                break;
            }
            performClickSlot(holder().screen(), target.index, 0, ContainerInput.PICKUP);
        }

        return true;
    }

    /**
     * @return the container/player boundary index used for single-item moving.
     */
    private int getContainerBoundaryForSingleMove() {
        int containerSize = getContainerSize();
        if (containerSize > 0) {
            return containerSize;
        }

        int playerStorageStart = findPlayerStorageStartIndex();
        if (playerStorageStart > 0) {
            return playerStorageStart;
        }

        return isCraftingScreen() ? 5 : 0;
    }

    /**
     * @return the first screen slot index that belongs to player storage (main inventory or hotbar).
     */
    private int findPlayerStorageStartIndex() {
        if (getLocalPlayer() == null) {
            return -1;
        }

        Inventory playerInventory = getLocalPlayer().getInventory();
        int firstPlayerStorageSlot = Integer.MAX_VALUE;

        for (Slot slot : holder().menu().slots) {
            if (slot.container != playerInventory) {
                continue;
            }

            int playerSlot = slot.getContainerSlot();
            if (playerSlot >= 0 && playerSlot <= 35) {
                firstPlayerStorageSlot = Math.min(firstPlayerStorageSlot, slot.index);
            }
        }

        return firstPlayerStorageSlot == Integer.MAX_VALUE ? -1 : firstPlayerStorageSlot;
    }

    /**
     * @return if the user can use singular moving.
     */
    private boolean canUseScrollSourceSlot(Slot sourceSlot, ItemStack targetItem, boolean toContainer, int totalSlots) {
        if (CopperFilter.getMovableCount(sourceSlot) <= 0) {
            return false;
        }
        if (!ItemStack.isSameItemSameComponents(sourceSlot.getItem(), targetItem)) {
            return false;
        }
        // Never trade while scrolling over a different slot
        if (sourceSlot.index == MERCHANT_RESULT_SLOT && isMerchantScreen()) {
            return false;
        }
        if (isExcludedSlot(sourceSlot.index)) {
            return false;
        }
        return !lockedSlots().lockedSlots || !lockedSlots().hardLockSlots || !lockedSlotEvents().isLockedSlot(sourceSlot.index);
    }

    /**
     * Moves one item from a single source slot into the target range.
     *
     * @param filterStack if non-empty, source stack must match this stack.
     * @param preserveCarriedStack if true, carried stack is parked/restored around the move.
     * @param allowEmptyTargets if false, the move only stacks into existing destination stacks.
     *
     * @return {@code true} if one item was moved.
     */
    public boolean moveSingleFromSourceSlot(Slot sourceSlot, int toStart, int toEnd, int amount, boolean toInventory, ItemStack filterStack, boolean preserveCarriedStack, boolean allowEmptyTargets) {
        return moveSingleFromSourceSlot(sourceSlot, toStart, toEnd, amount, toInventory, filterStack, preserveCarriedStack, allowEmptyTargets, false, null);
    }

    /**
     * Moves one item from a single source slot into the target range.
     *
     * @param ignoreContainerFiltering if true, skip tracked-container filter restrictions.
     *
     * @return {@code true} if one item was moved.
     */
    public boolean moveSingleFromSourceSlot(Slot sourceSlot, int toStart, int toEnd, int amount, boolean toInventory, ItemStack filterStack, boolean preserveCarriedStack, boolean allowEmptyTargets, boolean ignoreContainerFiltering, Slot preferredTarget) {
        if (sourceSlot == null || !sourceSlot.hasItem()) {
            return false;
        }

        // Always leave one item behind in copper golem filtered containers
        amount = Math.min(amount, CopperFilter.getMovableCount(sourceSlot));
        if (amount <= 0) {
            return false;
        }

        int parkedCursorSlot = -1;
        if (preserveCarriedStack && !getCursorStack().isEmpty()) {
            parkedCursorSlot = findTemporaryEmptySlotForCursor();

            if (parkedCursorSlot == -1) {
                return false;
            }

            performClickSlot(holder().screen(), parkedCursorSlot, 0, ContainerInput.PICKUP);
        }

        try {
            if (!filterStack.isEmpty() && !ItemStack.isSameItemSameComponents(sourceSlot.getItem(), filterStack)) {
                return false;
            }

            Deque<Slot> emptySlots = new ArrayDeque<>();
            List<Slot> nonEmptySlots = new ArrayList<>();
            LocalPlayer player = getLocalPlayer();
            boolean iterateBackwards = (!DedicatedServerStorage.PERPENDICULAR_QUICK_MOVING.get(player.getUUID())) && toInventory;
            int step = iterateBackwards ? -1 : 1;
            int start = iterateBackwards ? toEnd - 1 : toStart;
            int endExclusive = iterateBackwards ? toStart - 1 : toEnd;

            for (int i = start; i != endExclusive; i += step) {
                Slot target = holder().menu().getSlot(i);
                if (target.index == parkedCursorSlot) {
                    continue;
                }
                if (target.hasItem()) {
                    nonEmptySlots.add(target);
                } else if (allowEmptyTargets) {
                    emptySlots.add(target);
                }
            }

            if (preferredTarget != null && nonEmptySlots.remove(preferredTarget)) {
                nonEmptySlots.addFirst(preferredTarget);
            }

            boolean movedOne = false;
            for (int i = 0; i < amount; i++) {
                if (quickTransferSingle(emptySlots, nonEmptySlots, sourceSlot, ignoreContainerFiltering)) {
                    movedOne = true;
                }
            }
            return movedOne;
        } finally {
            if (parkedCursorSlot != -1) {
                // If a move path left something on the cursor, attempt to return it to source first.
                if (!holder().menu().getCarried().isEmpty()) {
                    performClickSlot(holder().screen(), sourceSlot.index, 0, ContainerInput.PICKUP);
                }

                // Restore the originally parked carried stack when possible.
                if (holder().menu().getCarried().isEmpty()) {
                    Slot parkedSlot = holder().menu().getSlot(parkedCursorSlot);

                    if (parkedSlot.hasItem()) {
                        performClickSlot(holder().screen(), parkedCursorSlot, 0, ContainerInput.PICKUP);
                    }
                }
            }
        }
    }

    /**
     * @return the index after the last screen slot that belongs to player storage (main inventory or hotbar).
     */
    private int findPlayerStorageEndIndexExclusive() {
        LocalPlayer player = getLocalPlayer();
        if (player == null) {
            return -1;
        }

        Inventory playerInventory = player.getInventory();
        int lastPlayerStorageSlot = -1;

        for (Slot slot : holder().menu().slots) {
            if (slot.container != playerInventory) {
                continue;
            }

            int playerSlot = slot.getContainerSlot();
            if (playerSlot >= 0 && playerSlot <= 35) {
                lastPlayerStorageSlot = Math.max(lastPlayerStorageSlot, slot.index);
            }
        }

        return lastPlayerStorageSlot == -1 ? -1 : lastPlayerStorageSlot + 1;
    }

    /**
     * Quickly moves {@code one item} from the {@code source slot.}
     *
     * @param ignoreContainerFiltering if true, skip tracked-container filter restrictions.
     *
     * @return {@code true} if exactly one item was moved from the source slot.
     */
    public boolean quickTransferSingle(Deque<Slot> emptySlots, List<Slot> nonEmptySlots, Slot sourceSlot, boolean ignoreContainerFiltering) {
        ItemStack original = sourceSlot.getItem();
        if (original.isEmpty()) {
            return false;
        }

        if (!holder().menu().getCarried().isEmpty()) {
            return false;
        }

        int slotId = sourceSlot.index;

        // Pick up full stack
        performClickSlot(holder().screen(), slotId, 0, ContainerInput.PICKUP);

        ItemStack carried = holder().menu().getCarried();
        if (carried.isEmpty()) {
            return false;
        }

        boolean movedOne = false;

        // Try stacking into existing stacks first (1 item only)
        for (Slot target : nonEmptySlots) {
            if (carried.isEmpty()) {
                break;
            }

            if (!target.mayPlace(carried)) {
                continue;
            }

            if (!ignoreContainerFiltering
                    && ContainerSyncer.IS_TRACKED_CONTAINER
                    && management().containerFiltering
                    && ContainerSyncer.CURRENT_FILTER_MODE == FilteringMode.CURRENT_STACKS
                    && !itemMatchesPlaceholder(target.getItem())) {
                continue;
            }

            if (!ItemStack.isSameItemSameComponents(carried, target.getItem())) {
                continue;
            }

            int max = Math.min(target.getMaxStackSize(), target.getMaxStackSize(target.getItem()));
            if (target.getItem().getCount() >= max) {
                continue;
            }

            // Right-click places 1 item
            performClickSlot(holder().screen(), target.index, 1, ContainerInput.PICKUP);

            movedOne = true;
            // Only move one item total per source sourceSlot
            break;
        }

        // STEP 3: try empty slots if nothing stacked
        if (!movedOne) {
            for (Iterator<Slot> it = emptySlots.iterator(); it.hasNext();) {
                Slot empty = it.next();

                if (!empty.mayPlace(carried)) {
                    continue;
                }

                performClickSlot(holder().screen(), empty.index, 1, ContainerInput.PICKUP);

                if (empty.hasItem()) {
                    nonEmptySlots.add(empty);
                    it.remove();
                    movedOne = true;
                    break;
                }
            }
        }

        // Return leftovers to original sourceSlot
        if (!holder().menu().getCarried().isEmpty()) {
            performClickSlot(holder().screen(), slotId, 0, ContainerInput.PICKUP);

            // Defensive second pass: in edge cases (e.g., transient slot mutation), first restore can fail.
            if (!holder().menu().getCarried().isEmpty()) {
                performClickSlot(holder().screen(), slotId, 0, ContainerInput.PICKUP);
            }
        }

        return movedOne;
    }

    /**
     * Calls {@link ManagementEvents#clickSlot(int)} to sort items.
     */
    public void swapSlots(int a, int b, List<Integer> sortableSlots) {
        AbstractContainerMenu menu = holder().menu();
        ItemStack aStack = menu.slots.get(a).getItem();
        ItemStack bStack = menu.slots.get(b).getItem();

        // Bundle interactions can consume carried items, so route these swaps
        // through an empty temp slot to force a true swap.
        if (isBundle(aStack)
                || isBundle(bStack)
                || aStack.has(DataComponents.CONTAINER)
                || bStack.has(DataComponents.CONTAINER)
        ) {
            int temp = findTemporaryEmptySlotForBundle(a, b, sortableSlots);
            if (temp != -1) {
                clickSlot(a);
                clickSlot(temp);
                clickSlot(b);
                clickSlot(a);
                clickSlot(temp);
                clickSlot(b);
            }
            return;
        }

        // For same-item swaps, click order matters when one side is full.
        // If we click a full destination second, the swap can no-op.
        if (canCombine(aStack, bStack)) {
            int bMax = Math.min(bStack.getMaxStackSize(), menu.slots.get(b).getMaxStackSize(bStack));
            if (bStack.getCount() >= bMax) {
                // Reverse order: pick B first, merge into A, then place remainder to B.
                clickSlot(b);
                clickSlot(a);
                clickSlot(b);
                return;
            }
        }

        // Pick up A
        clickSlot(a);
        // Pick up B (places A, picks up B)
        clickSlot(b);
        // Place B into A
        clickSlot(a);
    }

    /**
     * Swaps all items in a container.
     */
    public void swapItems() {
        AbstractContainerMenu menu = holder().menu();
        int totalSlots = getTotalSlots();
        int containerSize = getContainerSize();
        int offset = totalSlots - 27 - 9;

        int swaps = Math.min(totalSlots - containerSize, containerSize);

        boolean swappedItem = false;
        for (int i = 0; i < swaps; i++) {
            int playerSlotIndex = i + offset;

            // Make sure both exist
            if (i >= totalSlots || playerSlotIndex >= totalSlots) {
                continue;
            }

            Slot chestSlot = menu.getSlot(i);
            Slot playerSlot = menu.getSlot(playerSlotIndex);

            // Skip player-chosen excluded slots
            boolean skip = false;
            for (int id : holder().excludedSlots()) {
                if (chestSlot.index == id || playerSlot.index == id) {
                    skip = true;
                    break;
                }
            }
            // Skip locked slots
            if (lockedSlotEvents().isLockedSlot(chestSlot.index) || lockedSlotEvents().isLockedSlot(playerSlot.index)) {
                continue;
            }
            if (skip) {
                continue;
            }

            if (!mutable().isIncludingHotbar && isHotbarSlot(menu.slots.size(), playerSlot.index)) {
                continue;
            }

            ItemStack chestStack = chestSlot.getItem();
            ItemStack playerStack = playerSlot.getItem();

            // Ignore if both slots are empty
            if (chestStack.isEmpty() && playerStack.isEmpty()) {
                continue;
            }

            // A swap would remove the entire stack from copper golem filtered containers, so only move what can be taken
            if (!chestStack.isEmpty() && CopperFilter.isProtectedSlot(chestSlot)) {
                if (playerStack.isEmpty() && CopperFilter.moveAllButOne(menu, chestSlot, List.of(playerSlot))) {
                    swappedItem = true;
                }
                continue;
            }

            sendSwapSlotPacket(playerSlot.index, chestSlot.index);
            swappedItem = true;
        }

        if (swappedItem) {
            playBundleInsertSound();
        } else {
            playButtonInactiveSound();
        }
    }

    /**
     * @return if a container is able to swap items with the player inventory.
     */
    public boolean canSwap() {
        Inventory playerInventory = getLocalPlayer().getInventory();
        return SwapButton.SWAP_COOLDOWN == 0 && (getContainerSize() != 27 || isAnySlotFilled(false, 27, 54))
                && getCursorStack().isEmpty()
                && holder().searchFields().searchText().isEmpty()
                && shouldButtonBeActive(false, null)
                && shouldButtonBeActive(true, playerInventory);
    }

    /**
     * Attempts to swap items.
     */
    public void trySwap() {
        if (SwapButton.SWAP_COOLDOWN == 0 && canSwap()) {
            swapItems();
            SwapButton.resetCooldown();
        } else {
            playButtonInactiveSound();
        }
    }

    /**
     * @return the temporary slots (specifically for bundles).
     */
    private int findTemporaryEmptySlotForBundle(int a, int b, List<Integer> allowedSlots) {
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
     * Only uses storage slots, since placing items into other slots (ex. crafting, armor) has side effects.
     *
     * @return a temporary empty slot for the stack, preferring the player's inventory.
     */
    private int findTemporaryEmptyStorageSlot(ItemStack stack) {
        boolean storageScreen = isContainerScreen() || isShulkerBoxScreen() || isDropperDispenserOrHopperScreen();
        int containerSlot = -1;

        for (Slot slot : holder().menu().slots) {
            if (slot.hasItem()
                    || !slot.mayPlace(stack)
                    || isExcludedSlot(slot.index)
                    || lockedSlotEvents().isLockedSlot(slot.index)) {
                continue;
            }

            if (isPlayerInventorySlot(slot)) {
                // 0-35 is the hotbar and main inventory, anything above is armor and offhand
                if (slot.getContainerSlot() < 36) {
                    return slot.index;
                }
            } else if (storageScreen && containerSlot == -1) {
                containerSlot = slot.index;
            }
        }
        return containerSlot;
    }

    /**
     * @return a temporary empty slot for parking the carried stack.
     */
    private int findTemporaryEmptySlotForCursor() {
        for (Slot slot : holder().menu().slots) {
            if (slot.hasItem()) {
                continue;
            }
            if (isExcludedSlot(slot.index)) {
                continue;
            }
            if (lockedSlots().lockedSlots && lockedSlotEvents().isLockedSlot(slot.index)) {
                continue;
            }
            return slot.index;
        }
        return -1;
    }
}