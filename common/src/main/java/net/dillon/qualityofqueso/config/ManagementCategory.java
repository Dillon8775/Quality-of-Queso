package net.dillon.qualityofqueso.config;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.*;
import dev.isxander.yacl3.gui.image.ImageRenderer;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.keybind.ModKeyMappings;
import net.dillon.qualityofqueso.option.ModClientOptions;
import net.dillon.qualityofqueso.option.custom.general.Theme;
import net.dillon.qualityofqueso.option.custom.management.appearance.Layout;
import net.dillon.qualityofqueso.option.custom.management.appearance.TouchAndFeel;
import net.dillon.qualityofqueso.option.custom.management.core.QuickDrop;
import net.dillon.qualityofqueso.option.custom.management.core.Swapping;
import net.dillon.qualityofqueso.option.custom.management.core.Transferring;
import net.dillon.qualityofqueso.option.custom.management.core.sorting.CurrentSortingMode;
import net.dillon.qualityofqueso.option.custom.management.core.sorting.DefaultSortingMode;
import net.dillon.qualityofqueso.option.custom.management.core.sorting.GlobalSortingMode;
import net.dillon.qualityofqueso.option.custom.management.core.sorting.Sorting;
import net.dillon.qualityofqueso.option.custom.management.display.ConstantQuickMoveButton;
import net.dillon.qualityofqueso.option.custom.management.display.FilteringButton;
import net.dillon.qualityofqueso.option.custom.management.display.IncludeHotbarButton;
import net.dillon.qualityofqueso.option.custom.management.display.RestoreInventoryArrangementButton;
import net.dillon.qualityofqueso.option.custom.management.locked_slots.ShowLock;
import net.dillon.qualityofqueso.util.ModOptionUtil;
import net.minecraft.network.chat.Component;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static net.dillon.dillonlib.client.util.YaclUtil.*;
import static net.dillon.qualityofqueso.config.ConfigurationScreen.configImagesPath;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;
import static net.dillon.qualityofqueso.option.CommonOptionInstances.common;
import static net.dillon.qualityofqueso.util.ModOptionUtil.fullKumaKeyMappingAsString;

/**
 * The management options category for the {@link ConfigurationScreen}.
 */
public class ManagementCategory {

    private static CompletableFuture<Optional<ImageRenderer>> constantQuickMoving() {
        return yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/management/always_quick_move.gif?raw=true", "constant_quick_moving", 100);
    }

    protected static ConfigCategory create() {
        Option<DefaultSortingMode> defaultSortingModeOption = Option.<DefaultSortingMode>createBuilder()
                .name(Component.translatable("qualityofqueso.options.default_sorting_mode"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.default_sorting_mode.description")))
                .binding(DefaultSortingMode.ALPHABETICALLY, () -> client().sorting().defaultSortingMode, v -> client().sorting().defaultSortingMode = v)
                .controller(o -> EnumControllerBuilder.create(o)
                        .enumClass(DefaultSortingMode.class)
                        .formatValue(v -> Component.literal(v.getSerializedName())))
                .available(!client().sorting().useGlobalSortingMode)
                .build();

        Option<GlobalSortingMode> globalSortingModeOption = Option.<GlobalSortingMode>createBuilder()
                .name(Component.translatable("qualityofqueso.options.global_sorting_mode"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.global_sorting_mode.description")))
                .binding(GlobalSortingMode.ALPHABETICALLY, () -> client().sorting().globalSortingMode, v -> {
                    if (v.equals(GlobalSortingMode.ALPHABETICALLY)) {
                        client().sorting().currentSortingMode = CurrentSortingMode.ALPHABETICAL;
                    } else if (v.equals(GlobalSortingMode.BY_TAG)) {
                        client().sorting().currentSortingMode = CurrentSortingMode.TAG;
                    } else if (v.equals(GlobalSortingMode.DESCENDING)) {
                        client().sorting().currentSortingMode = CurrentSortingMode.COUNT_DESCENDING;
                    } else if (v.equals(GlobalSortingMode.ASCENDING)) {
                        client().sorting().currentSortingMode = CurrentSortingMode.COUNT_ASCENDING;
                    } else if (v.equals(GlobalSortingMode.CREATIVE_MENU)) {
                        client().sorting().currentSortingMode = CurrentSortingMode.CREATIVE_MENU;
                    }
                    client().sorting().globalSortingMode = v;
                })
                .controller(o -> EnumControllerBuilder.create(o)
                        .enumClass(GlobalSortingMode.class)
                        .formatValue(v -> Component.literal(v.getSerializedName())))
                .build();

        Option<Boolean> useGlobalSortingModeOption = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.use_global_sorting_mode"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.use_global_sorting_mode.description")))
                .binding(false, () -> client().sorting().useGlobalSortingMode, v -> client().sorting().useGlobalSortingMode = v)
                .controller(TickBoxControllerBuilder::create)
                .addListener((controller, event) ->
                        setOptionAvailable(
                                controller,
                                event,
                                globalSortingModeOption
                        )
                )
                .addListener((controller, event) ->
                        setOptionAvailable(
                                event,
                                () -> !controller.pendingValue(),
                                defaultSortingModeOption
                        )
                )
                .build();

        Option<ShowLock> showLockOption = Option.<ShowLock>createBuilder()
                .name(Component.translatable("qualityofqueso.options.show_lock"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.show_lock.description")))
                .binding(ShowLock.SCREEN_ONLY, () -> client().lockedSlots().showLock, v -> client().lockedSlots().showLock = v)
                .controller(o -> EnumControllerBuilder.create(o)
                        .enumClass(ShowLock.class)
                        .formatValue(v -> Component.literal(v.getSerializedName())))
                .build();

        Option<Boolean> lockSoundOption = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.lock_sound"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.lock_sound.description")))
                .binding(true, () -> client().lockedSlots().lockSound, v -> client().lockedSlots().lockSound = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Color> lockedSlotColorOption = Option.<Color>createBuilder()
                .name(Component.translatable("qualityofqueso.options.locked_slots_color"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.locked_slots_color.description")))
                .binding(
                        new Color(ModConstants.DEFAULT_LOCKED_SLOT_COLOR, true),
                        () -> new Color(client().lockedSlots().lockedSlotColor, true),
                        v -> client().lockedSlots().lockedSlotColor = v.getRGB()
                )
                .controller(o -> ColorControllerBuilder.create(o)
                        .allowAlpha(true))
                .build();

        Option<Boolean> preventDroppingOption = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.prevent_dropping"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.prevent_dropping.description")))
                .binding(true, () -> client().lockedSlots().preventDropping, v -> client().lockedSlots().preventDropping = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> hardLockSlotsOption = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.hard_lock_slots"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.hard_lock_slots.description")))
                .binding(false, () -> client().lockedSlots().hardLockSlots, v -> client().lockedSlots().hardLockSlots = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<Boolean> hideLockInventory = Option.<Boolean>createBuilder()
                .name(Component.translatable("qualityofqueso.options.hide_lock_inventory"))
                .description(
                        OptionDescription.createBuilder()
                                .text(Component.translatable("qualityofqueso.options.hide_lock_inventory.description"))
                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/management/inventory_locking.gif?raw=true", "inventory_locking", 150))
                                .build()
                )
                .binding(false, () -> client().display().hideLockInventory, v -> client().display().hideLockInventory = v)
                .controller(TickBoxControllerBuilder::create)
                .build();

        Option<ConstantQuickMoveButton> constantQuickMoveButton = Option.<ConstantQuickMoveButton>createBuilder()
                .name(Component.translatable("qualityofqueso.options.constant_quick_move_button"))
                .description(
                        OptionDescription.createBuilder()
                                .text(Component.translatable("qualityofqueso.options.constant_quick_move_button.description"))
                                .customImage(constantQuickMoving())
                                .build()
                )
                .binding(ConstantQuickMoveButton.WHEN_TOGGLED, () -> client().display().constantQuickMoveButton, v -> client().display().constantQuickMoveButton = v)
                .controller(o -> EnumControllerBuilder.create(o)
                        .enumClass(ConstantQuickMoveButton.class)
                        .formatValue(v -> Component.literal(v.getSerializedName())))
                .build();

        ListOption<String> horizontalButtonLayout = ListOption.<String>createBuilder()
                .name(Component.translatable("qualityofqueso.options.management.button_order.horizontal"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.management.button_order.horiztonal.description")))
                .initial("")
                .controller(StringControllerBuilder::create)
                .binding(
                        ModClientOptions.DEFAULT_HORIZONTAL_BUTTON_LAYOUT,
                        () -> new ArrayList<>(client().management().horizontalButtonLayout),
                        v -> {
                            client().management().horizontalButtonLayout.clear();
                            client().management().horizontalButtonLayout.addAll(v);
                        }
                )
                .minimumNumberOfEntries(client().management().horizontalButtonLayout.size())
                .maximumNumberOfEntries(client().management().horizontalButtonLayout.size())
                .available(client().management().layout.horizontal())
                .collapsed(true)
                .build();

        ListOption<String> verticalButtonLayout = ListOption.<String>createBuilder()
                .name(Component.translatable("qualityofqueso.options.management.button_order.vertical"))
                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.management.button_order.vertical.description")))
                .initial("")
                .controller(StringControllerBuilder::create)
                .binding(
                        ModClientOptions.DEFAULT_VERTICAL_BUTTON_LAYOUT,
                        () -> new ArrayList<>(client().management().verticalButtonLayout),
                        v -> {
                            client().management().verticalButtonLayout.clear();
                            client().management().verticalButtonLayout.addAll(v);
                        }
                )
                .minimumNumberOfEntries(client().management().verticalButtonLayout.size())
                .maximumNumberOfEntries(client().management().verticalButtonLayout.size())
                .available(!client().management().layout.horizontal())
                .collapsed(true)
                .build();

        return ConfigCategory.createBuilder()
                .name(Component.translatable("qualityofqueso.options.title.management"))
                .tooltip(Component.translatable("qualityofqueso.options.management.tooltip"))
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.management.appearance"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.management.appearance.description")))
                                .option(
                                        Option.<Layout>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.layout"))
                                                .description(value -> {
                                                    var builder = OptionDescription.createBuilder()
                                                            .text(Component.translatable("qualityofqueso.options.layout.description"));

                                                    return switch (value) {
                                                        case HORIZONTAL ->
                                                                builder.customImage(yaclImage(configImagesPath("layout_horizontal"), 135)).build();
                                                        case VERTICAL ->
                                                                builder.customImage(yaclImage(configImagesPath("layout_vertical"), 135)).build();
                                                    };
                                                })
                                                .binding(Layout.HORIZONTAL, () -> client().management().layout, v -> client().management().layout = v)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(Layout.class)
                                                        .formatValue(v -> Component.literal(v.getSerializedName())))
                                                .addListener((controller, event) ->
                                                        setOptionAvailable(
                                                                event,
                                                                () -> controller.pendingValue().horizontal(),
                                                                horizontalButtonLayout
                                                        )
                                                )
                                                .addListener((controller, event) ->
                                                        setOptionAvailable(
                                                                event,
                                                                () -> !controller.pendingValue().horizontal(),
                                                                verticalButtonLayout
                                                        )
                                                )
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.play_sounds"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.play_sounds.description")))
                                                .binding(true, () -> client().management().playSounds, v -> client().management().playSounds = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<TouchAndFeel>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.touch_and_feel"))
                                                .description(value -> {
                                                    var builder = OptionDescription.createBuilder()
                                                            .text(Component.translatable("qualityofqueso.options.touch_and_feel.description"));

                                                    if (client().general().theme.vanilla()) {
                                                        return switch (value) {
                                                            case DEFAULT -> builder.customImage(yaclImage(configImagesPath("touch_and_feel_default_vanilla"), 36)).build();
                                                            case WHITE_OUTLINE -> builder.customImage(yaclImage(configImagesPath("touch_and_feel_white_outline_vanilla"), 36)).build();
                                                            case LEGACY -> builder.customImage(yaclImage(configImagesPath("touch_and_feel_legacy_vanilla"), 36)).build();
                                                        };
                                                    } else if (client().general().theme.dark()) {
                                                        return switch (value) {
                                                            case DEFAULT ->
                                                                    builder.customImage(yaclImage(configImagesPath("touch_and_feel_default_dark"), 36)).build();
                                                            case WHITE_OUTLINE ->
                                                                    builder.customImage(yaclImage(configImagesPath("touch_and_feel_white_outline_dark"), 36)).build();
                                                            case LEGACY ->
                                                                    builder.customImage(yaclImage(configImagesPath("touch_and_feel_legacy_dark"), 36)).build();
                                                        };
                                                    } else {
                                                        return builder.customImage(yaclImage(configImagesPath("touch_and_feel_transparent"), 36)).build();
                                                    }
                                                })
                                                .binding(TouchAndFeel.DEFAULT, () -> client().management().touchAndFeel, v -> client().management().touchAndFeel = v)
                                                .available(client().general().theme != Theme.TRANSPARENT)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(TouchAndFeel.class)
                                                        .formatValue(v -> Component.literal(v.getSerializedName())))
                                                .build()
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.management.core_modules"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.management.core_modules.description")))
                                .option(
                                        Option.<Transferring>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.transferring"))
                                                .description(
                                                        OptionDescription.of(
                                                                Component.translatable("qualityofqueso.options.transferring.description",
                                                                        fullKumaKeyMappingAsString(ModKeyMappings.MOVE_TO_CONTAINER),
                                                                        fullKumaKeyMappingAsString(ModKeyMappings.MOVE_TO_INVENTORY)
                                                                )
                                                        )
                                                )
                                                .binding(Transferring.BUTTON_OR_SHORTCUT_KEY, () -> client().management().transferring, v -> client().management().transferring = v)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(Transferring.class)
                                                        .formatValue(v -> Component.literal(v.getSerializedName())))
                                                .build()
                                )
                                .option(
                                        Option.<Sorting>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.sorting"))
                                                .description(
                                                        OptionDescription.of(
                                                                Component.translatable("qualityofqueso.options.sorting.description",
                                                                        fullKumaKeyMappingAsString(ModKeyMappings.SORT)
                                                                )
                                                        )
                                                )
                                                .binding(Sorting.BUTTON_OR_SHORTCUT_KEY, () -> client().sorting().sorting, v -> client().sorting().sorting = v)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(Sorting.class)
                                                        .formatValue(v -> Component.literal(v.getSerializedName())))
                                                .build()
                                )
                                .option(
                                        Option.<QuickDrop>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.quick_drop"))
                                                .description(
                                                        OptionDescription.of(
                                                                Component.translatable("qualityofqueso.options.quick_drop.description",
                                                                        fullKumaKeyMappingAsString(ModKeyMappings.QUICK_DROP)
                                                                )
                                                        )
                                                )
                                                .binding(QuickDrop.SHORTCUT_KEY_ONLY, () -> client().management().quickDrop, v -> client().management().quickDrop = v)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(QuickDrop.class)
                                                        .formatValue(v -> Component.literal(v.getSerializedName())))
                                                .build()
                                )
                                .option(
                                        Option.<Swapping>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.swapping"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(
                                                                        Component.translatable("qualityofqueso.options.swapping.description",
                                                                                fullKumaKeyMappingAsString(ModKeyMappings.SWAP_ITEMS)
                                                                        )
                                                                )
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/management/swapping.gif?raw=true", "swapping", 100))
                                                                .build()
                                                )
                                                .binding(Swapping.OFF, () -> client().management().swapping, v -> client().management().swapping = v)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(Swapping.class)
                                                        .formatValue(v -> Component.literal(v.getSerializedName())))
                                                .build()
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.management.productivity"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.management.productivity.description")))
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.container_filtering"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(Component.translatable("qualityofqueso.options.container_filtering.description"))
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/management/container_filtering.gif?raw=true", "container_filtering", 150))
                                                                .build()
                                                )
                                                .binding(true, () -> client().management().containerFiltering, v -> client().management().containerFiltering = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.inventory_locking"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(
                                                                        ModOptionUtil.serverSideOption(
                                                                                Component.translatable("qualityofqueso.options.inventory_locking.description")
                                                                        )
                                                                )
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/management/inventory_locking.gif?raw=true", "inventory_locking", 150))
                                                                .build()
                                                )
                                                .binding(true, () -> common().inventoryLocking, v -> common().inventoryLocking = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .addListener((event, controller) ->
                                                        setOptionAvailable(
                                                                event,
                                                                controller,
                                                                hideLockInventory
                                                        )
                                                )
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.quick_equip"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(
                                                                        Component.translatable("qualityofqueso.options.quick_equip.description",
                                                                                fullKumaKeyMappingAsString(ModKeyMappings.QUICK_EQUIP)
                                                                        )
                                                                )
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/management/quick_equip.gif?raw=true", "quick_equip", 150))
                                                                .build()
                                                )
                                                .binding(true, () -> client().management().quickEquip, v -> client().management().quickEquip = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.management.moving"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.management.moving.description")))
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.scroll_moving"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(Component.translatable("qualityofqueso.options.scroll_moving.description"))
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/management/singular_moving.gif?raw=true", "scroll_moving", 100))
                                                                .build()
                                                )
                                                .binding(true, () -> client().management().scrollMoving, v -> client().management().scrollMoving = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.ctrl_moving"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(Component.translatable("qualityofqueso.options.ctrl_moving.description"))
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/management/ctrl_moving.gif?raw=true", "ctrl_moving", 101))
                                                                .build()
                                                )
                                                .binding(true, () -> client().management().ctrlMoving, v -> client().management().ctrlMoving = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.half_moving"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(Component.translatable("qualityofqueso.options.half_moving.description"))
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/management/half-_moving.gif?raw=true", "half_moving", 100))
                                                                .build()
                                                )
                                                .binding(true, () -> client().management().halfMoving, v -> client().management().halfMoving = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.constant_quick_moving"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(
                                                                        Component.translatable("qualityofqueso.options.constant_quick_moving.description",
                                                                                fullKumaKeyMappingAsString(ModKeyMappings.TOGGLE_CONSTANT_QUICK_MOVING)
                                                                        )
                                                                )
                                                                .customImage(constantQuickMoving())
                                                                .build()
                                                )
                                                .binding(true, () -> client().management().constantQuickMoving, v -> client().management().constantQuickMoving = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .addListener((event, controller) ->
                                                        setOptionAvailable(
                                                                event,
                                                                controller,
                                                                constantQuickMoveButton
                                                        )
                                                )
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.drag_moving"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.drag_moving.description")))
                                                .binding(true, () -> client().management().dragMoving, v -> client().management().dragMoving = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.management.locked_slots"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.management.locked_slots.description")))
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.lock_slots"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(
                                                                        Component.translatable("qualityofqueso.options.lock_slots.description",
                                                                                fullKumaKeyMappingAsString(ModKeyMappings.LOCK_SLOT)
                                                                        )
                                                                )
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/management/locked_slots.gif?raw=true", "locked_slots", 100))
                                                                .build()
                                                )
                                                .binding(true, () -> client().lockedSlots().lockedSlots, v -> client().lockedSlots().lockedSlots = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .addListener((controller, event) ->
                                                        setOptionsAvailable(
                                                                controller,
                                                                event,
                                                                List.of(
                                                                        showLockOption,
                                                                        lockSoundOption,
                                                                        lockedSlotColorOption,
                                                                        preventDroppingOption,
                                                                        hardLockSlotsOption
                                                                )
                                                        )
                                                )
                                                .build()
                                )
                                .option(
                                        showLockOption
                                )
                                .option(
                                        lockSoundOption
                                )
                                .option(
                                        lockedSlotColorOption
                                )
                                .option(
                                        preventDroppingOption
                                )
                                .option(
                                        hardLockSlotsOption
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.management.display"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.management.display.description")))
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.hide_search_transportables"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(Component.translatable("qualityofqueso.options.hide_search_transportables.description"))
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/searching/transportables.gif?raw=true", "transportables", 100))
                                                                .build()
                                                )
                                                .binding(false, () -> client().display().hideSearchTransportables, v -> client().display().hideSearchTransportables = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.hide_bulk_craft"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(Component.translatable("qualityofqueso.options.hide_bulk_craft.description"))
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/management/bulk_craft.gif?raw=true", "bulk_craft", 150))
                                                                .build()
                                                )
                                                .binding(false, () -> client().display().hideBulkCraft, v -> client().display().hideBulkCraft = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.hide_bulk_trade"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(Component.translatable("qualityofqueso.options.hide_bulk_trade.description"))
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/management/bulk_trade.gif?raw=true", "bulk_trade", 140))
                                                                .build()
                                                )
                                                .binding(false, () -> client().display().hideBulkTrade, v -> client().display().hideBulkTrade = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.safe_bulk"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.safe_bulk.description")))
                                                .binding(true, () -> client().display().safeBulk, v -> client().display().safeBulk = v)
                                                .controller(BooleanControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        hideLockInventory
                                )
                                .option(
                                        Option.<RestoreInventoryArrangementButton>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.restore_arrangement_arrangement_button"))
                                                .description(
                                                        OptionDescription.createBuilder()
                                                                .text(Component.translatable("qualityofqueso.options.restore_inventory_arrangement_button.description"))
                                                                .customImage(yaclGif("https://github.com/Dillon8775/ImageGIFs/blob/qoq/gifs/restore_inventory_arrangement.gif?raw=true", "restore_inventory_arrangement", 150))
                                                                .build()
                                                )
                                                .binding(RestoreInventoryArrangementButton.ONE_TIME_USE, () -> client().display().restoreInventoryArrangement, v -> client().display().restoreInventoryArrangement = v)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(RestoreInventoryArrangementButton.class)
                                                        .formatValue(v -> Component.literal(v.getSerializedName())))
                                                .build()
                                )
                                .option(
                                        constantQuickMoveButton
                                )
                                .option(
                                        Option.<IncludeHotbarButton>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.include_hotbar_button"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.include_hotbar_button.description")))
                                                .binding(IncludeHotbarButton.ALWAYS, () -> client().display().displayIncludeHotbar, v -> client().display().displayIncludeHotbar = v)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(IncludeHotbarButton.class)
                                                        .formatValue(v -> Component.literal(v.getSerializedName())))
                                                .build()
                                )
                                .option(
                                        Option.<FilteringButton>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.filtering_button"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.filtering_button.description")))
                                                .binding(FilteringButton.ALWAYS, () -> client().display().displayFiltering, v -> client().display().displayFiltering = v)
                                                .controller(o -> EnumControllerBuilder.create(o)
                                                        .enumClass(FilteringButton.class)
                                                        .formatValue(v -> Component.literal(v.getSerializedName())))
                                                .build()
                                )
                                .build()
                )
                .group(
                        OptionGroup.createBuilder()
                                .name(Component.translatable("qualityofqueso.options.management.advanced"))
                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.management.advanced.description")))
                                .option(
                                        Option.<Boolean>createBuilder()
                                                .name(Component.translatable("qualityofqueso.options.drag_sorting"))
                                                .description(OptionDescription.of(Component.translatable("qualityofqueso.options.drag_sorting.description")))
                                                .binding(false, () -> client().management().dragSorting, v -> client().management().dragSorting = v)
                                                .controller(TickBoxControllerBuilder::create)
                                                .build()
                                )
                                .option(
                                        defaultSortingModeOption
                                )
                                .option(
                                        useGlobalSortingModeOption
                                )
                                .option(
                                        globalSortingModeOption
                                )
                                .build()
                )
                .group(
                        horizontalButtonLayout
                )
                .group(
                        verticalButtonLayout
                )
                .build();
    }
}