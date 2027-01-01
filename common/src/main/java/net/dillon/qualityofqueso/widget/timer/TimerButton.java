package net.dillon.qualityofqueso.widget.timer;

import net.dillon.dillonlib.client.component.builder.TextBuilder;
import net.dillon.qualityofqueso.screen.CreateOrManageTickerScreen;
import net.dillon.qualityofqueso.timer.Timer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import static net.dillon.dillonlib.task.ClientTasks.getScreen;
import static net.dillon.dillonlib.task.ClientTasks.openScreen;
import static net.dillon.qualityofqueso.helper.ModHelper.quoted;

/**
 * Holds a timer to manage and tick it's actual time.
 */
public class TimerButton extends Button.Plain {
    private final Timer timer;
    
    public TimerButton(Timer timer) {
        super(0, 0, DEFAULT_WIDTH, DEFAULT_HEIGHT, getFormattedDisplay(timer), b -> openScreen(new CreateOrManageTickerScreen<>(getScreen(), timer)), DEFAULT_NARRATION);
        this.setTooltip(Tooltip.create(Component.translatable("qualityofqueso.gui.manage_timer", timer.id().toLowerCase(), quoted(timer.name, true))));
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
        return TextBuilder.create(timer.name)
                .space()
                .text(timer.formattedDisplay(false), ChatFormatting.ITALIC)
                .build();
    }
}