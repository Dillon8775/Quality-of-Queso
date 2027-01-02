package net.dillon.qualityofqueso.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.dillon.dillonlib.client.component.builder.DoneButtonBuilder;
import net.dillon.dillonlib.client.screen.DillonLibMenuScreen;
import net.dillon.dillonlib.widespread.DillonsTexts;
import net.dillon.qualityofqueso.util.ListOptions;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

import static net.dillon.dillonlib.task.ClientTasks.isCurrentLevelNull;
import static net.dillon.dillonlib.widespread.DillonsWidgets.createOption;
import static net.dillon.qualityofqueso.helper.ModHelper.saveAndApplyChanges;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.*;

/**
 * A screen used to configure the position of elements.
 */
public class HudPositionsScreen extends DillonLibMenuScreen {
    private AbstractWidget xPosArmorStatus, yPosArmorStatus, xPosItemCounter, yPosItemCounter, moveItemCounterOver, yPosOther, xPosVisualClock, yPosVisualClock;

    public HudPositionsScreen(Screen lastScreen) {
        super(lastScreen, Component.translatable("qualityofqueso.gui.title.hud_positions"));
    }

    @Override
    public void onClose() {
        saveAndApplyChanges();
        super.onClose();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT && this.resetSpecifiedValue()) {
            saveAndApplyChanges();
            refreshList = true;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    /**
     * @return if the reset value for a certain option should be called.
     */
    private boolean resetSpecifiedValue() {
        if (this.xPosArmorStatus.isHovered()) {
            hud().armorStatusPosition[0] = 0;
            return true;
        } else if (this.yPosArmorStatus.isHovered()) {
            hud().armorStatusPosition[1] = 0;
            return true;
        } else if (this.xPosItemCounter.isHovered()) {
            itemCounter().itemCounterPosition[0] = 0;
            return true;
        } else if (this.yPosItemCounter.isHovered()) {
            itemCounter().itemCounterPosition[1] = 0;
            return true;
        } else if (this.yPosOther.isHovered()) {
            hud().otherElementsY = 0;
            return true;
        } else if (this.xPosVisualClock.isHovered()) {
            visualTime().visualClockPosition[0] = 0;
            return true;
        } else if (this.yPosVisualClock.isHovered()) {
            visualTime().visualClockPosition[1] = 0;
            return true;
        }

        return false;
    }

    /**
     * @return if the user is able to change the position of the armor status.
     */
    private boolean isArmorStatusEnabled() {
        return !hud().armorStatus.off();
    }

    /**
     * @return if the user is able to change the position of the item counter.
     */
    private boolean isItemCounterEnabled() {
        return itemCounter().itemCounter.enabled();
    }

    /**
     * @return the armor status x-pos config button.
     */
    private AbstractWidget xPosArmorStatusButton() {
        return createWidget(
                createOption(
                        ListOptions.armorStatusXPosition(),
                        100
                ),
                this::isArmorStatusEnabled,
                isActive -> Component.translatable("qualityofqueso.options.armor_status_x_position.tooltip")
        );
    }

    /**
     * @return the armor status y-pos config button.
     */
    private AbstractWidget yPosArmorStatusButton() {
        return createWidget(
                createOption(
                        ListOptions.armorStatusYPosition(),
                        100
                ),
                this::isArmorStatusEnabled,
                isActive -> Component.translatable("qualityofqueso.options.armor_status_y_position.tooltip")
        );
    }

    /**
     * @return the item counter x-pos config button.
     */
    private AbstractWidget xPosItemCounterButton() {
        return createWidget(
                createOption(
                        ListOptions.itemCounterXPosition(),
                        90
                ),
                this::isItemCounterEnabled,
                isActive -> Component.translatable("qualityofqueso.options.item_counter_x_position.tooltip")
        );
    }

    /**
     * @return the item counter y-pos config button.
     */
    private AbstractWidget yPosItemCounterButton() {
        return createWidget(
                createOption(
                        ListOptions.itemCounterYPosition(),
                        90
                ),
                this::isItemCounterEnabled,
                isActive -> Component.translatable("qualityofqueso.options.item_counter_y_position.tooltip")
        );
    }

    /**
     * @return the move item counter over config button.
     */
    private AbstractWidget moveItemCounterOverButton() {
        return createWidget(
                Checkbox.builder(DillonsTexts.BLANK, getFont())
                        .onValueChange((checkbox, value) -> updateClient(client -> {
                            client.itemCounter().moveItemCounterOver = value;
                        }))
                        .maxWidth(20)
                        .selected(itemCounter().moveItemCounterOver)
                        .build(),
                this::isItemCounterEnabled,
                isActive -> Component.translatable("qualityofqueso.options.move_item_counter_over.tooltip")
        );
    }

    /**
     * @return the y-pos for other elements config button.
     */
    private AbstractWidget yPosOtherButton() {
        return createWidget(
                createOption(
                        ListOptions.otherElementsYPosition(),
                        100
                ),
                isActive -> Component.translatable("qualityofqueso.options.other_elements_y_position.tooltip")
        );
    }

    /**
     * @return the x-pos visual clock config button.
     */
    private AbstractWidget xPosVisualClockButton() {
        return createWidget(
                createOption(
                        ListOptions.visualClockXPosition(),
                        100
                ),
                isActive -> Component.translatable("qualityofqueso.options.visual_clock_x_position.tooltip")
        );
    }

    /**
     * @return the y-pos visual clock config button.
     */
    private AbstractWidget yPosVisualClockButton() {
        return createWidget(
                createOption(
                        ListOptions.visualClockYPosition(),
                        100
                ),
                isActive -> Component.translatable("qualityofqueso.options.visual_clock_y_position.tooltip")
        );
    }

    /**
     * @return the button to save changes.
     */
    private AbstractWidget saveChangesButton() {
        return DoneButtonBuilder.builder(this)
                .text(Component.translatable("qualityofqueso.gui.save_changes"))
                .width(100)
                .build();
    }

    /**
     * @return the reset all positions button.
     */
    private AbstractWidget resetButton() {
        return Button.builder(Component.translatable("qualityofqueso.gui.reset"), button -> {
            updateClient(client -> {
                client.hud().armorStatusPosition[0] = 0;
                client.hud().armorStatusPosition[1] = 0;
                client.itemCounter().itemCounterPosition[0] = 0;
                client.itemCounter().itemCounterPosition[1] = 0;
                client.itemCounter().moveItemCounterOver = true;
                client.hud().otherElementsY = 0;
                client.visualTime().visualClockPosition[0] = 0;
                client.visualTime().visualClockPosition[1] = 0;
            });
            refreshList = true;
        }).width(100).build();
    }

    @Override
    protected void addFooter() {
    }

    @Override
    public void widgets() {
        addHeader(Component.translatable("qualityofqueso.options.armor_status_position"));
        xPosArmorStatus = xPosArmorStatusButton();
        yPosArmorStatus = yPosArmorStatusButton();
        addButtonRow(
                List.of(
                        xPosArmorStatus,
                        yPosArmorStatus
                )
        );

        addHeader(Component.translatable("qualityofqueso.options.item_counter_position"));
        xPosItemCounter = xPosItemCounterButton();
        moveItemCounterOver = moveItemCounterOverButton();
        yPosItemCounter = yPosItemCounterButton();
        addButtonRow(
                List.of(
                        xPosItemCounter,
                        yPosItemCounter,
                        moveItemCounterOver
                )
        );

        addHeader(Component.translatable("qualityofqueso.options.visual_clock_position"));
        xPosVisualClock = xPosVisualClockButton();
        yPosVisualClock = yPosVisualClockButton();
        addButtonRow(
                List.of(
                        xPosVisualClock,
                        yPosVisualClock
                )
        );

        addHeader(Component.translatable("qualityofqueso.options.other_elements_position"));
        yPosOther = yPosOtherButton();
        addButtonRow(
                List.of(
                        yPosOther
                )
        );

        addHeader(Component.translatable("qualityofqueso.options.finalize_positions"));
        addButtonRow(
                List.of(
                        resetButton(),
                        saveChangesButton()
                )
        );
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        if (isCurrentLevelNull()) {
            this.extractPanorama(graphics);
        }

        this.extractMenuBackground(graphics);
    }
}