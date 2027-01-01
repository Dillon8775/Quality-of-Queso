package net.dillon.qualityofqueso.screen;

import net.dillon.dillonlib.client.component.builder.DoneButtonBuilder;
import net.dillon.dillonlib.client.component.builder.GridBuilder;
import net.dillon.dillonlib.client.component.builder.TextBuilder;
import net.dillon.dillonlib.client.screen.DillonLibScreen;
import net.dillon.qualityofqueso.util.data.Profile;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;
import java.util.Map;

import static net.dillon.dillonlib.widespread.DillonsWidgets.createMultiLineText;
import static net.dillon.dillonlib.widespread.DillonsWidgets.finalizeHeaderAndFooter;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

/**
 * Easily pre-configure Quality of Queso with specific profiles.
 */
public class ProfilesScreen extends DillonLibScreen {
    private final Map<Profile, AbstractWidget> profileButtons = new EnumMap<>(Profile.class);
    protected Profile selectedProfile = null;

    public ProfilesScreen(Screen lastScreen) {
        super(lastScreen, Component.translatable("qualityofqueso.title.profiles"));
    }

    /**
     * @return the profile text to display.
     */
    private Component text(Profile profile) {
        return TextBuilder.create(profile.getProfileName())
                .formattingIf(() -> client().mutable().lastSelectedProfile == profile, ChatFormatting.UNDERLINE)
                .build();
    }

    /**
     * @return a profile button.
     */
    private AbstractWidget profileButton(Profile profile, Component tooltip) {
        AbstractWidget button = createWidget(
                Button.builder(text(profile), b -> {
                            profile.configure();
                            selectedProfile = profile;
                            updateProfileMessages();
                        })
                        .width(defaultButtonWidth())
                        .build(),
                () -> selectedProfile != profile,
                isActive -> tooltip
        );
        profileButtons.put(profile, button);
        return button;
    }

    /**
     * Updates the text on every profile button, so only the last selected profile is italicized.
     */
    private void updateProfileMessages() {
        profileButtons.forEach((profile, button) -> button.setMessage(text(profile)));
    }

    @Override
    public void widgets() {
        GridBuilder builder = GridBuilder.create(this)
                .setRowSpacing(12);

        builder.fillBottomRow(createMultiLineText(getTitle()));
        builder.fillRowAndCenter(
                profileButton(Profile.BASIC, Component.translatable("qualityofqueso.profile.basic.tooltip"))
        );
        builder.fillRowAndCenter(
                profileButton(Profile.INVENTORY_MACHINIST, Component.translatable("qualityofqueso.profile.inventory_machinist.tooltip"))
        );
        builder.fillRowAndCenter(
                profileButton(Profile.PVP, Component.translatable("qualityofqueso.profile.pvp.tooltip"))
        );
        builder.fillRowAndCenter(
                profileButton(Profile.EXPLORER, Component.translatable("qualityofqueso.profile.explorer.tooltip"))
        );
        builder.fillRowAndCenter(
                profileButton(Profile.TECHNICALIST, Component.translatable("qualityofqueso.profile.technicalist.tooltip"))
        );

        headerAndFooterLayout.addToFooter(DoneButtonBuilder.buildBasic(this));
        finalizeHeaderAndFooter(this, headerAndFooterLayout);

        builder.setVerticalAlignment(0.35F).buildAndAlign();
    }
}