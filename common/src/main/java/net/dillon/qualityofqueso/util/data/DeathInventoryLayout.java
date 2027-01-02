package net.dillon.qualityofqueso.util.data;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stores the player's inventory layout from a single death.
 */
public class DeathInventoryLayout {
    public List<CachedInventorySlot> slots = new ArrayList<>();
    public long timestamp = 0L;
    public boolean restored = false;

    // Decoded stacks are only valid for the registries they were decoded with
    private transient Map<Integer, ItemStack> decodedStacks;
    private transient RegistryAccess decodedWith;

    /**
     * Serializes an inventory into a new layout.
     */
    public static DeathInventoryLayout create(Map<Integer, ItemStack> stacks, RegistryAccess registries) {
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registries);
        DeathInventoryLayout layout = new DeathInventoryLayout();
        layout.timestamp = System.currentTimeMillis();

        stacks.forEach((slot, stack) ->
                ItemStack.CODEC.encodeStart(ops, stack)
                        .result()
                        .ifPresent(json -> layout.slots.add(new CachedInventorySlot(slot, json)))
        );

        return layout;
    }

    /**
     * @return the stacks of this layout, mapped to their inventory slot. Items that no longer exist are left out.
     */
    public Map<Integer, ItemStack> stacks(RegistryAccess registries) {
        if (decodedStacks == null || decodedWith != registries) {
            RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registries);
            Map<Integer, ItemStack> decoded = new LinkedHashMap<>();

            for (CachedInventorySlot cached : slots) {
                ItemStack.CODEC.parse(ops, cached.stack())
                        .result()
                        .ifPresent(stack -> decoded.put(cached.slot(), stack));
            }

            decodedStacks = decoded;
            decodedWith = registries;
        }

        return decodedStacks;
    }
}