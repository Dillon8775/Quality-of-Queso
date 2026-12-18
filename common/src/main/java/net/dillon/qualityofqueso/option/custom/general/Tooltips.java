package net.dillon.qualityofqueso.option.custom.general;

import com.mojang.serialization.Codec;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.minecraft.util.StringRepresentable;

public enum Tooltips implements StringRepresentable {
    DEFAULT(ModConstants.DEFAULT_SERIALIZED_NAME),
    OVERLAY("Overlay"),
    OFF("OFF");

    public static final Codec<Tooltips> CODEC = StringRepresentable.fromEnum(Tooltips::values);
    private final String name;

    Tooltips(final String name) {
        this.name = name;
    }

    public boolean enabled() {
        return this != OFF;
    }

    public boolean ddefault() {
        return this == DEFAULT;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}