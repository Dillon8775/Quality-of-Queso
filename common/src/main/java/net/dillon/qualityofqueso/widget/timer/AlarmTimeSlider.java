package net.dillon.qualityofqueso.widget.timer;

import net.dillon.qualityofqueso.timer.Alarm;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;

/**
 * A slider for picking an alarm time, in 5-minute steps.
 */
public class AlarmTimeSlider extends AbstractSliderButton {
    private static final int STEP_MINUTES = 5;
    private static final int MAX_STEP = 24 * 60 / STEP_MINUTES - 1; // 287
    private final IntConsumer onChange;
    private int step;

    public AlarmTimeSlider(int width, int height, int initialStep, IntConsumer onChange) {
        super(0, 0, width, height, Component.empty(), initialStep / (double) MAX_STEP);
        this.step = initialStep;
        this.onChange = onChange;
        updateMessage();
    }

    /**
     * @return the hour for the slider.
     */
    public int hour() {
        int hour = step * STEP_MINUTES / 60 % 12;
        return hour == 0 ? 12 : hour;
    }

    /**
     * @return the minute for the slider.
     */
    public int minute() {
        return step * STEP_MINUTES % 60;
    }

    /**
     * @return the period for the slider.
     */
    public String period() {
        return step * STEP_MINUTES < 12 * 60 ? Alarm.AM : Alarm.PM;
    }

    /**
     * @return the closest step at or before the alarm's time.
     */
    public static int stepOf(Alarm alarm) {
        int hour24 = alarm.hour % 12 + (Alarm.PM.equalsIgnoreCase(alarm.period) ? 12 : 0);
        return (hour24 * 60 + alarm.minute) / STEP_MINUTES;
    }

    @Override
    protected void updateMessage() {
        setMessage(Component.translatable("qualityofqueso.gui.alarm_time",
                String.format("%d:%02d %s", hour(), minute(), period().toUpperCase())));
    }

    @Override
    protected void applyValue() {
        step = (int) Math.round(value * MAX_STEP);
        value = step / (double) MAX_STEP; // Snap to the nearest step
        onChange.accept(step);
    }
}