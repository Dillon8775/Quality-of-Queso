package net.dillon.qualityofqueso.timer;

import net.dillon.dillonlib.util.TickValue;

import java.util.Set;

/**
 * Stores a timer.
 */
public class Timer {
    public static final String ID = "Timer";
    public static final String UNIT_SECONDS = "seconds";
    public static final String UNIT_MINUTES = "minutes";
    public static final String UNIT_HOURS = "hours";
    public static final String UNIT_DAYS = "days";
    public static final Set<String> UNITS = Set.of(UNIT_SECONDS, UNIT_MINUTES, UNIT_DAYS, UNIT_HOURS);
    public static final String GAME_TIME = "game_time";
    public static final String REAL_TIME = "real_time";

    public String name;
    public final boolean gameTime;
    public final int initialTicks;
    public int ticks;
    public boolean pausedManually, pausedFromGame, finished;

    protected Timer(String name, int duration, boolean gameTime) {
        this.name = name;
        this.ticks = duration;
        this.initialTicks = duration;
        this.gameTime = gameTime;
    }

    /**
     * @return if the timer should be labeled as paused.
     */
    public boolean isPaused() {
        return pausedManually || pausedFromGame;
    }

    /**
     * @return the formatted value to display for the timer.
     */
    public String formattedDisplay() {
        if (ticks == 0) {
            return "Finished!";
        }

        return formattedFromTick() + pausedLabel();
    }

    /**
     * @return the formatted value from the timer's tick value.
     */
    public final String formattedFromTick() {
        return new TickValue(ticks).formattedFromTick();
    }

    /**
     * @return the pause label.
     */
    protected final String pausedLabel() {
        return isPaused() ? " (paused)" : "";
    }

    /**
     * @return the id for this timer.
     */
    public String id() {
        return ID;
    }
}