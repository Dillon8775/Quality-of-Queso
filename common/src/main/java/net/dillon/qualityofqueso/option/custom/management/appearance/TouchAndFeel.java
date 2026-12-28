package net.dillon.qualityofqueso.option.custom.management.appearance;

import com.mojang.serialization.Codec;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.minecraft.util.StringRepresentable;

public enum TouchAndFeel implements StringRepresentable {
    DEFAULT(ModConstants.DEFAULT_SERIALIZED_NAME),
    WHITE_OUTLINE("White Outline"),
    LEGACY("§7Legacy");

    public static final Codec<Layout> CODEC = StringRepresentable.fromEnum(Layout::values);
    private final String name;

    TouchAndFeel(final String name) {
        this.name = name;
    }

    public boolean whiteOutline() {
        return this == WHITE_OUTLINE;
    }

    public boolean legacy() {
        return this == LEGACY;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}