
package net.dillon.qualityofqueso.util.data;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.option.ContainerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static net.dillon.qualityofqueso.option.ClientOptionInstances.containerData;

/**
 * Stores an item and its original inventory slot.
 */
public record CachedInventorySlot(int slot, JsonElement stack) {

    /**
     * Captures a snapshot of the player's inventory.
     */
    public static void captureSnapshot(LocalPlayer player) {
        if (player.getInventory().isEmpty()) {
            return;
        }

        ContainerData.INSTANCE.update(data ->
                data.cachedInventoryBeforeLastDeath = createList(player)
        );
        ModConstants.DIED = true;
    }

    /**
     * @return if the player's inventory contains all items in the last cached inventory.
     */
    public static boolean cachedListMatchesInventory(LocalPlayer player) {
        return collectionOfCachedSlots(containerData().cachedInventoryBeforeLastDeath)
                .equals(collectionOfCachedSlots(createList(player)));
    }

    /**
     * @return a collection of cached slots.
     */
    private static Map<JsonElement, Long> collectionOfCachedSlots(List<CachedInventorySlot> list) {
        return list.stream()
                .map(CachedInventorySlot::stack)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    }

    /**
     * @return a json op to use to parse items from player inventory.
     */
    private static RegistryOps<JsonElement> getJsonOp(LocalPlayer player) {
        return RegistryOps.create(
                JsonOps.INSTANCE,
                player.level().registryAccess()
        );
    }

    /**
     * @return a serialized json element from an item stack.
     */
    private static JsonElement getSerializedJson(RegistryOps<JsonElement> jsonOp, ItemStack stack) {
        return ItemStack.CODEC
                .encodeStart(jsonOp, stack.copy())
                .result()
                .orElse(null);
    }

    /**
     * Creates a list containing the player's inventory layout.
     */
    private static List<CachedInventorySlot> createList(LocalPlayer player) {
        List<CachedInventorySlot> list = new ArrayList<>();

        var ops = getJsonOp(player);

        for (Slot slot : player.inventoryMenu.slots) {
            ItemStack stack = slot.getItem();

            if (slot.container != player.getInventory() || stack.isEmpty()) {
                continue;
            }

            JsonElement serialized = getSerializedJson(ops, stack);

            if (serialized != null) {
                list.add(new CachedInventorySlot(
                        slot.getContainerSlot(),
                        serialized
                ));
            }
        }

        return list;
    }

    /**
     * @return if {@code other} stack matches the stack in the player's inventory.
     */
    public boolean matches(LocalPlayer player, ItemStack other) {
        if (other.isEmpty()) {
            return false;
        }

        var ops = getJsonOp(player);

        JsonElement otherSerialized = getSerializedJson(ops, other);

        return stack.equals(otherSerialized);
    }
}