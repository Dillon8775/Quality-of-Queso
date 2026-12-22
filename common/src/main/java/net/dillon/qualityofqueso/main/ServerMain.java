package net.dillon.qualityofqueso.main;

import net.dillon.qualityofqueso.helper.ModConstants;

/**
 * The dedicated server-side entrypoint for Quality of Queso.
 */
public class ServerMain {
    private static final String MESSAGE = "Quality of Queso features, including item frame searching, locking inventories and locked slots inside shulker boxes are now available for all players connecting to this server!";

    /**
     * Initializes the server for the mod.
     */
    public static void sInitialize() {
        sendSuccessMessageForDedicatedServerFeatures();
    }

    /**
     * Sends the server initialization success message.
     */
    private static void sendSuccessMessageForDedicatedServerFeatures() {
        ModConstants.LOGGER.info(MESSAGE);
    }
}