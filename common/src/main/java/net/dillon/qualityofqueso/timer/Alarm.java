package net.dillon.qualityofqueso.timer;

/**
 * Stores an alarm.
 */
public class Alarm extends Timer {
    public static final String ID = "Alarm";
    public static final String AM = "am";
    public static final String PM = "pm";
    public int hour;
    public  int minute;
    public String period;
    
    protected Alarm(String name, int hour, int minute, String period, int duration) {
        super(name, duration, false);
        this.hour = hour;
        this.minute = minute;
        this.period = period;
    }

    /**
     * Changes the time this alarm rings at.
     */
    public void setTime(int hour, int minute, String period) {
        this.ticks = Timers.ticksUntil(hour, minute, period);
        this.hour = hour;
        this.minute = minute;
        this.period = period;
        this.finished = false;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String formattedDisplay(boolean includeGameTime) {
        if (ticks == 0) {
            return "Finished!";
        }

        return hour + ":" + String.format("%02d", minute) + period;
    }
}