package net.dillon.qualityofqueso.event.screen;

import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.event.management.ManagementEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import static net.dillon.qualityofqueso.helper.ModConstants.PENDING_CURSOR_SWAP;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

/**
 * Handles ticking in a {@link AbstractContainerScreen}.
 */
public class ScreenTickEvents extends ManagementEvents {

    public ScreenTickEvents(QuesoScreenHolder screen) {
        super(screen);
    }

    /**
     * Handles all screen ticking events.
     */
    public void handle() {
        if (extractingEvents().isTemporaryCursorNull() && client().gui().enhancedCursor && PENDING_CURSOR_SWAP > 0) {
            PENDING_CURSOR_SWAP--;
        }
    }
}