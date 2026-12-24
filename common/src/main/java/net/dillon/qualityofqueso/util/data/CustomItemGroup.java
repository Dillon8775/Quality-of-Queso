package net.dillon.qualityofqueso.util.data;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.dillon.dillonlib.factory.Factories;
import net.dillon.dillonlib.platform.Platforms;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static net.dillon.dillonlib.task.ClientTasks.executeIfClientPlayer;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.helper.ModHelper.qoqIdentifier;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.customItemGroups;

/**
 * Stores a custom item group.
 */
public class CustomItemGroup {
    private final String name;
    private final String icon;
    private final List<String> items;
    public static boolean PARSING_CUSTOM_ITEM_GROUPS = false;
    public static boolean ERROR_PARSING_FILE = false;
    public static String PARSING_ERROR = "";
    public static final String EXAMPLE_ITEM_GROUP_NAME = "Example Group";
    public static final CustomItemGroup EXAMPLE_ITEM_GROUP = new CustomItemGroup(
            EXAMPLE_ITEM_GROUP_NAME,
            "minecraft:grass_block",
            List.of(
                    "dirt",
                    "minecraft:cobblestone",
                    "diamond_sword[damage=50]",
                    "minecraft:netherite_sword[enchantments={protection:4}]"
            )
    );

    /**
     * Build a custom item group.
     * @param name the name for the item group
     * @param icon the icon for the item group
     * @param items the list of items for the item group (can have components)
     */
    public CustomItemGroup(String name, String icon, List<String> items) {
        this.name = name;
        this.icon = icon;
        this.items = items;
    }

    /**
     * @return the name for this group.
     */
    public String getName() {
        return this.name;
    }

    /**
     * @return the list of items in the group.
     */
    public List<String> getItems() {
        return this.items;
    }

    /**
     * Opens the custom item group file.
     */
    public static Path filePath() {
        return Platforms.getUniversalPlatform().configDir()
                .resolve(ModConstants.DEFAULT_CONFIG_DIR)
                .toFile().toPath()
                .resolve(ModConstants.DEFAULT_CUSTOM_ITEM_GROUPS_CONFIG_FILE_NAME);
    }

    /**
     * @return the list of {@link CustomItemGroup}.
     */
    public static List<CustomItemGroup> getCustomItemGroups() {
        return customItemGroups().customItemGroups;
    }

    /**
     * @return if a custom item group exists.
     */
    public static boolean contains(String name) {
        return groupByName(name) != null;
    }

    /**
     * @return a custom item group by its name.
     */
    public static CustomItemGroup groupByName(String name) {
        for (CustomItemGroup group : getCustomItemGroups()) {
            if (group.getName().equals(name)) {
                return group;
            }
        }

        return null;
    }

    /**
     * Converts the passed item to a raw item (ex. minecraft:diamond)
     */
    private static String convertToRawItem(String itemEntryOrArg) {
        int componentIndex = itemEntryOrArg.indexOf("[");
        if (componentIndex != -1) {
            itemEntryOrArg = itemEntryOrArg.substring(0, componentIndex);
        }

        return Identifier.parse(itemEntryOrArg).toString();
    }

    /**
     * Registers all custom item groups.
     */
    public static void registerCustomItemGroups() {
        if (!modEnabled()) {
            return;
        }

        List<CustomItemGroup> groups = getCustomItemGroups();

        // Register each item group
        for (int i = 0; i < groups.size(); i++) {
            CustomItemGroup customItemGroup = groups.get(i);

            // Don't register the example group
            String groupName = customItemGroup.name;
            if (groupName.equalsIgnoreCase(EXAMPLE_ITEM_GROUP_NAME)) {
                continue;
            }

            // Register the group
            String icon = customItemGroup.icon;
            Factories.registerSimpleItemGroupFactory(
                    qoqIdentifier("qoq_item_group_" + i),
                    Component.literal(groupName),
                    () -> parseIcon(groupName, icon),
                    () -> parseItems(groupName, customItemGroup.getItems())
            );
        }
    }

    /**
     * Parses an icon for a custom item group.
     */
    private static ItemLike parseIcon(String groupName, String icon) {
        String rawIcon = convertToRawItem(icon);
        Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(rawIcon));

        if (item.getDefaultInstance().isEmpty()) {
            executeIfClientPlayer(localPlayer -> localPlayer.sendSystemMessage(
                            Component.translatable("qualityofqueso.custom_item_group_icon_parse_failed", groupName, rawIcon)
                                    .withStyle(ChatFormatting.GOLD)
                    )
            );
            return Items.BARRIER;
        }

        return item;
    }

    /**
     * Parses items from the list of item groups.
     */
    private static List<ItemStack> parseItems(String groupName, List<String> items) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.getConnection() == null) {
            return List.of();
        }

        FeatureFlagSet features = minecraft.level.enabledFeatures();

        ParseContext context = new ParseContext.Simple(
                PermissionSet.ALL_PERMISSIONS,
                minecraft.getConnection().registryAccess(),
                features,
                ValidationWrapper.Provider.IMMEDIATE
        );

        if (items.isEmpty()) {
            executeIfClientPlayer(localPlayer -> localPlayer.sendSystemMessage(
                    Component.translatable("qualityofqueso.custom_item_group_empty", groupName)
                            .withStyle(ChatFormatting.GOLD)
            ));
            return List.of();
        }

        PARSING_CUSTOM_ITEM_GROUPS = true;
        List<ItemStack> stacks = new ArrayList<>();

        for (String item : items) {
            try {
                ItemInput input = ItemArgument.INSTANCE.parse(
                        new StringReader(item),
                        context
                );

                if (stacks.stream().noneMatch(stack -> stack.is(input.item().value()))) {
                    stacks.add(input.createItemStack(1));
                } else {
                    executeIfClientPlayer(localPlayer -> localPlayer.sendSystemMessage(
                                    Component.translatable("qualityofqueso.custom_item_group_duplicate_item_found", groupName, item)
                                            .withStyle(ChatFormatting.RED)
                            )
                    );
                }
            } catch (CommandSyntaxException e) {
                executeIfClientPlayer(localPlayer -> localPlayer.sendSystemMessage(
                                Component.translatable("qualityofqueso.custom_item_group_parse_failed", groupName, item)
                                        .withStyle(ChatFormatting.RED)
                                        .withStyle(
                                                Style.EMPTY
                                                        .withHoverEvent(
                                                                new HoverEvent.ShowText(Component.literal(e.getMessage()))
                                                        )
                                        )
                        )
                );
                ModConstants.LOGGER.error("Failed to parse custom item: {}", item, e);
            }
        }

        PARSING_CUSTOM_ITEM_GROUPS = false;
        return stacks;
    }
}