package net.dillon.qualityofqueso.helper;

import net.dillon.dillonlib.platform.Platforms;
import net.dillon.dillonlib.platform.info.ModInfo;
import net.dillon.dillonlib.util.TickValue;
import net.dillon.qualityofqueso.option.custom.management.core.sorting.CurrentSortingMode;
import net.dillon.qualityofqueso.timer.Alarm;
import net.dillon.qualityofqueso.timer.Stopwatch;
import net.dillon.qualityofqueso.timer.Timer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.nio.file.Path;
import java.util.*;
import java.util.List;
import java.util.stream.Stream;

import static net.dillon.qualityofqueso.helper.ModHelper.qoqIdentifier;

/**
 * Constant values for Quality of Queso.
 */
public class ModConstants {
    public static final String MOD_ID = "qualityofqueso";
    // Common constants
    public static final String NETWORK_VERSION = "1";
    public static final ModInfo MOD_INFO = ModInfo.create(
            MOD_ID,
            "quality-of-queso",
            Component.translatable("qualityofqueso"),
            ChatFormatting.GOLD
    );
    public static final Logger LOGGER = LoggerFactory.getLogger("Quality of Queso");

    // Links
    public static final String RESOURCE_PACK_TEMPLATE = "https://1drv.ms/f/c/dde4bd527f59679e/IgAnwmEFKQchQ727NndBW9D9AbeVC4Jl8CuXTXMQ_CWUorw?e=Q5gEW0";
    public static final String GITHUB_ISSUES = "https://github.com/Dillon8775/Quality-of-Queso/issues";

    // Static variables
    public static int RENDERED_BUTTONS = 0;
    public static int MOVE_AMOUNT = 1;
    public static boolean INTERACTED_WITH_MINECART_CONTAINER = false;
    public static Container CURRENT_CONTAINER = null;
    public static final String BUTTON_OR_SHORTCUT_KEY_SERIALIZED_NAME = "§bButton §r§oor §r§6Shortcut Key";
    public static final String SHORTCUT_KEY_ONLY_SERIALIZED_NAME = "§6Shortcut Key Only";
    public static final String DEFAULT_SERIALIZED_NAME = "Default";
    public static final String ALWAYS_SERIALIZED_NAME = "§aAlways";
    public static final String EVERYWHERE_SERIALiZED_NAME = "§aEverywhere";
    public static final String ENABLED_SERIALiZED_NAME = "§aEnabled";
    public static final String OFF_SERIALIZED_NAME = "OFF";
    public static final String VANILLA_SERIALIZED_NAME = "Vanilla";
    public static final String ALPHABETICALLY_SERIALIZED_NAME = "§aAlphabetically";
    public static final String BY_TAG_SERIALIZED_NAME = "§bBy Tag";
    public static final String DESCENDING_SERIALIZED_NAME = "§cDescending";
    public static final String ASCENDING_SERIALIZED_NAME = "§2Ascending";
    public static final String CREATIVE_MENU_SERIALIZED_NAME = "§aC§br§5e§6a§7t§di§ev§9e§r§f Menu";
    public static final String INFINITY_SYMBOL = "∞";
    public static boolean SHOWN_BETA_TOAST = false;
    public static boolean ALARM_TRIGGERED;
    public static List<Timer> TIMERS = new ArrayList<>();
    public static List<Stopwatch> STOPWATCHES = new ArrayList<>();
    public static List<Alarm> ALARMS = new ArrayList<>();

    // Static variables for management button layout lists
    public static final String TRANSFER_CONTAINER_BUTTON_SERIALIZED_NAME = "Transfer Container Button";
    public static final String TRANSFER_INVENTORY_BUTTON_SERIALIZED_NAME = "Transfer Inventory Button";
    public static final String LOCK_INVENTORY_BUTTON_SERIALIZED_NAME = "Lock Inventory Button";
    public static final String RESTORE_INVENTORY_LAYOUT_BUTTON_SERIALIZED_NAME = "Restore Inventory Layout Button";
    public static final String INCLUDE_HOTBAR_BUTTON_SERIALIZED_NAME = "Include Hotbar Button";
    public static final String CONSTANT_QUICK_MOVE_BUTTON_SERIALIZED_NAME = "Constant Quick Move Button";
    public static final String FILTERING_BUTTON_SERIALIZED_NAME = "Filtering Button";
    public static final String SORT_BUTTON_SERIALIZED_NAME = "Sort Button";
    public static final String BULK_CRAFT_BUTTON_SERIALIZED_NAME = "Bulk Craft Button";
    public static final String QUICK_DROP_BUTTON_SERIALIZED_NAME = "Quick Drop Button";
    public static final String SWAP_BUTTON_SERIALIZED_NAME = "Swap Button";
    public static final String SEARCH_TRANSPORTABLES_BUTTON_SERIALIZED_NAME = "Search Transportables Button";
    public static final String CLEAR_EXCLUDED_SLOTS_BUTTON_SERIALIZED_NAME = "Clear Excluded Slots Button";

    // Variables for management reference
    public static boolean SEARCHING_TRANSPORTABLES = true;
    public static boolean SAVING_EXCLUDED_SLOTS = false;

    // Button names and paths
    public static final String TRANSFER_INVENTORY_BUTTON_NAME = "transfer_inventory";
    public static final String TRANSFER_CONTAINER_BUTTON_NAME = "transfer_container";
    public static final String QUICK_DROP_BUTTON_NAME = "quick_drop";
    public static final String MOVE_ONE_PATH = "singular_moving/move_one";

    // Cooldowns
    public static final int DEFAULT_LOCKED_SLOT_SOUND_COOLDOWN = 3;
    public static int LOCKED_SLOT_SOUND_COOLDOWN = DEFAULT_LOCKED_SLOT_SOUND_COOLDOWN;
    public static final int DEFAULT_SORT_SOUND_COOLDOWN = 2;
    public static int SORT_SOUND_COOLDOWN = DEFAULT_SORT_SOUND_COOLDOWN;
    public static final int DEFAULT_TRACKED_CONTAINER_COOLDOWN = 2;
    public static int TRACKED_CONTAINER_COOLDOWN = DEFAULT_TRACKED_CONTAINER_COOLDOWN;
    public static final int DEFAULT_PENDING_CURSOR_SWAP = new TickValue(2).toTicksSeconds();
    public static int PENDING_CURSOR_SWAP = DEFAULT_PENDING_CURSOR_SWAP;
    public static final int DEFAULT_ALARM_TRIGGERED_COOLDOWN = 5;
    public static int ALARM_TRIGGERED_COOLDOWN = DEFAULT_ALARM_TRIGGERED_COOLDOWN;
    public static final int DEFAULT_ONE_SECOND_PASSED_COOLDOWN = 20;
    public static int ONE_SECOND_PASSED = DEFAULT_ONE_SECOND_PASSED_COOLDOWN;

    // Other global variables
    public static Map<Integer, Set<Integer>> SAVED_EXCLUDED_SLOTS = new HashMap<>();
    public static CurrentSortingMode GLOBAL_SORTING_MODE;
    public static boolean DIED;

    // Default Minecraft sprites
    public static final Identifier SEARCH_TEXTURE = Identifier.withDefaultNamespace("icon/search");

    // Armor status sprites
    public static final Identifier ARMOR_HOTBAR = qoqIdentifier("armor_status/armor_hotbar");
    public static final Identifier ARMOR_HOTBAR_TRUE_DARK = qoqIdentifier("armor_status/armor_hotbar_true_dark");

    // Indicator sprites
    public static final Identifier BUNDLE = qoqIdentifier("indicator/bundle");
    public static final Identifier BOW = qoqIdentifier("indicator/bow");
    public static final Identifier BOW_1 = qoqIdentifier("indicator/bow_1");
    public static final Identifier BOW_2 = qoqIdentifier("indicator/bow_2");
    public static final Identifier BOW_ARROW = qoqIdentifier("indicator/bow_arrow");
    public static final Identifier BOW_ARROW_1 = qoqIdentifier("indicator/bow_arrow_1");
    public static final Identifier BOW_ARROW_2 = qoqIdentifier("indicator/bow_arrow_2");
    public static final Identifier BOW_SPECTRAL_ARROW = qoqIdentifier("indicator/bow_spectral_arrow");
    public static final Identifier BOW_SPECTRAL_ARROW_1 = qoqIdentifier("indicator/bow_spectral_arrow_1");
    public static final Identifier BOW_SPECTRAL_ARROW_2 = qoqIdentifier("indicator/bow_spectral_arrow_2");
    public static final Identifier BOW_TIPPED_ARROW = qoqIdentifier("indicator/bow_tipped_arrow");
    public static final Identifier BOW_TIPPED_ARROW_1 = qoqIdentifier("indicator/bow_tipped_arrow_1");
    public static final Identifier BOW_TIPPED_ARROW_2 = qoqIdentifier("indicator/bow_tipped_arrow_2");
    public static final Identifier BOW_TIPPED_ARROW_OVERLAY = qoqIdentifier("indicator/bow_tipped_arrow_overlay");
    public static final Identifier CROSSBOW = qoqIdentifier("indicator/crossbow");
    public static final Identifier CROSSBOW_ARROW = qoqIdentifier("indicator/crossbow_arrow");
    public static final Identifier CROSSBOW_SPECTRAL_ARROW = qoqIdentifier("indicator/crossbow_spectral_arrow");
    public static final Identifier CROSSBOW_TIPPED_ARROW = qoqIdentifier("indicator/crossbow_tipped_arrow");
    public static final Identifier CROSSBOW_FIREWORK = qoqIdentifier("indicator/crossbow_firework");

    // Slot overlay sprites
    public static final String LOCKED_SLOT_TEXTURE = "slot_overlays/locked_slot";
    public static final Identifier SELECTED_RECIPE = qoqIdentifier("slot_overlays/selected_recipe");
    public static final Identifier SLOT_CRITICAL = qoqIdentifier("slot_overlays/slot_critical");
    public static final Identifier SLOT_LOW = qoqIdentifier("slot_overlays/slot_low");
    public static final Identifier SLOT_AVERAGE = qoqIdentifier("slot_overlays/slot_average");
    public static final Identifier SLOT_DECENT = qoqIdentifier("slot_overlays/slot_decent");
    public static final Identifier SLOT_GOOD = qoqIdentifier("slot_overlays/slot_good");
    public static final Identifier SLOT_LOCKED = qoqIdentifier("slot_overlays/slot_locked");

    // Widget sprites
    public static final Identifier CHEESE_WHEEL_TEXTURE = qoqIdentifier("widget/logo");
    public static final Identifier ENABLED_TEXTURE = qoqIdentifier("widget/enabled");
    public static final Identifier DISABLED_TEXTURE = qoqIdentifier("widget/disabled");
    public static final Identifier MOVEMENT_AND_INTERACTIONS = qoqIdentifier("widget/movement_and_interactions");
    public static final Identifier PROFILE_BASE = qoqIdentifier("widget/profile/profile_base");
    public static final Identifier PROFILE_BASIC = qoqIdentifier("widget/profile/basic");
    public static final Identifier PROFILE_INVENTORY_MACHINIST = qoqIdentifier("widget/profile/inventory_machinist");
    public static final Identifier PROFILE_PVP = qoqIdentifier("widget/profile/pvp");
    public static final Identifier PROFILE_EXPLORER = qoqIdentifier("widget/profile/explorer");
    public static final Identifier PROFILE_TECHNICALIST = qoqIdentifier("widget/profile/technicalist");
    public static final Identifier PAUSE_TEXTURE = qoqIdentifier("widget/pause");
    public static final Identifier PLAY_TEXTURE = qoqIdentifier("widget/play");
    public static final Identifier ADD_TEXTURE = qoqIdentifier("widget/add");
    public static final Identifier ALARM = qoqIdentifier("widget/alarm");
    public static final Identifier TIMER = qoqIdentifier("widget/timer");
    public static final Identifier STOPWATCH = qoqIdentifier("widget/stopwatch");
    public static final Identifier OPEN_SCREENSHOTS_DIRECTORY = qoqIdentifier("widget/screenshots");
    public static final Identifier OPEN_WORLD_DIRECTORY = qoqIdentifier("widget/world_folder");
    public static final Identifier OPEN_CONFIG_DIRECTORY = qoqIdentifier("widget/config_folder");
    public static final Identifier ENDER_CHEST = qoqIdentifier("widget/ender_chest");
    public static final Identifier ITEM_FRAME_SEARCH = qoqIdentifier("widget/item_frame_search");

    // Config constants
    public static final String DEFAULT_CONFIG_DIR = "qualityofqueso";
    public static final String DEFAULT_CLIENT_CONFIG_FILE_NAME = "client.json";
    public static final String DEFAULT_COMMON_CONFIG_FILE_NAME = "common.json";
    public static final String DEFAULT_MIXIN_CONFIG_FILE_NAME = "mixins.json";
    public static final String DEFAULT_CONTAINER_DATA_FILE_NAME = "container_data.json";
    public static final String DEFAULT_LOCKED_CONTAINER_SLOTS_FILE_NAME = "locked_container_slots.json";
    public static final String DEFAULT_LOCKED_PLAYER_SLOTS_FILE_NAME = "locked_player_slots.json";
    public static final String DEFAULT_CUSTOM_ITEM_GROUPS_CONFIG_FILE_NAME = "custom_item_groups.json";
    public static final Path CONFIG_DIR = Platforms.getUniversalPlatform().configDir().resolve(DEFAULT_CONFIG_DIR)
            .toFile().toPath();
    public static final Path BACKUP_CONFIG_DIR = CONFIG_DIR.resolve("backups");
    public static final List<String> CONTAINER_DATA_CONFIGS = List.of(
            DEFAULT_CONTAINER_DATA_FILE_NAME,
            DEFAULT_LOCKED_CONTAINER_SLOTS_FILE_NAME,
            DEFAULT_LOCKED_PLAYER_SLOTS_FILE_NAME
    );
    public static final List<String> CONFIGS = Stream.concat(
            Stream.of(
                    DEFAULT_CLIENT_CONFIG_FILE_NAME,
                    DEFAULT_COMMON_CONFIG_FILE_NAME,
                    DEFAULT_MIXIN_CONFIG_FILE_NAME,
                    DEFAULT_CUSTOM_ITEM_GROUPS_CONFIG_FILE_NAME
            ),
            CONTAINER_DATA_CONFIGS.stream()
    ).toList();

    // HUD constants
    public static double PLAYER_FALL_DISTANCE;
    public static boolean SHOULD_WARN_OF_ELYTRA;
    public static boolean CAN_ACTUALLY_RENDER_ARMOR_HOTBAR;
    public static final int[] ARMOR_TIMERS = new int[4];
    public static final ItemStack[] LAST_ARMOR_STACKS = new ItemStack[4];

    // Shulker state constants
    public static final String SORTING_MODE = "sorting_mode";
    public static final String FILTERING_MODE = "filtering_mode";
    public static final String TAG_FILTERED = "tag_filtered";
    public static final String LOCKED = "locked";
    public static final String FILTER_ITEMS = "filter_items";
    public static final String LOCKED_SLOTS = "locked_slots";

    // Default colors
    public static final int SOFT_GREEN = new Color(0x94FF97).getRGB();
    public static final int DEFAULT_TRANSPARENT_SEARCH_BAR_TEXT_COLOR = -12566464;
    public static final int DEFAULT_LOCKED_SLOT_COLOR = 1721803007;
    public static final int DEFAULT_MATCHING_ITEMS_COLOR = 1882627894;
    public static final int TAG_COLOR = 0x7FFFFF;
    public static final int ITEM_COLOR = 0x96FFB7;
    public static final int COPPER_COLOR = 0xE77C56;
    public static final int MATCH_CASE_COLOR = 0xC4FFD7;
    public static final int EXCLUDE_COLOR = 0xFF4242;
}