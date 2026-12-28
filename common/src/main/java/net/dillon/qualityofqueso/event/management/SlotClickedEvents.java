package net.dillon.qualityofqueso.event.management;

import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.mixin.client.accessor.MerchantScreenAccessor;
import net.dillon.qualityofqueso.mixin.client.accessor.RecipeBookComponentAccessor;
import net.dillon.qualityofqueso.sound.BundleInsertFailSoundEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.helper.ManagementHelper.isCraftingScreen;
import static net.dillon.qualityofqueso.helper.ManagementHelper.isInventoryScreen;
import static net.dillon.qualityofqueso.helper.MethodHelper.getRecipeBookComponent;
import static net.dillon.qualityofqueso.helper.MethodHelper.performClickSlot;
import static net.dillon.qualityofqueso.helper.SoundHelper.playButtonInactiveSound;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

/**
 * Handles clicking slots.
 */
public class SlotClickedEvents extends ManagementEvents {
    private static ActiveTradeAllTask activeTradeAllTask;
    private static boolean processingQueuedTradeAllClick;
    private static ActiveBulkCraftTask activeBulkCraftTask;
    private static boolean processingQueuedBulkCraftClick;

    private record ActiveTradeAllTask(int containerId, int selectedTradeIndex, int remainingClicks, int emptyResultTicks) {}
    private record ActiveBulkCraftTask(int containerId, @Nullable RecipeDisplayId recipeId, int remainingClicks, int emptyResultTicks) {}

    public SlotClickedEvents(QuesoScreenHolder screen) {
        super(screen);
    }

    /**
     * All slot clicked events.
     */
    public void handle(Slot slot, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo ci) {
        outOfBoundsClick(slot, buttonNum);
        handleHardLockedSlots(slot, ci);
        preventSwappingLockedOffhand(buttonNum, containerInput, ci);
        tradeAllForSelectedOffer(slotId, containerInput, ci);
        bulkCraftForSelectedRecipe(slotId, containerInput, ci);
    }

    /**
     * Handles clicking out of bounds in a screen.
     */
    private void outOfBoundsClick(Slot slot, int buttonNum) {
        if (client().gui().quickGuiExit && getCursorStack().isEmpty() && buttonNum == 0 && slot == null) {
            holder().screen().onClose();
        }
    }

    /**
     * Hard-locks slots and prevents any interaction on them.
     */
    private void handleHardLockedSlots(Slot slot, CallbackInfo ci) {
        // Skip further injection if hard lock slots are disabled, but continue if always quick move is enabled (they are by default)
        if (slot == null || !client().lockedSlots().lockedSlots || (!client().lockedSlots().hardLockSlots && !client().isConstantQuickMoving())) {
            return;
        }

        // Prevents any interaction on locked slots
        if (lockedSlotEvents().isLockedSlot(slot.index)) {
            ci.cancel();
        }
    }

    /**
     * Prevents the swap item key from swapping out an item in a locked offhand slot.
     */
    private void preventSwappingLockedOffhand(int buttonNum, ContainerInput containerInput, CallbackInfo ci) {
        // Button 40 is the offhand slot, 0-8 are the hotbar keys
        LocalPlayer player = getLocalPlayer();
        if (containerInput == ContainerInput.SWAP && buttonNum == 40
                && player != null
                && LockedSlotEvents.isLockedAndEquipped(player, EquipmentSlot.OFFHAND)
        ) {
            playButtonInactiveSound(BundleInsertFailSoundEvents.SWAP_REJECTED);
            ci.cancel();
        }
    }

    /**
     * Trades with all resources for the selected trade.
     */
    private void tradeAllForSelectedOffer(int slotId, ContainerInput containerInput, CallbackInfo ci) {
        if (processingQueuedTradeAllClick) {
            return;
        }

        if ((!client().management().isBulkTrading || client().display().hideBulkTrade) || !(holder().screen() instanceof MerchantScreen merchantScreen)) {
            return;
        }

        // Result slot in MerchantMenu
        if (slotId != 2) {
            return;
        }

        // Only when player actually tries to take result
        if (containerInput != ContainerInput.PICKUP && containerInput != ContainerInput.QUICK_MOVE) {
            return;
        }

        MerchantMenu merchantMenu = merchantScreen.getMenu();
        int selected = ((MerchantScreenAccessor) merchantScreen).getSelectedTradeIndex();

        // If invalid selection, return out
        if (selected < 0 || selected >= merchantMenu.getOffers().size()) {
            return;
        }

        if (getLocalPlayer() == null || getMinecraft().gameMode == null || !merchantMenu.getSlot(2).hasItem()) {
            return;
        }

        // Cancel the original click and process trade-all via paced client ticks.
        ci.cancel();
        activeTradeAllTask = new ActiveTradeAllTask(merchantMenu.containerId, selected, 256, 0);
    }

    /**
     * Crafts all resources for the selected recipe.
     */
    private void bulkCraftForSelectedRecipe(int slotId, ContainerInput containerInput, CallbackInfo ci) {
        if (processingQueuedBulkCraftClick) {
            return;
        }

        if (!isBulkCraftingEnabled() || !(isCraftingScreen() || isInventoryScreen())) {
            return;
        }

        // Result slot in CraftingMenu
        if (slotId != 0) {
            return;
        }

        // Only when player actually tries to take result
        if (containerInput != ContainerInput.PICKUP && containerInput != ContainerInput.QUICK_MOVE) {
            return;
        }

        AbstractContainerMenu menu = holder().menu();
        if (getLocalPlayer() == null || getMinecraft().gameMode == null || !menu.getSlot(0).hasItem()) {
            return;
        }

        if (!(holder().screen() instanceof AbstractRecipeBookScreen<?> recipeBookScreen)) {
            return;
        }

        RecipeDisplayId recipeId = ((RecipeBookComponentAccessor) getRecipeBookComponent(recipeBookScreen)).getLastRecipe();
        if (recipeId == null) {
            // No selected recipe: preserve vanilla behavior (normal click, shift-click quick move, etc.).
            return;
        }

        // Cancel the original click and process craft-all via paced client ticks.
        ci.cancel();
        startBulkCraftTask(menu.containerId, recipeId);
    }

    /**
     * @return if bulk crafting is enabled.
     */
    public static boolean isBulkCraftingEnabled() {
        return client().management().isBulkCrafting && !client().display().hideBulkCraft;
    }

    /**
     * @return if a recipe is currently being bulk crafted.
     */
    public static boolean isBulkCraftTaskActive() {
        return activeBulkCraftTask != null;
    }

    /**
     * Starts bulk crafting a recipe.
     */
    public static void startBulkCraftTask(int containerId, RecipeDisplayId recipeId) {
        activeBulkCraftTask = new ActiveBulkCraftTask(containerId, recipeId, 256, 0);
    }

    /**
     * Ticks any enabled "trade all" task.
     */
    public static void tickTradeAllTask() {
        Minecraft minecraft = getMinecraft();

        if (activeTradeAllTask == null || minecraft.player == null || minecraft.gameMode == null) {
            return;
        }

        if (!(getScreen() instanceof MerchantScreen merchantScreen)) {
            activeTradeAllTask = null;
            return;
        }

        MerchantMenu merchantMenu = merchantScreen.getMenu();
        if (merchantMenu.containerId != activeTradeAllTask.containerId()) {
            activeTradeAllTask = null;
            return;
        }

        int selected = ((MerchantScreenAccessor) merchantScreen).getSelectedTradeIndex();
        if (selected != activeTradeAllTask.selectedTradeIndex() || selected < 0 || selected >= merchantMenu.getOffers().size()) {
            activeTradeAllTask = null;
            return;
        }

        if (!merchantMenu.getSlot(2).hasItem()) {
            // Ask the server to (re)apply selected offer and refill payment slots from inventory.
            merchantMenu.setSelectionHint(selected);
            if (minecraft.getConnection() != null) {
                minecraft.getConnection().send(new ServerboundSelectTradePacket(selected));
            }

            int emptyResultTicks = activeTradeAllTask.emptyResultTicks() + 1;
            activeTradeAllTask = emptyResultTicks > 10
                    ? null
                    : new ActiveTradeAllTask(activeTradeAllTask.containerId(), activeTradeAllTask.selectedTradeIndex(), activeTradeAllTask.remainingClicks(), emptyResultTicks);
            return;
        }

        processingQueuedTradeAllClick = true;
        try {
             performClickSlot(merchantScreen, 2, 0, ContainerInput.QUICK_MOVE);
        } finally {
            processingQueuedTradeAllClick = false;
        }

        int remainingClicks = activeTradeAllTask.remainingClicks() - 1;
        activeTradeAllTask = remainingClicks > 0
                ? new ActiveTradeAllTask(activeTradeAllTask.containerId(), activeTradeAllTask.selectedTradeIndex(), remainingClicks, 0)
                : null;
    }

    /**
     * Ticks any enabled "bulk craft" task.
     */
    public static void tickBulkCraftTask() {
        Minecraft minecraft = getMinecraft();

        if (activeBulkCraftTask == null || minecraft.player == null || minecraft.gameMode == null) {
            return;
        }

        if (!isCraftingScreen() && !isInventoryScreen()) {
            activeBulkCraftTask = null;
            return;
        }

        if (!(getScreen() instanceof AbstractContainerScreen<?> screen)) {
            activeBulkCraftTask = null;
            return;
        }

        AbstractContainerMenu menu = screen.getMenu();
        if (menu.containerId != activeBulkCraftTask.containerId()) {
            activeBulkCraftTask = null;
            return;
        }

        if (!menu.getSlot(0).hasItem()) {
            if (activeBulkCraftTask.recipeId() != null) {
                minecraft.gameMode.handlePlaceRecipe(menu.containerId, activeBulkCraftTask.recipeId(), true);
            }

            int emptyResultTicks = activeBulkCraftTask.emptyResultTicks() + 1;
            activeBulkCraftTask = emptyResultTicks > 10
                    ? null
                    : new ActiveBulkCraftTask(activeBulkCraftTask.containerId(), activeBulkCraftTask.recipeId(), activeBulkCraftTask.remainingClicks(), emptyResultTicks);
            return;
        }

        processingQueuedBulkCraftClick = true;
        try {
            performClickSlot(screen, 0, 0, ContainerInput.QUICK_MOVE);
        } finally {
            processingQueuedBulkCraftClick = false;
        }

        int remainingClicks = activeBulkCraftTask.remainingClicks() - 1;
        activeBulkCraftTask = remainingClicks > 0
                ? new ActiveBulkCraftTask(activeBulkCraftTask.containerId(), activeBulkCraftTask.recipeId(), remainingClicks, 0)
                : null;
    }
}