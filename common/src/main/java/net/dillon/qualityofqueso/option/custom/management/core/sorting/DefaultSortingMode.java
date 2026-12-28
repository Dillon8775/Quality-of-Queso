package net.dillon.qualityofqueso.option.custom.management.core.sorting;

import com.mojang.serialization.Codec;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.minecraft.util.StringRepresentable;

public enum DefaultSortingMode implements StringRepresentable {
    ALPHABETICALLY(ModConstants.ALPHABETICALLY_SERIALIZED_NAME),
    BY_TAG(ModConstants.BY_TAG_SERIALIZED_NAME),
    DESCENDING(ModConstants.DESCENDING_SERIALIZED_NAME),
    ASCENDING(ModConstants.ASCENDING_SERIALIZED_NAME),
    CREATIVE_MENU(ModConstants.CREATIVE_MENU_SERIALIZED_NAME);

    public static final Codec<DefaultSortingMode> CODEC = StringRepresentable.fromEnum(DefaultSortingMode::values);
    private final String name;

    DefaultSortingMode(final String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}