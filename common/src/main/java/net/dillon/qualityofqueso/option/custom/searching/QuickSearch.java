package net.dillon.qualityofqueso.option.custom.searching;

import com.mojang.serialization.Codec;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.minecraft.util.StringRepresentable;

public enum QuickSearch implements StringRepresentable {
    EVERYWHERE(ModConstants.EVERYWHERE_SERIALiZED_NAME),
    RECIPE_BOOK("§bRecipe Book"),
    SEARCH_BAR("§6Search Bar"),
    CREATIVE_MENU("§2Creative Menu"),
    OFF(ModConstants.OFF_SERIALIZED_NAME);

    public static final Codec<QuickSearch> CODEC = StringRepresentable.fromEnum(QuickSearch::values);
    private final String name;

    QuickSearch(final String name) {
        this.name = name;
    }

    public boolean enabledForAny() {
        return this != OFF && this != CREATIVE_MENU;
    }

    public boolean onForAny() {
        return this == EVERYWHERE;
    }

    public boolean recipeBook() {
        return this == RECIPE_BOOK;
    }

    public boolean searchBar() {
        return this == SEARCH_BAR;
    }

    public boolean canSearchCreativeMenu() {
        return this != OFF && this != RECIPE_BOOK;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}