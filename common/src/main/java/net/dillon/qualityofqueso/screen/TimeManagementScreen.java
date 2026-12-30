package net.dillon.qualityofqueso.screen;

import net.dillon.dillonlib.client.component.builder.DoneButtonBuilder;
import net.dillon.dillonlib.client.component.builder.GridBuilder;
import net.dillon.dillonlib.client.screen.DillonLibScreen;
import net.dillon.qualityofqueso.helper.ModHelper;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static net.dillon.dillonlib.task.ClientTasks.isCurrentLevelNull;
import static net.dillon.dillonlib.task.ClientTasks.openScreen;
import static net.dillon.dillonlib.widespread.DillonsWidgets.createMultiLineText;
import static net.dillon.dillonlib.widespread.DillonsWidgets.finalizeHeaderAndFooter;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.mixins;

/**
 * A screen to manage your visual time and countdowns.
 */
public class TimeManagementScreen extends DillonLibScreen {

    public TimeManagementScreen(Screen lastScreen) {
        super(lastScreen, Component.translatable("qualityofqueso.title.time_management"));
    }

    @Override
    protected int defaultButtonWidth() {
        return 200;
    }

    @Override
    public void widgets() {
        AbstractWidget visualTime = createWidget(
                Button.builder(Component.translatable("qualityofqueso.menu.visual_time"),
                        button -> openScreen(new VisualTimeScreen(this))
                ).tooltip(
                        Tooltip.create(Component.translatable("qualityofqueso.menu.visual_time.tooltip"))
                ).width(defaultButtonWidth()).build(),
                () -> modEnabled() && mixins().clockManagerMixin && !isCurrentLevelNull()
        );

        AbstractWidget manageCountdowns = createWidget(
                Button.builder(Component.translatable("qualityofqueso.menu.manage_countdowns"),
                        button -> openScreen(new ManageCountdownsScreen(this))
                ).tooltip(
                        Tooltip.create(Component.translatable("qualityofqueso.menu.manage_countdowns.tooltip"))
                ).width(defaultButtonWidth()).build(),
                ModHelper::modEnabled
        );

        GridBuilder builder = GridBuilder.create(this)
                .setRowSpacing(16);

        builder.fillRow(
                createMultiLineText(Component.translatable("qualityofqueso.title.time_management")),
                builder.alignHorizontallyCenter().paddingBottom(8)
        );

        builder.fillRowAndCenter(visualTime);
        builder.fillRowAndCenter(manageCountdowns);

        headerAndFooterLayout.addToFooter(DoneButtonBuilder.buildBasic(this));
        finalizeHeaderAndFooter(this, headerAndFooterLayout);

        builder.setVerticalAlignment(0.40F).buildAndAlign();
    }
}