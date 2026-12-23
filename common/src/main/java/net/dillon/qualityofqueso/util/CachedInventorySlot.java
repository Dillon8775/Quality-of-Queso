
package net.dillon.qualityofqueso.util;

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
        ContainerData.INSTANCE.update(data ->
                data.cachedInventoryBeforeLastDeath = createList(player)
        );
        ModConstants.DIED = true;
    }

    /**
     * Creates a list containing the player's inventory layout.
     */
    private static List<CachedInventorySlot> createList(LocalPlayer player) {
        List<CachedInventorySlot> list = new ArrayList<>();

        var ops = RegistryOps.create(
                JsonOps.INSTANCE,
                player.level().registryAccess()
        );

        for (Slot slot : player.inventoryMenu.slots) {
            ItemStack stack = slot.getItem();

            if (slot.container != player.getInventory() || stack.isEmpty()) {
                continue;
            }

            JsonElement serialized = ItemStack.CODEC
                    .encodeStart(ops, stack.copy())
                    .result()
                    .orElse(null);

            if (serialized != null) {
                list.add(new CachedInventorySlot(
                        slot.getContainerSlot(),
                        serialized
                ));
            }
        }

        return list;
    }

    public static boolean cachedListMatchesInventory(LocalPlayer player) {
        return containerData().cachedInventoryBeforeLastDeath.stream()
                .map(CachedInventorySlot::stack)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .equals(createList(player).stream()
                        .map(CachedInventorySlot::stack)
                        .collect(Collectors.groupingBy(Function.identity(), Collectors.counting())));
    }

    public boolean matches(LocalPlayer player, ItemStack other) {
        if (other.isEmpty()) {
            return false;
        }

        var ops = RegistryOps.create(
                JsonOps.INSTANCE,
                player.level().registryAccess()
        );

        JsonElement otherSerialized = ItemStack.CODEC
                .encodeStart(ops, other.copy())
                .result()
                .orElse(null);

        return stack.equals(otherSerialized);
    }
}