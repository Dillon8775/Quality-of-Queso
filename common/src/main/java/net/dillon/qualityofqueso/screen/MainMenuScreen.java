package net.dillon.qualityofqueso.screen;

import net.dillon.dillonlib.client.component.builder.BasicSpriteIconButtonBuilder;
import net.dillon.dillonlib.client.component.builder.DoneButtonBuilder;
import net.dillon.dillonlib.client.component.builder.GridBuilder;
import net.dillon.dillonlib.client.component.button.CustomImageButton;
import net.dillon.dillonlib.client.component.button.SpriteIconButtonWithSound;
import net.dillon.dillonlib.client.component.button.TexturedIconButton;
import net.dillon.dillonlib.client.screen.DillonLibScreen;
import net.dillon.dillonlib.client.util.KeybindScrollHelper;
import net.dillon.dillonlib.task.ClientTasks;
import net.dillon.dillonlib.widespread.DillonsWidgets;
import net.dillon.qualityofqueso.config.ConfigurationScreen;
import net.dillon.qualityofqueso.helper.ButtonHelper;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.helper.ModHelper;
import net.dillon.qualityofqueso.keybind.ModKeyMappings;
import net.dillon.qualityofqueso.widget.OpenTimeManagementButton;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static net.dillon.dillonlib.client.component.builder.GridBuilder.createRow;
import static net.dillon.dillonlib.core.DillonLibModConfigLibs.isYaclLoaded;
import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.dillonlib.widespread.DillonsWidgets.createMultiLineText;
import static net.dillon.dillonlib.widespread.DillonsWidgets.finalizeHeaderAndFooter;
import static net.dillon.qualityofqueso.helper.ModConstants.*;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.helper.ModHelper.qoqIdentifier;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.*;
import static net.dillon.qualityofqueso.option.CommonOptionInstances.common;

public class MainMenuScreen extends DillonLibScreen {
    private FocusableTextWidget proTipBox;
    private boolean initializedProTipBox = false;

    public MainMenuScreen(Screen parent) {
        super(parent, Component.translatable("qualityofqueso.title").withStyle(ChatFormatting.GOLD));
    }

    @Override
    protected int defaultButtonWidth() {
        return 100;
    }

    /**
     * Resets the pro-tip box when clicked.
     */
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClicked) {
        if (proTipBox != null && proTipBox.mouseClicked(event, doubleClicked)) {
            updateProTip();
            return true;
        }
        return super.mouseClicked(event, doubleClicked);
    }

    /**
     * @return the list of all loaded pro tips.
     */
    private static List<String> loadProTips() {
        try (var reader = ClientTasks.getMinecraft()
                .getResourceManager()
                .openAsReader(
                        qoqIdentifier("texts/pro_tips.txt")
                )
        ) {
            return reader.lines()
                    .filter(line -> !line.isBlank())
                    .toList();

        } catch (IOException e) {
            ModConstants.LOGGER.error("Failed to load pro tips", e);
            return List.of();
        }
    }

    /**
     * @return a random pro tip message.
     */
    private Component getProTipMessage() {
        List<String> tips = loadProTips();

        if (tips.isEmpty()) {
            return Component.translatable("qualityofqueso.pro_tip_failed");
        }

        return Component.literal(
                tips.get(ThreadLocalRandom.current().nextInt(tips.size()))
        ).withStyle(ChatFormatting.YELLOW);
    }

    /**
     * Initializes the pro-tip box.
     */
    private void initializeProTipBox() {
        proTipBox = createWidget(
                FocusableTextWidget.builder(getProTipMessage(), getFont())
                        .textWidth(250)
                        .backgroundFill(FocusableTextWidget.BackgroundFill.NEVER)
                        .alwaysShowBorder(false)
                        .build()
        );
    }

    /**
     * Resets the pro-tip message box.
     */
    private void updateProTip() {
        proTipBox.setMessage(getProTipMessage());
    }

    @Override
    public void widgets() {
        boolean proTips = general().proTips;
        if (proTips && !initializedProTipBox) {
            initializeProTipBox();
            initializedProTipBox = true;
        }

        AbstractWidget configure = createWidget(
                Button.builder(
                        Component.translatable("qualityofqueso.menu.configure"),
                        button -> ClientTasks.tryOpenYaclScreen(
                                () -> ConfigurationScreen.configScreen().generateScreen(this),
                                Component.translatable("qualityofqueso")
                        )
                ).width(208).build()
        );

        AbstractWidget keybinds = createWidget(
                Button.builder(Component.translatable("qualityofqueso.menu.keybinds"), b -> {
                    KeybindScrollHelper.request(ModKeyMappings.QOQ_KEY_CATEGORY);
                    openScreen(new KeyBindsScreen(this, getMinecraft().options));
                }).width(defaultButtonWidth()).build()
        );

        SpriteIconButton openItemFrameSearchGUI = createWidget(
                BasicSpriteIconButtonBuilder.builder(
                                ITEM_FRAME_SEARCH,
                                b -> openScreen(new ItemFrameSearchScreen(getScreen()))
                        )
                        .build(),
                ModKeyMappings::canSearchItemFrames,
                isActive -> {
                    if (!common().itemFrameSearching) {
                        return Component.translatable("qualityofqueso.item_frame_search_gui.off").withStyle(ChatFormatting.RED);
                    }

                    if (isActive) {
                        return Component.translatable("qualityofqueso.item_frame_search_gui");
                    } else {
                        return Component.translatable("qualityofqueso.item_frame_search_gui.disabled").withStyle(ChatFormatting.RED);
                    }
                }
        );

        OpenTimeManagementButton timeManagement = createWidget(
                new OpenTimeManagementButton(),
                ModHelper::modEnabled
        );

        AbstractWidget hudPositions = createWidget(
                Button.builder(Component.translatable("qualityofqueso.menu.hud_positions"), button -> {
                    openScreen(new HudPositionsScreen(this));
                }).width(defaultButtonWidth()).build(),
                () -> modEnabled() && !isCurrentLevelNull() && (!hud().armorStatus.off() || itemCounter().itemCounter.enabled()),
                isActive -> {
                    if (!isActive) {
                        return Component.translatable("dillonlib.gui.world_required");
                    }

                    return Component.translatable("qualityofqueso.menu.hud_positions.tooltip");
                }
        );

        AbstractWidget debugHuds = createWidget(
                Button.builder(Component.translatable("qualityofqueso.menu.debug_huds"), button -> {
                            if (!isYaclLoaded()) {
                                openDebugEntriesScreen(this, "qualityofqueso");
                            } else {
                                openScreen(ConfigurationScreen.configScreen(true).generateScreen(this));
                            }
                        }
                ).tooltip(
                        Tooltip.create(Component.translatable("qualityofqueso.menu.debug_huds.tooltip"))
                ).width(defaultButtonWidth()).build(),
                ModHelper::modEnabled
        );

        AbstractWidget resources = createWidget(
                Button.builder(Component.translatable("qualityofqueso.menu.resources"),
                                button -> openScreen(new ResourcesScreen(this)))
                        .tooltip(
                                Tooltip.create(Component.translatable("qualityofqueso.menu.resources.tooltip"))
                        )
                        .width(defaultButtonWidth())
                        .build()
        );

        SpriteIconButton movementAndInteractionsButton = createWidget(
                BasicSpriteIconButtonBuilder.builder(MOVEMENT_AND_INTERACTIONS, b -> openScreen(new MovementAndInteractionsScreen(this)))
                        .tooltip(Component.translatable("qualityofqueso.movement_and_interactions"))
                        .build()
        );

        TexturedIconButton profilesButton = createWidget(
                CustomImageButton.builder((graphicsExtractor, texturedIconButton) -> {
                            texturedIconButton.drawSpriteOnButton(graphicsExtractor, PROFILE_BASE);

                            Identifier profile;
                            switch (client().mutable().lastSelectedProfile) {
                                case INVENTORY_MACHINIST -> profile = PROFILE_INVENTORY_MACHINIST;
                                case PVP -> profile = PROFILE_PVP;
                                case EXPLORER -> profile = PROFILE_EXPLORER;
                                case TECHNICALIST -> profile = PROFILE_TECHNICALIST;
                                case null, default -> profile = PROFILE_BASIC;
                            }

                            texturedIconButton.drawSpriteOnButton(graphicsExtractor, profile);
                        }, b -> openScreen(new ProfilesScreen(this)))
                        .tooltip(Component.translatable("qualityofqueso.profiles"))
                        .build()
        );

        SpriteIconButtonWithSound viewLastKnownEnderChestButton = createWidget(
                ButtonHelper.createViewLastKnownEnderChestButton(),
                ModHelper::modEnabled
        );

        FocusableTextWidget versionLabel = DillonsWidgets.createEditionLabel(MOD_INFO, this);

        GridBuilder builder = GridBuilder.create(this)
                .setRowSpacing(4)
                .setColumnSpacing(8);

        builder.fillBottomRow(createMultiLineText(getTitle()));

        builder.fillRow(
                createMultiLineText(Component.translatable("qualityofqueso.header.settings")),
                builder.alignHorizontallyCenter().paddingTop(8)
        );

        builder.fillRowAndCenter(configure);

        LinearLayout settings = createRow();
        settings.addChild(keybinds);
        settings.addChild(hudPositions);
        builder.fillRowAndCenter(settings);

        builder.fillRow(
                createMultiLineText(Component.translatable("qualityofqueso.header.utilities")),
                builder.alignHorizontallyCenter().paddingTop(8)
        );

        LinearLayout utilities = createRow(4);
        utilities.addChild(ButtonHelper.createManageLevelButton());
        utilities.addChild(ButtonHelper.createScreenshotsButton());
        utilities.addChild(timeManagement);
        utilities.addChild(movementAndInteractionsButton);
        utilities.addChild(openItemFrameSearchGUI);
        utilities.addChild(viewLastKnownEnderChestButton);
        utilities.addChild(profilesButton);
        builder.fillRowAndCenter(utilities);

        LinearLayout other = createRow();
        other.addChild(debugHuds);
        other.addChild(resources);
        builder.fillRowAndCenter(other);

        if (proTips) {
            builder.fillRow(
                    proTipBox,
                    builder.alignHorizontallyCenter().paddingTop(4)
            );
        } else {
            builder.fillRow(
                    versionLabel,
                    builder.alignHorizontallyCenter().paddingTop(8)
            );
        }

        headerAndFooterLayout.addToFooter(DoneButtonBuilder.buildBasic(this));
        if (proTips) {
            headerAndFooterLayout.addToFooter(
                    versionLabel,
                    layoutSettings -> layoutSettings.alignHorizontallyRight().padding(0, 0, 10, 6)
            );
        }
        finalizeHeaderAndFooter(this, headerAndFooterLayout);

        builder.setVerticalAlignment(0.35F).buildAndAlign();
    }
}