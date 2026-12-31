package net.dillon.qualityofqueso.config;

import dev.isxander.yacl3.api.YetAnotherConfigLib;
import net.dillon.dillonlib.client.yacl.YaclHelper;
import net.dillon.qualityofqueso.helper.ModHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

import static net.dillon.qualityofqueso.helper.ModHelper.qoqIdentifier;

/**
 * The main configuration screen for Quality of queso.
 */
public class ConfigurationScreen {

    protected static Identifier configImagesPath(String path) {
        return qoqIdentifier("config_images/" + path);
    }

    public static YetAnotherConfigLib configScreen() {
        return configScreen(false);
    }

    public static YetAnotherConfigLib configScreen(boolean debug) {
        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("qualityofqueso"))
                .categories(List.of(
                        GeneralCategory.create(),
                        SearchingCategory.create(),
                        ManagementCategory.create(),
                        GuiCategory.create(),
                        HudCategory.create(),
                        ItemCounterCategory.create(),
                        FovEffectsCategory.create(),
                        FogCategory.create(),
                        DingsAndAlarmsCategory.create(),
                        DebugTextCategory.create(),
                        MiscellaneousCategory.create()
                ))
                .screenInit(yaclScreen -> {
                    if (!debug) {
                        return;
                    }

                    YaclHelper.openCategory(yaclScreen, DebugTextCategory.create());
                })
                .save(ModHelper::saveAndApplyChanges)
                .build();
    }
}