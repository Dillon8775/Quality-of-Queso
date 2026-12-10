package net.dillon.qualityofqueso.timer;

import net.dillon.dillonlib.util.TickValue;

import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

/**
 * Stores a stopwatch.
 */
public class Stopwatch extends Timer {
    public static final String ID = "Stopwatch";

    protected Stopwatch(String name, boolean gameTime) {
        super(name, 0, gameTime);
    }

    @Override
    public String formattedDisplay() {
        return new TickValue.TimeFormatter(new TickValue(ticks))
                .includeMilliseconds(client().dingsAndAlarms().msForStopwatches)
                .build()
                + pausedLabel();
    }

    @Override
    public String id() {
        return ID;
    }
}