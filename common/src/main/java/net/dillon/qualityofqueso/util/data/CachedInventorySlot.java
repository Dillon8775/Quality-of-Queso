package net.dillon.qualityofqueso.util.data;

import com.google.gson.JsonElement;

/**
 * Stores a serialized item and its original inventory slot.
 */
public record CachedInventorySlot(int slot, JsonElement stack) {
}
