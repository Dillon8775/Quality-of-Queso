package net.dillon.qualityofqueso.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import static net.dillon.qualityofqueso.helper.GuiHelper.getItemHealthPercentage;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.hud;

/**
 * Extracts items with low durability.
 */
public class LowItemHealthHudElement extends ModHudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        for (int i = 0; i < minecraft.player.getInventory().getContainerSize() - 34; i++) {
            ItemStack item = minecraft.player.getInventory().getItem(i);
            if (getItemHealthPercentage(item) < 0.11F) {
                renderWarningIndicator(graphics, i, 0, null, hud().otherElementsY);
            }
        }

        ItemStack offHandItem = minecraft.player.getOffhandItem();
        if (!offHandItem.isEmpty()) {
            if (hud().coloredHighlighting && getItemHealthPercentage(offHandItem) < 0.41F) {
                renderHighlightedSlot(graphics, EquipmentSlot.OFFHAND, false, 0, 1.0F);
            }
            if (hud().warningIndicators && getItemHealthPercentage(offHandItem) < 0.11F) {
                renderWarningIndicator(graphics, 0, 0, EquipmentSlot.OFFHAND, hud().otherElementsY);
            }
        }
    }
}