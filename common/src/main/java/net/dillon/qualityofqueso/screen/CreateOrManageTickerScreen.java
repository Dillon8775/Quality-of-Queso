package net.dillon.qualityofqueso.screen;

import net.dillon.dillonlib.client.component.builder.DoneButtonBuilder;
import net.dillon.dillonlib.client.component.builder.GridBuilder;
import net.dillon.dillonlib.client.component.widget.EnumDropdownBox;
import net.dillon.dillonlib.client.component.widget.ValidatedEditBox;
import net.dillon.dillonlib.client.screen.DillonLibScreen;
import net.dillon.dillonlib.command.feedback.EmptyCommandFeedback;
import net.dillon.dillonlib.widespread.DillonsTexts;
import net.dillon.dillonlib.widespread.DillonsWidgets;
import net.dillon.qualityofqueso.timer.Alarm;
import net.dillon.qualityofqueso.timer.Stopwatch;
import net.dillon.qualityofqueso.timer.Timer;
import net.dillon.qualityofqueso.timer.Timers;
import net.dillon.qualityofqueso.widget.timer.AlarmTimeSlider;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

import static net.dillon.dillonlib.client.component.builder.GridBuilder.createRow;
import static net.dillon.dillonlib.widespread.DillonsTexts.createHintText;
import static net.dillon.dillonlib.widespread.DillonsWidgets.createMultiLineText;
import static net.dillon.dillonlib.widespread.DillonsWidgets.finalizeHeaderAndFooter;
import static net.dillon.qualityofqueso.helper.ModConstants.*;
import static net.dillon.qualityofqueso.timer.Timers.isAlarm;
import static net.dillon.qualityofqueso.timer.Timers.isStopwatch;

/**
 * A screen for creating or managing a new ticker.
 */
public class CreateOrManageTickerScreen<T extends Timer> extends DillonLibScreen {
    private final @Nullable T ticker;
    private final TimerManager timerManager;
    private ValidatedEditBox nameBox, durationBox;
    private Checkbox gameTimeCheckbox;
    private EnumDropdownBox<TimerUnit> unitBox;
    private TimerUnit unit = TimerUnit.MINUTES;
    private AlarmTimeSlider alarmTimeSlider;
    private int alarmStep = 144;
    private MultiLineTextWidget formattedDisplay;

    /**
     * Enters the screen to {@code manage} a timer.
     */
    public CreateOrManageTickerScreen(Screen lastScreen, @NonNull T timer) {
        this(lastScreen, TimerManager.getTimerManager(timer), timer);
    }

    /**
     * {@code Creates} a new timer.
     */
    public CreateOrManageTickerScreen(Screen lastScreen, TimerManager timerManager) {
        this(lastScreen, timerManager, null);
    }

    /**
     * Basic constructor to hold parameters.
     */
    private CreateOrManageTickerScreen(Screen lastScreen, TimerManager timerManager, @Nullable T timer) {
        super(lastScreen, timerManager.title(timer));
        this.ticker = timer;
        this.timerManager = timerManager;

        if (timer instanceof Alarm alarm) {
            this.alarmStep = AlarmTimeSlider.stepOf(alarm);
        }
    }

    /**
     * @return the formatted display for the ticker.
     */
    private Component getFormattedDisplay() {
        return Component.literal(ticker.formattedDisplay(false));
    }

    /**
     * @return the pause label text.
     */
    private Component getPauseLabel() {
        return Component.translatable(!creating() && ticker.pausedManually
                ? "dillonlib.unpause"
                : "dillonlib.pause");
    }

    /**
     * @return if user is creating a new timer.
     */
    private boolean creating() {
        return ticker == null;
    }

    /**
     * @return if a ticker doesn't exist.
     */
    private boolean tickerDoesntExist() {
        return nameBox != null && !Timers.contains(nameBox.getValue(), timerManager.getList());
    }

    /**
     * @return the alarm time slider.
     */
    private AlarmTimeSlider alarmTimeSlider() {
        return new AlarmTimeSlider(150, 20, alarmStep, value -> alarmStep = value);
    }

    /**
     * @return the unit box.
     */
    private EnumDropdownBox<TimerUnit> unitBox() {
        return new EnumDropdownBox<>(85, 20, unit, value -> unit = value);
    }

    /**
     * @return the name box.
     */
    private ValidatedEditBox nameBox() {
        ValidatedEditBox nameBox = new ValidatedEditBox(Component::empty) {
            private boolean validName() {
                return !creating() || tickerDoesntExist();
            }

            @Override
            public Component invalidedTooltip() {
                return !tickerDoesntExist()
                        ? Component.translatable("qualityofqueso.timer.already_exists", timerManager.getId())
                        : Component.translatable("qualityofqueso.gui.invalid_timer_name");
            }

            @Override
            public void validator(String newText) {
                if (!onlyLetters(newText) || !validName()) {
                    invalidate();
                } else {
                    validate();
                }
            }

            @Override
            public boolean isValidInput() {
                return super.isValidInput() && (!creating() || tickerDoesntExist());
            }
        };

        nameBox.setWidth(defaultButtonWidth());
        nameBox.setMaxLength(defaultButtonWidth());
        nameBox.setHint(createHintText(Component.translatable("qualityofqueso.gui.enter_timer_name")));

        if (!creating()) {
            nameBox.setValue(ticker.name);
        }

        return nameBox;
    }

    /**
     * @return the duration box.
     */
    private ValidatedEditBox durationBox() {
        ValidatedEditBox durationBox = new ValidatedEditBox(Component::empty) {
            @Override
            public Component invalidedTooltip() {
                return Component.translatable("qualityofqueso.gui.invalid_duration");
            }

            @Override
            public void validator(String newText) {
                if (newText.isEmpty() || newText.length() > 3 || !onlyNumbers(newText, false)) {
                    invalidate();
                    return;
                }
                int value = Integer.parseInt(newText);
                if (value < 1) {
                    invalidate();
                } else {
                    validate();
                }
            }
        };

        durationBox.setWidth(85);
        durationBox.setMaxLength(defaultButtonWidth());
        durationBox.setHint(createHintText(Component.translatable("qualityofqueso.gui.enter_duration")));
        return durationBox;
    }

    /**
     * @return the game time check box.
     */
    private Checkbox gameTimeBox() {
        return createWidget(
                Checkbox.builder(DillonsTexts.BLANK, getFont())
                        .onValueChange((checkbox, value) -> {
                            if (!creating()) {
                                ticker.gameTime = value;
                                ticker.pausedFromGame = value;
                            }
                        })
                        .maxWidth(20)
                        .selected(ticker != null && ticker.gameTime)
                        .build(),
                isActive -> Component.translatable("qualityofqueso.gui.game_time")
        );
    }

    /**
     * @return the restart button.
     */
    private AbstractWidget restartButton() {
        return createWidget(
                Button.builder(Component.translatable("dillonlib.restart"), b -> Timers.restartTicker(EmptyCommandFeedback.INSTANCE, ticker.name, timerManager.getList(), ticker.id())).width(defaultButtonWidth()).build()
        );
    }

    /**
     * @return the dismiss button.
     */
    private AbstractWidget dismissButton() {
        return createWidget(
                Button.builder(Component.translatable("dillonlib.dismiss"), b -> {
                    Timers.dismissTicker(EmptyCommandFeedback.INSTANCE, ticker.name, timerManager.getList(), ticker.id(), true);
                    this.onClose();
                }).width(150).build()
        );
    }

    /**
     * @return the pause button.
     */
    private AbstractWidget pauseButton() {
        return createWidget(
                Button.builder(getPauseLabel(), button -> {
                    Timers.pauseTicker(EmptyCommandFeedback.INSTANCE, ticker.name, timerManager.getList(), ticker.id());
                    button.setMessage(getPauseLabel());
                }).width(defaultButtonWidth()).build(),
                isActive -> {
                    if (creating()) {
                        return Component.empty();
                    } else if (ticker.pausedFromGame) {
                        return Component.translatable("qualityofqueso.gui.game_paused");
                    }

                    return Component.empty();
                }
        );
    }

    /**
     * @return the create button.
     */
    private AbstractWidget createButton() {
        return createWidget(
                Button.builder(Component.translatable("qualityofqueso.gui.create"), b -> {
                    String isGameTime = gameTimeCheckbox.selected() ? Timer.GAME_TIME : Timer.REAL_TIME;

                    switch (timerManager) {
                        case ALARM -> {
                            Alarm alarm = Timers.createAlarm(nameBox.getValue(), alarmTimeSlider.hour(), alarmTimeSlider.minute(), alarmTimeSlider.period());
                            Timers.createTicker(EmptyCommandFeedback.INSTANCE, alarm.name, ALARMS, alarm);
                        }
                        case STOPWATCH -> {
                            Stopwatch stopwatch = Timers.createStopwatch(nameBox.getValue(), isGameTime);
                            Timers.createTicker(EmptyCommandFeedback.INSTANCE, stopwatch.name, STOPWATCHES, stopwatch);
                        }
                        default -> {
                            Timer timer = Timers.createTimerFromScratch(nameBox.getValue(), Integer.parseInt(durationBox.getValue()), unitBox.getValue().name, isGameTime);
                            Timers.createTicker(EmptyCommandFeedback.INSTANCE, timer.name, TIMERS, timer);
                        }
                    }

                    this.onClose();
                }).width(defaultButtonWidth()).build(),
                () -> nameBox.isValidInput()
                        && (timerManager != TimerManager.TIMER || durationBox.isValidInput())
        );
    }

    @Override
    protected int defaultButtonWidth() {
        return 100;
    }

    @Override
    public void tick() {
        super.tick();
        if (formattedDisplay != null) {
            formattedDisplay.setMessage(getFormattedDisplay());
            formattedDisplay.setX((this.width - formattedDisplay.getWidth()) / 2);
        }
    }

    @Override
    public void onClose() {
        if (!creating()) {
            ticker.name = nameBox.getValue();
            if (ticker instanceof Alarm alarm && alarmStep != AlarmTimeSlider.stepOf(alarm)) {
                if (alarm.finished) {
                    ALARM_TRIGGERED = false;
                }
                alarm.setTime(alarmTimeSlider.hour(), alarmTimeSlider.minute(), alarmTimeSlider.period());
            } else {
                ticker.gameTime = gameTimeCheckbox.selected();
            }
        }

        if (getLastScreen() instanceof ManageTickersScreen manageTickersScreen) {
            manageTickersScreen.refreshTickers();
        }

        super.onClose();
    }

    @Override
    public void widgets() {
        // All
        nameBox = nameBox();

        // Timers and stopwatches only
        gameTimeCheckbox = gameTimeBox();

        // Timers only
        durationBox = durationBox();
        unitBox = unitBox();

        // Alarms only
        alarmTimeSlider = alarmTimeSlider();

        GridBuilder builder = GridBuilder.create(this)
                .setRowSpacing(12);

        builder.fillRow(
                createMultiLineText(title),
                builder.alignHorizontallyCenter().paddingBottom(8)
        );

        LinearLayout info = createRow();
        info.addChild(nameBox);
        if (!timerManager.alarm()) {
            info.addChild(gameTimeCheckbox);
        }
        builder.fillRowAndCenter(info);

        LinearLayout params = createRow();
        if (timerManager.alarm()) {
            params.addChild(alarmTimeSlider);
            builder.fillRowAndCenter(params);
        }

        if (creating()) {
            if (timerManager.timer()) {
                params.addChild(durationBox);
                params.addChild(unitBox);
                builder.fillRowAndCenter(params);
            }
        } else {
            if (!timerManager.alarm()) {
                formattedDisplay = createMultiLineText(getFormattedDisplay());
                builder.fillRowAndCenter(formattedDisplay);
                LinearLayout controls = createRow();
                controls.addChild(pauseButton());
                controls.addChild(restartButton());
                builder.fillRowAndCenter(controls);
            }
            builder.fillRowAndCenter(dismissButton());
        }

        LinearLayout footer = createRow();
        if (creating()) {
            footer.addChild(createButton());
            footer.addChild(
                    DoneButtonBuilder.builder(this)
                            .text(Component.translatable("dillonlib.cancel"))
                            .width(defaultButtonWidth())
                            .build()
            );
            builder.fillRowAndCenter(footer);
        } else {
             footer.addChild(
                     DillonsWidgets.createCheckmarkButton(b -> onClose())
             );
        }

        headerAndFooterLayout.addToFooter(footer);
        finalizeHeaderAndFooter(this, headerAndFooterLayout);

        builder.setVerticalAlignment(0.45F).buildAndAlign();
    }

    /**
     * Specifies the timer unit to determine how to set timer duration.
     */
    public enum TimerUnit implements StringRepresentable {
        SECONDS(Timer.UNIT_SECONDS),
        MINUTES(Timer.UNIT_MINUTES),
        HOURS(Timer.UNIT_HOURS),
        DAYS(Timer.UNIT_DAYS);

        private final String name;

        TimerUnit(final String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    /**
     * Specifies the different types of timer managers.
     */
    public enum TimerManager {
        TIMER,
        ALARM,
        STOPWATCH;

        /**
         * @return a timer manager from the passed timer.
         */
        public static <T extends Timer> TimerManager getTimerManager(T timer) {
            if (timer == null) {
                throw new NullPointerException("Timer cannot be null!");
            }

            if (isAlarm(timer)) {
                return ALARM;
            } else if (isStopwatch(timer)) {
                return STOPWATCH;
            }

            return TIMER;
        }

        /**
         * @return an id from the specified timer.
         */
        public String getId() {
            return switch (this) {
                case ALARM -> Alarm.ID.toLowerCase();
                case STOPWATCH -> Stopwatch.ID.toLowerCase();
                default -> Timer.ID.toLowerCase();
            };
        }

        /**
         * @return the list of timers to use.
         */
        public List<? extends Timer> getList() {
            return switch (this) {
                case ALARM -> ALARMS;
                case STOPWATCH -> STOPWATCHES;
                default -> TIMERS;
            };
        }

        /**
         * @return the title for this screen.
         */
        public <T extends Timer> Component title(T timer) {
            if (timer == null) {
                return switch (this) {
                    case ALARM -> Component.translatable("qualityofqueso.title.create_alarm");
                    case STOPWATCH -> Component.translatable("qualityofqueso.title.create_stopwatch");
                    default -> Component.translatable("qualityofqueso.title.create_timer");
                };
            }

            return switch (this) {
                case ALARM -> Component.translatable("qualityofqueso.title.manage_alarm");
                case STOPWATCH -> Component.translatable("qualityofqueso.title.manage_stopwatch");
                default -> Component.translatable("qualityofqueso.title.manage_timer");
            };
        }

        public boolean timer() {
            return this == TIMER;
        }

        public boolean alarm() {
            return this == ALARM;
        }

        public boolean stopwatch() {
            return this == STOPWATCH;
        }
    }
}