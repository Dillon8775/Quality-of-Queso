package net.dillon.qualityofqueso.screen;

import net.dillon.dillonlib.client.component.builder.GridBuilder;
import net.dillon.dillonlib.client.screen.DillonLibScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import static net.dillon.dillonlib.client.component.builder.GridBuilder.createRow;
import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.dillonlib.widespread.DillonsWidgets.*;

/**
 * A screen to toggle sprinting/sneaking and interaction (not a macro).
 */
public class MovementAndInteractionsScreen extends DillonLibScreen {

    public MovementAndInteractionsScreen(Screen lastScreen) {
        super(lastScreen, Component.translatable("qualityofqueso.title.movement_and_interactions"));
    }

    @Override
    public int defaultButtonWidth() {
        return 150;
    }

    @Override
    public void onClose() {
        if (isCurrentLevelNull()) {
            super.onClose();
        } else {
            setNullScreen();
        }
    }

    @Override
    public void widgets() {
        GridBuilder builder = GridBuilder.create(this);

        LinearLayout movement = createRow();
        movement.addChild(
                createOption(
                        getMinecraft().options.toggleCrouch(),
                        defaultButtonWidth()
                )
        );
        movement.addChild(
                createOption(
                        getMinecraft().options.toggleSprint(),
                        defaultButtonWidth()
                )
        );

        LinearLayout interaction = createRow();
        interaction.addChild(
                createOption(
                        getMinecraft().options.toggleAttack(),
                        defaultButtonWidth()
                )
        );
        interaction.addChild(
                createOption(
                        getMinecraft().options.toggleUse(),
                        defaultButtonWidth()
                )
        );

        builder.fillRow(
                createMultiLineText(getTitle()),
                builder.alignHorizontallyCenter().paddingBottom(16)
        );
        builder.fillBottomRow(createMultiLineText(Component.translatable("qualityofqueso.header.movement")));
        builder.fillRow(
                movement,
                builder.alignHorizontallyCenter().paddingBottom(12)
        );

        builder.fillBottomRow(createMultiLineText(Component.translatable("qualityofqueso.header.interaction")));
        builder.fillRowAndCenter(interaction);

        headerAndFooterLayout.addToFooter(
                Button.builder(CommonComponents.GUI_DONE, b -> super.onClose())
                        .width(200)
                        .build()
        );
        finalizeHeaderAndFooter(this, headerAndFooterLayout);

        builder.setVerticalAlignment(0.40F).buildAndAlign();
    }
}