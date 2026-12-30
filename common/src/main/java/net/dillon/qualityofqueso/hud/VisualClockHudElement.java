package net.dillon.qualityofqueso.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import static net.dillon.dillonlib.task.ClientTasks.getGuiHeight;
import static net.dillon.qualityofqueso.helper.GuiHelper.drawVisualTimeClock;
import static net.dillon.qualityofqueso.helper.GuiHelper.isPositioningElements;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.visualTime;

/**
 * Holds the {@code Visual Clock} to extract.
 */
public class VisualClockHudElement extends ModHudElement {

    /**
     * Extracts the visual clock.
     */
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        if (!isPositioningElements() && (!visualTime().overrideClientTime || !visualTime().displayVisualClock)) {
            return;
        }

        int clockX = graphics.guiWidth() - 23 + visualTime().visualClockPosition[0];
        int clockY = getGuiHeight(graphics) - 3 + visualTime().visualClockPosition[1];
        drawVisualTimeClock(
                graphics,
                clockX,
                clockY,
                18,
                false
        );
    }
}