package net.dillon.qualityofqueso.config;

import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionEventListener;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.image.ImageRenderer;
import dev.isxander.yacl3.gui.image.ImageRendererManager;
import dev.isxander.yacl3.gui.image.impl.AnimatedDynamicTextureImage;
import dev.isxander.yacl3.mixin.TabNavigationBarAccessor;
import net.dillon.dillonlib.client.component.TextureBuilder;
import net.dillon.dillonlib.util.YaclOneConfigBridge;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.helper.ModHelper;
import net.dillon.qualityofqueso.mixin.client.accessor.YaclScrollableNavigationBarInvoker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;

import static net.dillon.qualityofqueso.helper.ModHelper.qoqIdentifier;

/**
 * The main configuration screen for Quality of queso.
 */
public class ConfigurationScreen {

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
                        HudCategory.create(),
                        ItemCounterCategory.create(),
                        GuiCategory.create(),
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

                    yaclScreen.tabNavigationBar.getTabs().stream()
                            .filter(tab -> tab instanceof YACLScreen.CategoryTab categoryTab
                                    && categoryTab.getTabTitle().equals(DebugTextCategory.create().name()))
                            .findFirst()
                            .ifPresent(tab -> {
                                yaclScreen.tabManager.setCurrentTab(tab, false);

                                ((YaclScrollableNavigationBarInvoker)yaclScreen.tabNavigationBar)
                                        .invokeEnsureVisible(
                                                ((TabNavigationBarAccessor)yaclScreen.tabNavigationBar)
                                                        .yacl$getTabButtons().stream()
                                                        .filter(button -> button.tab() == tab)
                                                        .findFirst()
                                                        .orElseThrow()
                                        );
                            });
                })
                .save(() -> {
                    ModHelper.saveAndApplyChanges();
                    YaclOneConfigBridge.reparse(ModConstants.MOD_ID, configScreen());
                })
                .build();
    }

    /**
     * Sets an option as available based on the controller's value.
     */
    protected static void setOptionAvailable(Option<Boolean> controller, OptionEventListener.Event event, Option<?> option) {
        setOptionsAvailable(controller, event, List.of(option));
    }

    /**
     * Sets a list of options as available based on the controller's value.
     */
    protected static void setOptionsAvailable(Option<Boolean> controller, OptionEventListener.Event event, List<Option<?>> options) {
        setOptionsAvailable(event, controller::pendingValue, options);
    }

    /**
     * Sets an option as available with a custom boolean.
     */
    protected static void setOptionAvailable(OptionEventListener.Event event, BooleanSupplier available, Option<?> option) {
        setOptionsAvailable(event, available, List.of(option));
    }

    /**
     * Sets a list of options as available with a custom boolean.
     */
    protected static void setOptionsAvailable(OptionEventListener.Event event, BooleanSupplier available, List<Option<?>> options) {
        if (event == OptionEventListener.Event.STATE_CHANGE || event == OptionEventListener.Event.INITIAL) {
            options.forEach(option -> option.setAvailable(available.getAsBoolean()));
        }
    }

    /**
     * @return a custom image renderer for certain options.
     */
    protected static ImageRenderer fixedSizeImage(String texture, int width, int height) {
        return new ImageRenderer() {
            @Override
            public int render(GuiGraphicsExtractor graphics, int x, int y, int renderWidth, float tickDelta) {
                TextureBuilder.create(graphics, qoqIdentifier("config_images/" + texture), x, y, width, height).buildAndBlit(true);
                return height;
            }

            @Override
            public void close() {
            }
        };
    }

    /**
     * @return a fixed-size animated WebP renderer for option descriptions.
     */
    protected static CompletableFuture<Optional<ImageRenderer>> fixedSizeWebpImage(Identifier webpTexture, int width) {
        return ImageRendererManager.registerOrGetImage(webpTexture, () -> AnimatedDynamicTextureImage.createWEBPFromTexture(webpTexture))
                .thenApply(renderer -> Optional.of(new ImageRenderer() {
                    @Override
                    public int render(GuiGraphicsExtractor graphics, int x, int y, int renderWidth, float tickDelta) {
                        return renderer.render(graphics, x, y, width, tickDelta);
                    }

                    @Override
                    public void close() {
                    }
                }));
    }
}