package net.dillon.qualityofqueso.util.data;

import net.dillon.qualityofqueso.option.ContainerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.BiPredicate;

import static net.dillon.qualityofqueso.container.ContainerSyncer.worldKey;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.containerData;

/**
 * Keeps the inventory layouts of the player's last few deaths, and finds the one that fits their current inventory.
 */
public final class DeathLayoutHistory {
    private static final int MAX_LAYOUTS = 5;
    /// Dying again within this time, while carrying recovered items, counts as part of the same death
    private static final long RETRIEVAL_WINDOW_MILLIS = 10 * 60 * 1000L;

    private static final List<BiPredicate<ItemStack, ItemStack>> MATCH_TIERS = List.of(
            ItemStack::isSameItemSameComponents,
            DeathLayoutHistory::isSameIgnoringDurability,
            ItemStack::isSameItem
    );

    // The button asks for the best layout every frame, so the last answer is reused until something changes
    private static Map<Integer, ItemStack> lastInventory;
    private static List<DeathInventoryLayout> lastHistory;
    private static boolean lastIncludedRestored;
    private static Match lastMatch;

    /**
     * A layout that fits the player's current inventory.
     *
     * @param targets the slots of the layout, in the same order as {@link LayoutMatcher.Result#sources()}.
     */
    public record Match(DeathInventoryLayout layout, List<Integer> targets, LayoutMatcher.Result result) {
    }

    /**
     * Saves the player's inventory layout upon death.
     */
    public static void capture(LocalPlayer player) {
        Map<Integer, ItemStack> inventory = readInventory(player);
        if (inventory.isEmpty()) {
            return;
        }

        RegistryAccess registries = player.level().registryAccess();
        List<DeathInventoryLayout> history = containerData().deathInventoryLayouts.computeIfAbsent(worldKey(), key -> new ArrayList<>());
        DeathInventoryLayout original = findLayoutBeingRetrieved(history, inventory, registries);

        if (original != null) {
            original.timestamp = System.currentTimeMillis();
        } else {
            DeathInventoryLayout layout = DeathInventoryLayout.create(inventory, registries);
            history.add(layout);

            // Drop used layouts first, then the smallest ones, so junk deaths can't push out a real inventory
            while (history.size() > MAX_LAYOUTS) {
                history.stream()
                        .filter(other -> other != layout)
                        .min(Comparator.comparing((DeathInventoryLayout other) -> !other.restored)
                                .thenComparingInt(other -> other.slots.size())
                                .thenComparingLong(other -> other.timestamp))
                        .ifPresent(history::remove);
            }
        }

        saveAndInvalidate();
    }

    /**
     * @return the layout with the most stacks in the player's inventory, or {@code null} if none are at least half recovered.
     */
    public static @Nullable Match findBest(LocalPlayer player, boolean includeRestored) {
        List<DeathInventoryLayout> history = containerData().deathInventoryLayouts.get(worldKey());
        if (history == null || history.isEmpty()) {
            return null;
        }

        if (history == lastHistory && includeRestored == lastIncludedRestored && isInventoryUnchanged(player)) {
            return lastMatch;
        }

        Map<Integer, ItemStack> inventory = readInventory(player);

        lastMatch = findRecovered(history, inventory, player.level().registryAccess()).stream()
                .filter(match -> includeRestored || !match.layout().restored)
                .max(Comparator.comparingInt((Match match) -> match.result().matched())
                        .thenComparingInt(match -> match.result().precise())
                        .thenComparingLong(match -> match.layout().timestamp))
                .orElse(null);
        lastHistory = history;
        lastIncludedRestored = includeRestored;
        lastInventory = inventory;

        return lastMatch;
    }

    /**
     * Marks every recovered layout as used. This includes smaller ones, otherwise they would bring the button right back.
     */
    public static void markRecoveredAsRestored(LocalPlayer player) {
        List<DeathInventoryLayout> history = containerData().deathInventoryLayouts.get(worldKey());
        if (history == null) {
            return;
        }

        findRecovered(history, readInventory(player), player.level().registryAccess())
                .forEach(match -> match.layout().restored = true);
        saveAndInvalidate();
    }

    /**
     * @return all layouts of which at least half of the stacks are in the inventory.
     */
    private static List<Match> findRecovered(List<DeathInventoryLayout> history, Map<Integer, ItemStack> inventory, RegistryAccess registries) {
        List<Match> recovered = new ArrayList<>();

        for (DeathInventoryLayout layout : history) {
            Map<Integer, ItemStack> stacks = layout.stacks(registries);
            LayoutMatcher.Result result = match(stacks, inventory);

            if (result.matched() > 0 && result.matched() * 2 >= stacks.size()) {
                recovered.add(new Match(layout, List.copyOf(stacks.keySet()), result));
            }
        }

        return recovered;
    }

    /**
     * @return the recent layout that most of this inventory was recovered from, if the player died again while retrieving it.
     */
    private static @Nullable DeathInventoryLayout findLayoutBeingRetrieved(List<DeathInventoryLayout> history, Map<Integer, ItemStack> inventory, RegistryAccess registries) {
        long now = System.currentTimeMillis();
        DeathInventoryLayout best = null;
        int bestMatched = 0;

        for (DeathInventoryLayout layout : history) {
            if (layout.restored || now - layout.timestamp > RETRIEVAL_WINDOW_MILLIS) {
                continue;
            }

            int matched = match(inventory, layout.stacks(registries)).matched();
            if (matched * 2 > inventory.size() && matched > bestMatched) {
                best = layout;
                bestMatched = matched;
            }
        }

        return best;
    }

    private static LayoutMatcher.Result match(Map<Integer, ItemStack> wanted, Map<Integer, ItemStack> current) {
        return LayoutMatcher.match(wanted, current, MATCH_TIERS, (a, b) -> a.getCount() == b.getCount());
    }

    private static boolean isSameIgnoringDurability(ItemStack a, ItemStack b) {
        if (!ItemStack.isSameItem(a, b) || !a.isDamageableItem() || !b.isDamageableItem()) {
            return false;
        }

        ItemStack undamagedA = a.copy();
        ItemStack undamagedB = b.copy();
        undamagedA.remove(DataComponents.DAMAGE);
        undamagedB.remove(DataComponents.DAMAGE);
        return ItemStack.isSameItemSameComponents(undamagedA, undamagedB);
    }

    /**
     * @return copies of all stacks in the player's inventory, including armor and offhand, mapped to their inventory slot.
     */
    private static Map<Integer, ItemStack> readInventory(LocalPlayer player) {
        Map<Integer, ItemStack> stacks = new LinkedHashMap<>();

        for (int slot = 0; slot <= Inventory.SLOT_OFFHAND; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.isEmpty()) {
                stacks.put(slot, stack.copy());
            }
        }

        return stacks;
    }

    private static boolean isInventoryUnchanged(LocalPlayer player) {
        for (int slot = 0; slot <= Inventory.SLOT_OFFHAND; slot++) {
            if (!ItemStack.matches(player.getInventory().getItem(slot), lastInventory.getOrDefault(slot, ItemStack.EMPTY))) {
                return false;
            }
        }

        return true;
    }

    private static void saveAndInvalidate() {
        ContainerData.INSTANCE.save();
        lastHistory = null;
        lastMatch = null;
    }
}