package net.dillon.qualityofqueso.mixin.client.screen;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.dillon.qualityofqueso.util.recipe.GhostIngredientFilter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.recipebook.GhostSlots;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

@Mixin(GhostSlots.class)
public class GhostSlotsMixin implements GhostIngredientFilter {
    @Unique
    private static final int AVAILABLE_COLOR = 0x3000FF00; // Same opacity as the vanilla red background (0x30FF0000)

    @Unique
    @Nullable
    private Predicate<ItemStack> ingredientFilter;

    @Unique
    private final Map<Slot, Set<Item>> ghostIngredients = new LinkedHashMap<>(); // All items that each ghost ingredient accepts
    @Unique
    @Nullable
    private Slot ghostResultSlot;
    @Unique
    private final Set<Slot> availableSlots = new HashSet<>(); // The slots that display a green background

    @Override
    public void setIngredientFilter(@Nullable Predicate<ItemStack> filter) {
        this.ingredientFilter = filter;
    }

    /**
     * Replaces the red background with green, if the player has the slot's ingredient. The first two fills are the big result slot and regular slots.
     */
    @WrapOperation(method = "lambda$extractRenderState$0", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V", ordinal = 0),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V", ordinal = 1)
    })
    private void extractCraftableBackground(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color, Operation<Void> original, @Local(argsOnly = true) Slot slot) {
        original.call(graphics, x0, y0, x1, y1, this.availableSlots.contains(slot) ? AVAILABLE_COLOR : color);
    }

    /**
     * Clears all stored ingredients along with the ghost recipe.
     */
    @Inject(method = "clear", at = @At("TAIL"))
    private void clearIngredients(CallbackInfo ci) {
        if (!client().gui().recipeNavigator) {
            return;
        }

        this.ghostIngredients.clear();
        this.ghostResultSlot = null;
        this.availableSlots.clear();
    }

    /**
     * Updates available crafting slots.
     */
    @Override
    public void updateAvailableSlots(List<ItemStack> inventory, boolean craftable, boolean usesFuel) {
        if (!client().gui().recipeNavigator) {
            return;
        }

        this.availableSlots.clear();

        if (craftable && !usesFuel) {
            this.availableSlots.addAll(this.ghostIngredients.keySet());
        } else {
            // Use up each item as it's matched, so that one item doesn't count for multiple slots
            int[] remaining = inventory.stream().mapToInt(ItemStack::getCount).toArray();
            this.ghostIngredients.forEach((slot, items) -> {
                for (int i = 0; i < remaining.length; i++) {
                    if (remaining[i] > 0 && items.contains(inventory.get(i).getItem())) {
                        remaining[i]--;
                        this.availableSlots.add(slot);
                        break;
                    }
                }
            });
        }

        if (craftable && this.ghostResultSlot != null && this.availableSlots.size() == this.ghostIngredients.size()) {
            this.availableSlots.add(this.ghostResultSlot);
        }
    }

    /**
     * Stores all accepted ingredients, and only displays ingredients that match the filter. Falls back to all ingredients if none match (ex. furnace fuel).
     */
    @ModifyExpressionValue(method = "setSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/display/SlotDisplay;resolveForStacks(Lnet/minecraft/util/context/ContextMap;)Ljava/util/List;"))
    private List<ItemStack> filterIngredients(List<ItemStack> original, Slot slot, ContextMap context, SlotDisplay contents, boolean isResult) {
        if (!client().gui().recipeNavigator) {
            return original;
        }

        if (isResult) {
            this.ghostResultSlot = slot;
        } else if (!original.isEmpty()) {
            this.ghostIngredients.put(slot, original.stream().map(ItemStack::getItem).collect(Collectors.toSet()));
        }

        if (this.ingredientFilter == null || isResult) {
            return original;
        }

        List<ItemStack> filtered = original.stream().filter(this.ingredientFilter).toList();
        return filtered.isEmpty() ? original : filtered;
    }
}