package net.dillon.qualityofqueso.event.screen;

import net.dillon.qualityofqueso.container.ContainerSyncer;
import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.event.management.ManagementEvents;
import net.dillon.qualityofqueso.helper.MethodHelper;
import net.dillon.qualityofqueso.option.custom.management.stored.FilteringMode;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;

import java.util.HashSet;

import static net.dillon.qualityofqueso.helper.ManagementHelper.isContainerScreen;
import static net.dillon.qualityofqueso.helper.ManagementHelper.isInventoryScreen;
import static net.dillon.qualityofqueso.helper.MethodHelper.getRecipeBookComponent;
import static net.dillon.qualityofqueso.helper.ModConstants.*;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.updateClient;

/**
 * Handles closing of screens.
 */
public class ScreenClosedEvents extends ManagementEvents {

    public ScreenClosedEvents(QuesoScreenHolder screen) {
        super(screen);
    }

    /**
     * All screen closed events.
     */
    public void handle() {
        putExcludedSlots();
        pinQuery();
        finalizeClose();
        autoCloseRecipeBook();
        handleTrackedContainers();
    }

    /**
     * Adds excluded slots to store when closing the screen.
     */
    private void putExcludedSlots() {
        if (SAVING_EXCLUDED_SLOTS) {
            SAVED_EXCLUDED_SLOTS.put(getTotalSlots(), new HashSet<>(holder().excludedSlots()));
        }
    }

    /**
     * Pins queries for search fields.
     */
    private void pinQuery() {
        if (!client().mutable().pinnedQuery) {
            return;
        }

        EditBox inventorySearchField = holder().searchFields().inventory();
        EditBox containerSearchField = holder().searchFields().container();

        if (isInventoryScreen() && inventorySearchField != null) {
            updateClient(client -> client.mutable().pinnedText = holder().searchFields().inventory().getValue());
        } else if (isContainerScreen() && containerSearchField != null) {
            updateClient(client -> client.mutable().pinnedText = holder().searchFields().container().getValue());
        }
    }

    /**
     * Disables certain features, like craft all and trade all.
     */
    private void finalizeClose() {
        extractingEvents().setNextCursor(null);

        INTERACTED_WITH_MINECART_CONTAINER = false;

        if (!client().display().safeBulk) {
            return;
        }

        updateClient(client -> {
            client.mutable().isBulkCrafting = false;
            client.mutable().isBulkTrading = false;
        });
    }

    /**
     * Automatically closes the recipe book when closing a screen.
     */
    private void autoCloseRecipeBook() {
        if (client().gui().autoCloseRecipeBook
                && holder().screen() instanceof AbstractRecipeBookScreen<?> recipeBookScreen
                && getRecipeBookComponent(recipeBookScreen).isVisible()) {
            getRecipeBookComponent(recipeBookScreen).toggleVisibility();
            MethodHelper.refreshWidgets(holder().screen());
        }
    }

    /**
     * Handles tracked containers when closing a screen.
     */
    private void handleTrackedContainers() {
        if (holder().getDisableFilteringOnClose()) {
            updateClient(client -> {
                client.mutable().cachedFilteringMode = FilteringMode.NONE;
            });
        }

        if (isContainerScreen()) {
            if (ContainerSyncer.OPENING_PLACEHOLDER_SCREEN) {
                ContainerSyncer.OPENING_PLACEHOLDER_SCREEN = false;
                return;
            }
            ContainerSyncer.clearActiveContainer();
            ContainerSyncer.IS_TRACKED_CONTAINER = false;
            if (!client().sorting().useGlobalSortingMode) {
                client().sorting().currentSortingMode = GLOBAL_SORTING_MODE;
            }
        }
    }
}