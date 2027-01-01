package net.dillon.qualityofqueso.option;

import net.dillon.dillonlib.client.util.DebugTextAlignment;
import net.dillon.dillonlib.util.TickValue;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.option.custom.fov.Bows;
import net.dillon.qualityofqueso.option.custom.fov.Potions;
import net.dillon.qualityofqueso.option.custom.general.Theme;
import net.dillon.qualityofqueso.option.custom.general.Tooltips;
import net.dillon.qualityofqueso.option.custom.hud.ArmorStatus;
import net.dillon.qualityofqueso.option.custom.hud.ItemCounter;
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
import net.dillon.qualityofqueso.option.custom.management.stored.FilteringMode;
import net.dillon.qualityofqueso.option.custom.management.stored.LockInventory;
import net.dillon.qualityofqueso.option.custom.misc.ElytraAlarm;
import net.dillon.qualityofqueso.option.custom.searching.QuickSearch;
import net.dillon.qualityofqueso.option.custom.searching.SearchBarAppearance;
import net.dillon.qualityofqueso.option.custom.searching.SearchBarPosition;
import net.dillon.qualityofqueso.util.data.Profile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.dillon.qualityofqueso.helper.ModConstants.*;

/**
 * Client-side options, only loaded on client side.
 */
public class ModClientOptions {
    public static final List<String> DEFAULT_HORIZONTAL_BUTTON_LAYOUT = List.of(
            LOCK_INVENTORY_BUTTON_SERIALIZED_NAME,
            SORT_BUTTON_SERIALIZED_NAME,
            INCLUDE_HOTBAR_BUTTON_SERIALIZED_NAME,
            RESTORE_INVENTORY_LAYOUT_BUTTON_SERIALIZED_NAME,
            SWAP_BUTTON_SERIALIZED_NAME,
            TRANSFER_CONTAINER_BUTTON_SERIALIZED_NAME,
            TRANSFER_INVENTORY_BUTTON_SERIALIZED_NAME,
            FILTERING_BUTTON_SERIALIZED_NAME,
            QUICK_DROP_BUTTON_SERIALIZED_NAME,
            BULK_CRAFT_BUTTON_SERIALIZED_NAME,
            CONSTANT_QUICK_MOVE_BUTTON_SERIALIZED_NAME,
            SEARCH_TRANSPORTABLES_BUTTON_SERIALIZED_NAME,
            CLEAR_EXCLUDED_SLOTS_BUTTON_SERIALIZED_NAME
    );
    public static final List<String> DEFAULT_VERTICAL_BUTTON_LAYOUT = List.of(
            LOCK_INVENTORY_BUTTON_SERIALIZED_NAME,
            TRANSFER_INVENTORY_BUTTON_SERIALIZED_NAME,
            TRANSFER_CONTAINER_BUTTON_SERIALIZED_NAME,
            SORT_BUTTON_SERIALIZED_NAME,
            INCLUDE_HOTBAR_BUTTON_SERIALIZED_NAME,
            FILTERING_BUTTON_SERIALIZED_NAME,
            QUICK_DROP_BUTTON_SERIALIZED_NAME,
            SWAP_BUTTON_SERIALIZED_NAME,
            BULK_CRAFT_BUTTON_SERIALIZED_NAME,
            CONSTANT_QUICK_MOVE_BUTTON_SERIALIZED_NAME,
            SEARCH_TRANSPORTABLES_BUTTON_SERIALIZED_NAME,
            CLEAR_EXCLUDED_SLOTS_BUTTON_SERIALIZED_NAME,
            RESTORE_INVENTORY_LAYOUT_BUTTON_SERIALIZED_NAME
    );
    public static final ClientOptionsHandler INSTANCE = new ClientOptionsHandler();

    private final GeneralOptions generalOptions = new GeneralOptions();
    private final SearchingOptions searchingOptions = new SearchingOptions();
    private final ManagementOptions managementOptions = new ManagementOptions();
    private final SortingOptions sortingOptions = new SortingOptions();
    private final LockedSlotOptions lockedSlotOptions = new LockedSlotOptions();
    private final DisplayOptions displayOptions = new DisplayOptions();
    private final HudOptions hudOptions = new HudOptions();
    private final GuiOptions guiOptions = new GuiOptions();
    private final ItemCounterOptions itemCounterOptions = new ItemCounterOptions();
    private final ElytraAlarmOptions elytraAlarmOptions = new ElytraAlarmOptions();
    private final DingAndAlarmOptions dingAndAlarmOptions = new DingAndAlarmOptions();
    private final EnhancedDurabilityTooltipOptions enhancedDurabilityTooltipOptions = new EnhancedDurabilityTooltipOptions();
    private final VisualTimeOptions visualTimeOptions = new VisualTimeOptions();
    private final FogOptions fogOptions = new FogOptions();
    private final FovEffectOptions fovEffectOptions = new FovEffectOptions();
    private final MiscellaneousOptions miscellaneousOptions = new MiscellaneousOptions();
    private Mutable mutable = new Mutable();

    public GeneralOptions general() {
        return this.generalOptions;
    }

    public SearchingOptions searching() {
        return this.searchingOptions;
    }

    public ManagementOptions management() {
        return this.managementOptions;
    }

    public SortingOptions sorting() {
        return this.sortingOptions;
    }

    public LockedSlotOptions lockedSlots() {
        return this.lockedSlotOptions;
    }

    public DisplayOptions display() {
        return this.displayOptions;
    }

    public HudOptions hud() {
        return this.hudOptions;
    }

    public GuiOptions gui() {
        return this.guiOptions;
    }

    public ItemCounterOptions itemCounter() {
        return this.itemCounterOptions;
    }

    public ElytraAlarmOptions elytraAlarm() {
        return this.elytraAlarmOptions;
    }

    public DingAndAlarmOptions dingsAndAlarms() {
        return this.dingAndAlarmOptions;
    }

    public EnhancedDurabilityTooltipOptions enhancedDurabilityTooltips() {
        return this.enhancedDurabilityTooltipOptions;
    }

    public VisualTimeOptions visualTime() {
        return this.visualTimeOptions;
    }

    public FogOptions fog() {
        return this.fogOptions;
    }

    public FovEffectOptions fovEffects() {
        return this.fovEffectOptions;
    }

    public MiscellaneousOptions misc() {
        return this.miscellaneousOptions;
    }

    public Mutable mutable() {
        return this.mutable;
    }

    public void setMutable(Mutable mutable) {
        this.mutable = mutable;
    }

    public static class GeneralOptions {
        public Tooltips tooltips = Tooltips.DEFAULT;
        public Theme theme = Theme.VANILLA;
        public boolean proTips = true;
    }

    public static class SearchingOptions {
        public boolean containerSearching = true;
        public boolean inventorySearching = true;
        public QuickSearch quickSearch = QuickSearch.EVERYWHERE;
        public boolean saveSearchText = true;

        public SearchBarPosition searchBarPosition = SearchBarPosition.OVERLAY;
        public SearchBarAppearance searchBarAppearance = SearchBarAppearance.DEFAULT;
        public int searchBarTextColor = DEFAULT_TRANSPARENT_SEARCH_BAR_TEXT_COLOR;
        public boolean underlineText = false;

        public int itemFrameSearchRadius = 150;
        public int itemFrameSearchGlowDuration = 0;
    }

    /**
     * @return the glow duration.
     */
    public static TickValue getGlowDuration() {
        return ClientOptionInstances.searching().itemFrameSearchGlowDuration == 0
                ? new TickValue(0)
                : new TickValue(ClientOptionInstances.searching().itemFrameSearchGlowDuration);
    }

    /**
     * @return the formatted glow duration.
     */
    public static String getFormattedGlowDuration(int timer) {
        return new TickValue(timer).formattedFromTick();
    }

    public static class ManagementOptions {
        // Appearance
        public Layout layout = Layout.HORIZONTAL;
        public boolean playSounds = true;
        public TouchAndFeel touchAndFeel = TouchAndFeel.DEFAULT;

        // Core modules
        public Transferring transferring = Transferring.BUTTON_OR_SHORTCUT_KEY;
        public QuickDrop quickDrop = QuickDrop.SHORTCUT_KEY_ONLY;
        public Swapping swapping = Swapping.OFF;

        // Productivity
        public boolean containerFiltering = true;
        public LockInventory lockInventory = LockInventory.UNLOCKED;
        public boolean quickEquip = true;

        // Moving
        public boolean constantQuickMoving = true;
        public boolean scrollMoving = true;
        public boolean ctrlMoving = true;
        public boolean halfMoving = true;
        public boolean dragMoving = true;

        // Advanced
        public boolean dragSorting = false;

        // Button layouts
        public List<String> horizontalButtonLayout = new ArrayList<>(DEFAULT_HORIZONTAL_BUTTON_LAYOUT);
        public List<String> verticalButtonLayout = new ArrayList<>(DEFAULT_VERTICAL_BUTTON_LAYOUT);
    }

    /**
     * @return if move-matching behavior is enabled.
     */
    public boolean isFiltering() {
        return this.mutable.cachedFilteringMode.matchingOrCurrentStacks();
    }

    /**
     * @return if fill current stacks behavior is enabled.
     */
    public boolean isFillingCurrentStacks() {
        return this.mutable.cachedFilteringMode == FilteringMode.CURRENT_STACKS;
    }

    /**
     * Cycles filtering mode for the combined filtering button.
     */
    public void cycleFilteringMode() {
        this.mutable.cachedFilteringMode = switch (this.mutable.cachedFilteringMode) {
            case NONE -> FilteringMode.MATCHING;
            case MATCHING -> FilteringMode.CURRENT_STACKS;
            case CURRENT_STACKS -> FilteringMode.NONE;
        };
    }

    /**
     * Cycles locked inventory modes.
     */
    public void cycleLockedInventoryMode() {
        this.managementOptions.lockInventory = switch (this.managementOptions.lockInventory) {
            case UNLOCKED -> LockInventory.LOCKED;
            case LOCKED -> LockInventory.SOFT_LOCKED;
            case SOFT_LOCKED -> LockInventory.UNLOCKED;
        };
    }

    /**
     * @return if user should constantly be quick moving.
     */
    public boolean isConstantQuickMoving() {
        return this.managementOptions.constantQuickMoving && this.mutable.isConstantQuickMoving;
    }

    /**
     * Toggles constant quick moving.
     */
    public void toggleConstantQuickMoving() {
        this.mutable.isConstantQuickMoving = !this.mutable.isConstantQuickMoving;
    }

    public static class SortingOptions {
        public Sorting sorting = Sorting.BUTTON_OR_SHORTCUT_KEY;
        public CurrentSortingMode currentSortingMode = CurrentSortingMode.ALPHABETICAL;

        public DefaultSortingMode defaultSortingMode = DefaultSortingMode.ALPHABETICALLY;
        public boolean useGlobalSortingMode = false;
        public GlobalSortingMode globalSortingMode = GlobalSortingMode.ALPHABETICALLY;
    }

    public static class LockedSlotOptions {
        public boolean lockedSlots = true;
        public ShowLock showLock = ShowLock.SCREENS_ONLY;
        public boolean lockSound = true;
        public int lockedSlotColor = DEFAULT_LOCKED_SLOT_COLOR;
        public boolean preventDropping = true;
        public boolean hardLockSlots = false;
    }

    public static class DisplayOptions {
        public boolean hideSearchTransportables = false;
        public boolean hideBulkCraft = false;
        public boolean hideBulkTrade = false;
        public boolean safeBulk = true;
        public boolean hideLockInventory = false;
        public RestoreInventoryArrangementButton restoreInventoryArrangement = RestoreInventoryArrangementButton.ONE_TIME_USE;
        public ConstantQuickMoveButton constantQuickMoveButton = ConstantQuickMoveButton.WHEN_TOGGLED;
        public IncludeHotbarButton displayIncludeHotbar = IncludeHotbarButton.ALWAYS;
        public FilteringButton displayFiltering = FilteringButton.ALWAYS;
    }

    public static class HudOptions {
        public ArmorStatus armorStatus = ArmorStatus.ALWAYS;
        public boolean armorHotbar = true;
        public boolean emptySlots = true;
        public boolean highlightArmor = true;

        public boolean animations = true;
        public double animationTime = 1.5;

        public boolean coloredHighlighting = true;
        public boolean warningIndicators = true;
        public double displayTime = 4.0;

        public int[] armorStatusPosition = new int[]{0, 0};
        public int otherElementsY = 0;
    }

    public static class GuiOptions {
        public boolean enchantmentHelper = true;
        public boolean enhancedCursor = true;
        public boolean quickGuiExit = true;

        public boolean recipeNavigator = true;
        public boolean noRecipeBookShift = false;
        public boolean autoCloseRecipeBook = false;

        public boolean highlightMatchingItems = true;
        public int matchingItemsColor = DEFAULT_MATCHING_ITEMS_COLOR;

        public boolean antiRageQuit = false;
        public int antiRageCooldown = 10;
        public boolean forceAntiRageQuit = false;
    }

    public static class ItemCounterOptions {
        public ItemCounter itemCounter = ItemCounter.STACKS;
        public boolean countContainers = true;
        public boolean countEnderChest = false;
        public boolean onlyCountMatchingItems = false;

        public boolean arrowCounter = true;
        public boolean countAllArrows = true;
        public boolean onlyShowArrowCounter = false;
        public boolean alwaysShowArrowCounter = false;
        public boolean indicators = true;

        public boolean displayOnThrow = true;
        public boolean displayOnPickup = true;
        public boolean displayTotalWithStacks = false;

        public int[] itemCounterPosition = new int[]{0, 0};
        public boolean moveItemCounterOver = true;
    }

    public static class ElytraAlarmOptions {
        public ElytraAlarm elytraAlarm = ElytraAlarm.ENABLED;
        public int minFallDistance = 20;
        public int soundDelayTicks = 1;
        public List<String> blacklistedItems = new ArrayList<>(List.of(
                "minecraft:mace",
                "minecraft:wind_charge",
                "minecraft:ender_pearl",
                "minecraft:water_bucket",
                "minecraft:powder_snow_bucket"
        ));
    }

    public static class DingAndAlarmOptions {
        public boolean armorDing = true;
        public boolean mobHitDing = true;
        public int minMobHitDingDistance = 15;

        public boolean alarmSounds = true;
        public boolean showTimeUntilAlarmSounds = false;
        public boolean msForStopwatches = true;
    }

    public static class EnhancedDurabilityTooltipOptions {
        public boolean enhancedDurabilityTooltips = true;
        public boolean showDamageValue = true;
        public boolean showPercentage = false;
        public boolean showDot = false;
    }

    public static class VisualTimeOptions {
        public boolean overrideClientTime = false;
        public boolean displayVisualClock = true;
        public int[] visualClockPosition = new int[]{0, 0};
        public int visualTime = 0;
        public int visualTimeSpeed = 0;
        public boolean syncLocalTime = false;
    }

    public static class FogOptions {
        public boolean allFog = true;
        public boolean overworldFog = true;
        public boolean netherFog = true;

        public int overworldFogIntensity = 100;
        public int netherFogIntensity = 100;
    }

    public static class FovEffectOptions {
        public boolean lockFov = false;

        public boolean toggleSprinting = true;
        public int sprintingEffect = 100;

        public Bows bows = Bows.ENABLED;
        public Potions potions = Potions.ENABLED;
        public boolean flying = true;
        public boolean fluids = true;
    }

    public static class MiscellaneousOptions {
        // User-Accessible
        public boolean repositionBulkCraftButton = true;
        public boolean perpendicularQuickMoving = false;
        public boolean preventEFromTyping = true;
        public boolean searchInventory = true;
        public boolean operatorItemsTab = true;
        public boolean betaWarning = true;
        public boolean serverWarnings = true;
        public boolean ignoreFabricTags = false;

        // Other
        public boolean msForLocalTime = false;
        public boolean redArmorTint = false;
        public boolean darkerOverlay = false;
        public DebugTextAlignment debugTextAlignment = DebugTextAlignment.AUTO;
    }

    public static class Mutable {
        // Searching
        public boolean pinnedQuery = false;
        public String pinnedText = "";
        public String savedItemFrameSearchText = "";
        public String savedCreativeMenuText = "";

        // Management
        public boolean isIncludingHotbar = true;
        public boolean isBulkTrading = false;
        public boolean isBulkCrafting = false;
        public boolean isConstantQuickMoving = false;
        public FilteringMode cachedFilteringMode = FilteringMode.NONE;

        // Other
        public Profile lastSelectedProfile = Profile.BASIC;
        public boolean welcomed = false;
        public List<String> blacklistedServers = new ArrayList<>();
        public String[] bannedServers = new String[]{
                "hypixel"
        };
        public Map<String, Long> levelPlaytimes = new HashMap<>();
    }

    public static class ClientOptionsHandler extends ModBaseOptionsHandler<ModClientOptions> {

        protected ClientOptionsHandler() {
            super(ModConstants.DEFAULT_CLIENT_CONFIG_FILE_NAME);
        }

        @Override
        protected ModClientOptions createDefault() {
            return new ModClientOptions();
        }

        @Override
        protected Class<ModClientOptions> getConfigClass() {
            return ModClientOptions.class;
        }
    }
}