package net.dillon.qualityofqueso.screen;

import net.dillon.dillonlib.client.component.builder.BasicSpriteIconButtonBuilder;
import net.dillon.dillonlib.client.screen.DillonLibMenuScreen;
import net.dillon.dillonlib.command.PlayerCommandFeedback;
import net.dillon.qualityofqueso.timer.Alarm;
import net.dillon.qualityofqueso.timer.Stopwatch;
import net.dillon.qualityofqueso.timer.Timer;
import net.dillon.qualityofqueso.timer.Timers;
import net.dillon.qualityofqueso.widget.TimerButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

import static net.dillon.dillonlib.client.component.builder.GridBuilder.createRow;
import static net.dillon.qualityofqueso.helper.ModConstants.*;

/**
 * Manages all your alarms, timers and stopwatches.
 */
public class ManageCountdownsScreen extends DillonLibMenuScreen {
    private final List<TimerButton> timerButtons = new ArrayList<>();
    private boolean refreshList;

    public ManageCountdownsScreen(Screen lastScreen) {
        super(lastScreen, Component.translatable("qualityofqueso.title.manage_countdowns"));
    }

    /**
     * Adds a ticker to the list of countdowns.
     */
    private <T extends Timer> void addTickerToList(List<T> tickers) {
        for (T ticker : tickers) {
            SpriteIconButton add = BasicSpriteIconButtonBuilder.builder(ADD_TEXTURE, b -> Timers.addTimeToTicker(PlayerCommandFeedback.INSTANCE, ticker.name, 1, Timer.UNIT_MINUTES))
                    .tooltip(Component.translatable("qualityofqueso.gui.add_minute_to_timer", ticker.id().toLowerCase()))
                    .build();
            add.active = Timer.class.equals(ticker.getClass());

            boolean pausedFromGame = ticker.pausedFromGame;
            SpriteIconButton pause = createWidget(
                    BasicSpriteIconButtonBuilder.builder(PAUSE_TEXTURE, b -> Timers.pauseTicker(PlayerCommandFeedback.INSTANCE, ticker.name, tickers, ticker.id()))
                            .build(),
                    () -> !pausedFromGame && !(ticker instanceof Alarm),
                    isActive -> {
                        String appended = (ticker.pausedManually ? "unpause_timer" : "pause_timer");
                        if (pausedFromGame) {
                            appended = "pause_timer.game";
                        }
                        return Component.translatable("qualityofqueso.gui." + appended, ticker.id().toLowerCase());
                    }
            );

            SpriteIconButton dismiss = BasicSpriteIconButtonBuilder.builder(DISABLED_TEXTURE, b -> {
                        Timers.dismissTicker(PlayerCommandFeedback.INSTANCE, ticker.name, tickers, ticker.id(), true);
                        refreshList = true;
                    })
                    .tooltip(Component.translatable("qualityofqueso.gui.dismiss_timer", ticker.id().toLowerCase()))
                    .build();

            TimerButton timerButton = new TimerButton(ticker);
            timerButtons.add(timerButton);

            List<AbstractWidget> controls = new ArrayList<>(List.of(timerButton));

            if (Timer.class.equals(ticker.getClass())) {
                controls.add(add);
            }
            if (!(ticker instanceof Alarm)) {
                controls.add(pause);
            }
            controls.add(dismiss);

            addButtonRow(controls);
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
    private void refreshTickers() {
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
    }

    @Override
    protected void addFooter() {
        LinearLayout footer = createRow(8);

        footer.addChild(
                Button.builder(Component.translatable("qualityofqueso.gui.create_alarm"), b -> {})
                        .width(100)
                        .build()
        );
        footer.addChild(
                Button.builder(Component.translatable("qualityofqueso.gui.create_timer"), b -> {})
                        .width(100)
                        .build()
        );
        footer.addChild(
                Button.builder(Component.translatable("qualityofqueso.gui.create_stopwatch"), b -> {})
                        .width(100)
                        .build()
        );

        layout.addToFooter(footer);
    }

    @Override
    protected void renderModInfo(GuiGraphicsExtractor graphics) {
    }
}