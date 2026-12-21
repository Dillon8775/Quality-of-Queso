package net.dillon.qualityofqueso.screen;

import net.dillon.dillonlib.client.component.builder.DoneButtonBuilder;
import net.dillon.dillonlib.client.component.builder.GridBuilder;
import net.dillon.dillonlib.client.screen.DillonLibScreen;
import net.dillon.dillonlib.task.ClientTasks;
import net.dillon.qualityofqueso.command.QuesoCustomItemGroupsCommand;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.helper.ModHelper;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.dillonlib.widespread.DillonsWidgets.createMultiLineText;
import static net.dillon.dillonlib.widespread.DillonsWidgets.finalizeHeaderAndFooter;
import static net.dillon.qualityofqueso.helper.ModConstants.MOD_INFO;

public class ResourcesScreen extends DillonLibScreen {

    public ResourcesScreen(Screen parent) {
        super(parent, Component.translatable("qualityofqueso.title.more"));
    }

    @Override
    protected int defaultButtonWidth() {
        return 200;
    }

    @Override
    public void widgets() {
        AbstractWidget packTemplate = createWidget(
                Button.builder(Component.translatable("qualityofqueso.menu.resource_pack_template"),
                        button -> openLink(this, ModConstants.RESOURCE_PACK_TEMPLATE)
                ).tooltip(
                        Tooltip.create(Component.translatable("qualityofqueso.menu.resource_pack_template.tooltip"))
                ).width(defaultButtonWidth()).build()
        );

        AbstractWidget createCustomItemGroups = createWidget(
                Button.builder(Component.translatable("qualityofqueso.menu.create_custom_item_groups"),
                        button -> {
                            executeIfClientLevel(clientLevel -> ClientTasks.setNullScreen());
                            QuesoCustomItemGroupsCommand.execute();
                        }
                ).tooltip(
                        Tooltip.create(Component.translatable("qualityofqueso.menu.create_custom_item_groups.tooltip"))
                ).width(defaultButtonWidth()).build(),
                ModHelper::modEnabled
        );

        AbstractWidget manageContainerData = createWidget(
                Button.builder(Component.translatable("qualityofqueso.menu.manage_container_data"),
                        button -> openScreen(new ManageContainerDataScreen(this))
                ).tooltip(
                        Tooltip.create(Component.translatable("qualityofqueso.menu.manage_container_data.tooltip"))
                ).width(defaultButtonWidth()).build()
        );

        AbstractWidget reportABug = createWidget(
                Button.builder(Component.translatable("qualityofqueso.menu.report_a_bug"),
                        button -> openLink(this, ModConstants.GITHUB_ISSUES)
                ).tooltip(
                        Tooltip.create(Component.translatable("qualityofqueso.menu.report_a_bug.tooltip"))
                ).width(defaultButtonWidth()).build()
        );

        AbstractWidget learnMore = createWidget(
                Button.builder(Component.translatable("qualityofqueso.menu.learn_more"),
                        button -> openLink(this, MOD_INFO.link())
                ).tooltip(
                        Tooltip.create(Component.translatable("qualityofqueso.menu.learn_more.tooltip"))
                ).width(defaultButtonWidth()).build()
        );

        GridBuilder builder = GridBuilder.create(this)
                .setRowSpacing(12);

        builder.fillRow(
                createMultiLineText(Component.translatable("qualityofqueso.title.more")),
                builder.alignHorizontallyCenter().paddingBottom(8)
        );

        builder.fillRowAndCenter(packTemplate);
        builder.fillRowAndCenter(createCustomItemGroups);
        builder.fillRowAndCenter(manageContainerData);
        builder.fillRowAndCenter(reportABug);
        builder.fillRowAndCenter(learnMore);

        headerAndFooterLayout.addToFooter(DoneButtonBuilder.buildBasic(this));
        finalizeHeaderAndFooter(this, headerAndFooterLayout);

        builder.setVerticalAlignment(0.35F).buildAndAlign();
    }
}