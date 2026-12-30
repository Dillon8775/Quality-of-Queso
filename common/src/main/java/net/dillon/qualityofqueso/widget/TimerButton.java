package net.dillon.qualityofqueso.widget;

import net.dillon.qualityofqueso.timer.Timer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/**
 * Holds a timer to manage and tick it's actual time.
 */
public class TimerButton extends Button.Plain {
    private final Timer timer;
    
    public TimerButton(Timer timer) {
        super(0, 0, DEFAULT_WIDTH, DEFAULT_HEIGHT, getFormattedDisplay(timer), b -> {}, DEFAULT_NARRATION);
        this.timer = timer;
    }

    /**
     * Updates the button's message so the timer stays up to date.
     */
    public void tick() {
        this.setMessage(getFormattedDisplay(timer));
    }

    /**
     * @return the formatted display for the button.
     */
    private static Component getFormattedDisplay(Timer timer) {
        Component formatted = Component.literal(" " + timer.formattedDisplay()).withStyle(ChatFormatting.ITALIC);
        return Component.literal(timer.name).copy().append(formatted);
    }
}