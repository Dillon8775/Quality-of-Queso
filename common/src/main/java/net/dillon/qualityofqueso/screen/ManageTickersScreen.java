package net.dillon.qualityofqueso.screen;

import net.dillon.dillonlib.client.component.builder.BasicSpriteIconButtonBuilder;
import net.dillon.dillonlib.client.component.builder.GridBuilder;
import net.dillon.dillonlib.client.component.button.TexturedIconButton;
import net.dillon.dillonlib.client.screen.DillonLibMenuScreen;
import net.dillon.dillonlib.command.feedback.EmptyCommandFeedback;
import net.dillon.qualityofqueso.timer.Alarm;
import net.dillon.qualityofqueso.timer.Stopwatch;
import net.dillon.qualityofqueso.timer.Timer;
import net.dillon.qualityofqueso.timer.Timers;
import net.dillon.qualityofqueso.widget.timer.TimerButton;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

import static net.dillon.dillonlib.client.component.builder.GridBuilder.createRow;
import static net.dillon.dillonlib.task.ClientTasks.openScreen;
import static net.dillon.dillonlib.widespread.DillonsWidgets.createMultiLineText;
import static net.dillon.qualityofqueso.helper.ModConstants.*;
import static net.dillon.qualityofqueso.timer.Timers.isTimer;

/**
 * Manages all your alarms, timers and stopwatches.
 */
public class ManageTickersScreen extends DillonLibMenuScreen {
    private final List<TimerButton> timerButtons = new ArrayList<>();
    private boolean refreshList;
    private MultiLineTextWidget noTimersText;

    public ManageTickersScreen(Screen lastScreen) {
        super(lastScreen, Component.translatable("qualityofqueso.title.manage_tickers"));
    }

    /**
     * Adds a ticker to the list of countdowns.
     */
    private <T extends Timer> void addTickerToList(List<T> tickers) {
        for (T ticker : tickers) {
            SpriteIconButton add = BasicSpriteIconButtonBuilder.builder(ADD_TEXTURE, b -> {
                        Timers.addTimeToTicker(EmptyCommandFeedback.INSTANCE, ticker.name, 1, Timer.UNIT_MINUTES);
                        ALARM_TRIGGERED = false;
                    })
                    .tooltip(Component.translatable("qualityofqueso.gui.add_minute_to_timer", ticker.id().toLowerCase()))
                    .build();
            add.active = isTimer(ticker);

            TexturedIconButton pause = createWidget(
                    TexturedIconButton.builder(() -> ticker.pausedManually ? PLAY_TEXTURE : PAUSE_TEXTURE, b -> Timers.pauseTicker(EmptyCommandFeedback.INSTANCE, ticker.name, tickers, ticker.id()))
                            .build(),
                    () -> !(ticker instanceof Alarm),
                    isActive -> {
                        Component timerTooltip = Component.translatable("qualityofqueso.gui." + (ticker.pausedManually ? "unpause_timer" : "pause_timer"), ticker.id().toLowerCase());
                        if (ticker.pausedFromGame) {
                            timerTooltip = timerTooltip
                                    .copy().append(Component.literal("\n"))
                                    .copy().append(Component.translatable("qualityofqueso.gui.game_paused"));
                        }
                        return timerTooltip;
                    }
            );

            SpriteIconButton dismiss = BasicSpriteIconButtonBuilder.builder(DISABLED_TEXTURE, b -> {
                        Timers.dismissTicker(EmptyCommandFeedback.INSTANCE, ticker.name, tickers, ticker.id(), true);
                        refreshList = true;
                    })
                    .tooltip(Component.translatable("qualityofqueso.gui.dismiss_timer", ticker.id().toLowerCase()))
                    .build();

            TimerButton timerButton = new TimerButton(ticker);
            timerButtons.add(timerButton);

            List<AbstractWidget> controls = new ArrayList<>();

            if (Timer.class.equals(ticker.getClass())) {
                controls.add(add);
            }
            if (!(ticker instanceof Alarm)) {
                controls.add(pause);
            }
            controls.add(dismiss);

            addButtonRow(
                    timerButton,
                    controls.toArray(new AbstractWidget[0])
            );
        }
    }

    /**
     * Adds a list of all tickers to the screen.
     */
    private <T extends Timer> void addAllTickers(List<T> tickers) {
        if (!tickers.isEmpty()) {
            Timer first = tickers.getFirst();
            addHeader(
                    Component.translatable("qualityofqueso.header."
                            + first.id().toLowerCase()
                            + (first instanceof Stopwatch ? "es" : "s")
                    )
            );

            addTickerToList(tickers);
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (refreshList) {
            refreshList = false;
            refreshTickers();
        }

        timerButtons.forEach(TimerButton::tick);
    }

    /**
     * Rebuilds the rows in the list, keeping the header, footer and scroll position.
     */
    protected void refreshTickers() {
        if (noTimersText != null) {
            removeWidget(noTimersText);
            noTimersText = null;
        }
        list.setFocused(null);
        list.replaceEntries(List.of());
        widgetData().clear();
        widgets();
        list.refreshScrollAmount();
    }

    @Override
    public void widgets() {
        timerButtons.clear();

        addAllTickers(ALARMS);
        addAllTickers(TIMERS);
        addAllTickers(STOPWATCHES);

        if (timerButtons.isEmpty()) {
            noTimersText = createMultiLineText(Component.translatable("qualityofqueso.gui.no_timers_found")
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            GridBuilder builder = GridBuilder.create(this);
            builder.fillRowAndCenter(noTimersText);
            builder.buildAndCenter();
        }
    }

    @Override
    protected void addFooter() {
        LinearLayout footer = createRow(8);

        footer.addChild(
                BasicSpriteIconButtonBuilder.builder(ALARM, b -> openScreen(new CreateOrManageTickerScreen<>(this, CreateOrManageTickerScreen.TimerManager.ALARM)))
                        .tooltip(Component.translatable("qualityofqueso.gui.create_alarm"))
                        .build()
        );
        footer.addChild(
                BasicSpriteIconButtonBuilder.builder(TIMER, b -> openScreen(new CreateOrManageTickerScreen<>(this, CreateOrManageTickerScreen.TimerManager.TIMER)))
                        .tooltip(Component.translatable("qualityofqueso.gui.create_timer"))
                        .build()
        );
        footer.addChild(
                BasicSpriteIconButtonBuilder.builder(STOPWATCH, b -> openScreen(new CreateOrManageTickerScreen<>(this, CreateOrManageTickerScreen.TimerManager.STOPWATCH)))
                        .tooltip(Component.translatable("qualityofqueso.gui.create_stopwatch"))
                        .build()
        );

        layout.addToFooter(footer);
    }
}