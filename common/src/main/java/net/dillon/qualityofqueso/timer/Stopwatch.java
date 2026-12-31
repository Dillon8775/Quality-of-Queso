package net.dillon.qualityofqueso.timer;

import net.dillon.dillonlib.util.TickValue;

import static net.dillon.qualityofqueso.option.ClientOptionInstances.dingsAndAlarms;

/**
 * Stores a stopwatch.
 */
public class Stopwatch extends Timer {
    public static final String ID = "Stopwatch";

    protected Stopwatch(String name, boolean gameTime) {
        super(name, 0, gameTime);
    }

    @Override
    public String formattedDisplay(boolean includeGameTime) {
        return new TickValue.TimeFormatter(new TickValue(ticks))
                .includeMilliseconds(dingsAndAlarms().msForStopwatches)
                .build()
                + pausedLabel(includeGameTime);
    }

    @Override
    public String id() {
        return ID;
    }
}