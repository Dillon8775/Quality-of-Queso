package net.dillon.qualityofqueso.event.mouse;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.dillon.qualityofqueso.container.ContainerSyncer;
import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.event.management.ManagementEvents;
import net.dillon.qualityofqueso.sound.BundleInsertFailSoundEvents;
import net.dillon.qualityofqueso.sound.BundleRemoveOneSoundEvents;
import net.dillon.qualityofqueso.widget.SearchBar;
import net.dillon.qualityofqueso.widget.management.ManagementButton;
import net.dillon.qualityofqueso.widget.management.WidgetLayout;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.helper.ManagementHelper.*;
import static net.dillon.qualityofqueso.helper.ModConstants.MOVE_AMOUNT;
import static net.dillon.qualityofqueso.helper.ModKeyMappingHelper.*;
import static net.dillon.qualityofqueso.helper.SoundHelper.playButtonInactiveSound;
import static net.dillon.qualityofqueso.helper.SoundHelper.playSafeSortSound;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

/**
 * Handles mouse-clicking events.
 */
public class MouseClickedEvents extends ManagementEvents {

    public MouseClickedEvents(QuesoScreenHolder screen) {
        super(screen);
    }

    /**
     * All mouse clicking events.
     */
    public void handle(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        lockContainer(event, cir);
        trySelectingOrLockingSlot(event, cir);
        tryQuickMoveSameItems(event, cir);
        moveHalf(event, cir);
        resetMoveAmount(event, cir);
        quickEquipItem(event, cir);
        handleInventorySearchFieldClicking(event, doubleClick);
        handleButtonInactiveSounds();
    }

    /**
     * Determines if the widget box was clicked on.
     */
    public void handleSearchBar(double mouseX, double mouseY, EditBox searchField, CallbackInfoReturnable<Boolean> cir) {
        SearchBar.hasClickedOnBox(mouseX, mouseY, searchField, cir);
    }

    /**
     * Determines if the widget box was clicked on.
     */
    public void handleWidgetLayout(double mouseX, double mouseY, WidgetLayout widgetLayout, CallbackInfoReturnable<Boolean> cir) {
        WidgetLayout.hasClickedOnBox(mouseX, mouseY, widgetLayout, cir);
    }

    /**
     * Locks a container by middle-clicking.
     */
    private void lockContainer(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        ManagementButton sort = holder().managementButtons().getSort();

        if (isContainerScreen() && event.button() == InputConstants.MOUSE_BUTTON_MIDDLE && sortingEvents().shouldSortButtonBeActive() && buttonHovered(sort)) {
            ContainerSyncer.lockContainer();
            cir.setReturnValue(true);
        }
    }

    /**
     * Attempts to lock or select a slot when clicking.
     */
    private void trySelectingOrLockingSlot(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (isExcludingOrLockingSlots() && hasAttemptedToLockSelectOrDeselect(event)) {
            lockedSlotEvents().selectOrLockSlot(event, cir);
        }
    }

    /**
     * Quickly equips an item.
     */
    private void quickEquipItem(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        SlotWidget hoveredSlotWidget = holder().getHoveredSlotWidget();
        if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT && hoveredSlotWidget != null && quickEquipEvents().isQuicklyEquippable(hoveredSlotWidget.slot().getItem())) {
            quickEquipEvents().quickEquipItem();
            cir.setReturnValue(true);
        }
    }

    /**
     * Refocus fromInventory search field if clicked.
     */
    private void handleInventorySearchFieldClicking(MouseButtonEvent event, boolean doubleClick) {
        if (holder().searchFields().inventory() != null && holder().searchFields().inventory().mouseClicked(event, doubleClick)) {
            holder().searchFields().inventory().setFocused(true);
        }
    }

    /**
     * Handles clicking disabled buttons.
     */
    private void handleButtonInactiveSounds() {
        if (buttonHoveredButInactive(holder().managementButtons().getTransferContainer()) || buttonHoveredButInactive(holder().managementButtons().getTransferInventory())) {
            playButtonInactiveSound(BundleInsertFailSoundEvents.MOVE_REJECTED);
        } else if (buttonHoveredButInactive(holder().managementButtons().getQuickDrop())) {
            playButtonInactiveSound(BundleInsertFailSoundEvents.DROP_REJECTED);
        } else if (buttonHoveredButInactive(holder().managementButtons().getSort())) {
            playButtonInactiveSound(BundleInsertFailSoundEvents.SORT_REJECTED);
        } else if (buttonHoveredButInactive(holder().managementButtons().getSwap())) {
            playButtonInactiveSound(BundleInsertFailSoundEvents.SWAP_REJECTED);
        }
    }

    /**
     * Moves half of a stack out.
     */
    private void moveHalf(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!client().management().halfMoving || !hasShiftDown() || event.button() != InputConstants.MOUSE_BUTTON_RIGHT || MOVE_AMOUNT != 1) {
            return;
        }

        SlotWidget hoveredSlotWidget = holder().getHoveredSlotWidget();
        if (!hoveredSlotHasItem(hoveredSlotWidget)) {
            return;
        }

        Slot hoveredSlot = hoveredSlotWidget.slot();
        boolean fromInventory = isPlayerInventorySlot(hoveredSlot);

        if (transferEvents().moveHalfFromSourceSlot(hoveredSlot, !fromInventory)) {
            playSafeSortSound(BundleRemoveOneSoundEvents.ITEMS_MOVED);
            extractingEvents().setNextCursor(CursorTypes.RESIZE_NS);
            cir.setReturnValue(true);
        }
    }

    /**
     * Resets the move count to 1.
     */
    private void resetMoveAmount(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!client().management().scrollMoving || event.button() != InputConstants.MOUSE_BUTTON_RIGHT) {
            return;
        }

        boolean dropOnlyOne = hasDropOnlyOneItemModifierDown();
        boolean hasSingleModifierDown = canScrollMoveAndHasScrollModifierDown();

        if (
                ((
                        (dropOnlyOne || hasSingleModifierDown)
                                && hoveredSlotHasItem(holder().getHoveredSlotWidget())
                ))
                        || buttonHoveredAndActive(holder().managementButtons().getTransferInventory())
                        || buttonHoveredAndActive(holder().managementButtons().getTransferContainer())
                        || buttonHoveredAndActive(holder().managementButtons().getQuickDrop())
        ) {
            MOVE_AMOUNT = 1;
            cir.setReturnValue(true);
        }
    }

    /**
     * @return the current count in a slot.
     */
    private int getSlotCount(Slot slot) {
        return slot.getItem().getCount();
    }

    /**
     * Attempts to quick move any similar items related to the cursor/hovered stack.
     */
    private void tryQuickMoveSameItems(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!(isContainerScreen() || isDropperDispenserOrHopperScreen()) || !event.hasControlDown() || event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return;
        }

        // Get common variables
        AbstractContainerMenu menu = holder().menu();

        // Ensure hovered slot isn't null
        SlotWidget hoveredSlotWidget = holder().getHoveredSlotWidget();
        if (hoveredSlotWidget == null) {
            return;
        }

        // Get slot
        Slot hoveredSlot = hoveredSlotWidget.slot();

        // Ctrl-clicking while holding something on the cursor does nothing
        if (!getCursorStack().isEmpty()) {
            return;
        }

        ItemStack hoveredStack = hoveredSlot.getItem();
        if (hoveredStack.isEmpty()) {
            return;
        }

        // true = inventory -> container
        // false = container -> inventory
        boolean fromInventory = isPlayerInventorySlot(hoveredSlot);
        Item targetItem = hoveredStack.getItem();

        // Track if any item was moved
        boolean moved = false;

        for (int i = 0; i < getTotalSlots(); i++) {
            Slot slot = menu.getSlot(i);
            ItemStack stack = slot.getItem();

            // Ensure we aren't moving empty or duplicate stacks
            if (stack.isEmpty() || !stack.is(targetItem)) {
                continue;
            }

            // Only move items from the same side as the hovered slot
            if (isPlayerInventorySlot(slot) != fromInventory) {
                continue;
            }

            // Move items, as long as its not locked
            if (!lockedSlotEvents().isLockedSlot(slot.index)) {
                int slotCount = getSlotCount(slot);
                getMinecraft().gameMode.handleContainerInput(
                        menu.containerId,
                        slot.index,
                        0,
                        ContainerInput.QUICK_MOVE,
                        getLocalPlayer()
                );

                // Item was moved if slot count is different
                if (slotCount != getSlotCount(slot)) {
                    moved = true;
                }
            }
        }

        // Set cursor when scrolled
        extractingEvents().setNextCursor(CursorTypes.RESIZE_NS);

        // Play sound if moved
        if (moved) {
            playSafeSortSound(BundleRemoveOneSoundEvents.ITEMS_MOVED);
        }

        // Return true for mouse clicked
        cir.setReturnValue(true);
    }
}