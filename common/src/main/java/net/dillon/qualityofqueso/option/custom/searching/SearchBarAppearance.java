package net.dillon.qualityofqueso.option.custom.searching;

import com.mojang.serialization.Codec;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.minecraft.util.StringRepresentable;

public enum SearchBarAppearance implements StringRepresentable {
    DEFAULT(ModConstants.DEFAULT_SERIALIZED_NAME),
    VANILLA(ModConstants.VANILLA_SERIALIZED_NAME),
    BLACK("§8Black");

    public static final Codec<SearchBarAppearance> CODEC = StringRepresentable.fromEnum(SearchBarAppearance::values);
    private final String name;

    SearchBarAppearance(final String name) {
        this.name = name;
    }

    public boolean transparent() {
        return this == DEFAULT;
    }

    public boolean black() {
        return this == BLACK;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}