package net.dillon.qualityofqueso.hud;

import net.dillon.dillonlib.client.component.builder.TextureBuilder;
import net.dillon.qualityofqueso.container.ContainerSyncer;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Set;

import static net.dillon.dillonlib.task.ClientTasks.getGuiHeight;
import static net.dillon.dillonlib.task.ClientTasks.getGuiWidth;
import static net.dillon.qualityofqueso.helper.GuiHelper.isPositioningElements;
import static net.dillon.qualityofqueso.helper.ModConstants.LOCKED_SLOT_TEXTURE;
import static net.dillon.qualityofqueso.helper.ModHelper.qoqIdentifier;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.hud;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.lockedSlots;

/**
 * Holds {@code Locked Hotbar Slots} to extract.
 */
public class LockedHotbarSlotsHudElement extends ModHudElement {

    /**
     * Extracts the locked hotbar slots.
     */
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        if (!isPositioningElements() && (!lockedSlots().lockedSlots || !lockedSlots().showLock.inHud() || minecraft.player == null)) {
            return;
        }

        Set<Integer> lockedPlayerSlots = ContainerSyncer.getLockedSlots(false);
        boolean positioningElements = isPositioningElements();
        if (!positioningElements && lockedPlayerSlots.isEmpty()) {
            return;
        }

        for (int slot = 0; slot < 9; slot++) {
            if (!lockedPlayerSlots.contains(slot)) {
                if (positioningElements) {
                    this.renderWarningIndicator(graphics, slot, 0, null, hud().otherElementsY);
                }
                continue;
            }

            if (!positioningElements && minecraft.player.getInventory().getItem(slot).isEmpty()) {
                continue;
            }

            TextureBuilder.create(
                    graphics,
                    qoqIdentifier(LOCKED_SLOT_TEXTURE),
                    getGuiWidth(graphics) - 91 + (slot * 20),
                    (getGuiHeight(graphics) + 11) + hud().otherElementsY,
                    10,
                    10
            ).buildAndBlit(true);
        }
    }
}