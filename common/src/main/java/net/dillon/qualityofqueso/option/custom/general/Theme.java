package net.dillon.qualityofqueso.option.custom.general;

import com.mojang.serialization.Codec;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.minecraft.util.StringRepresentable;

import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

public enum Theme implements StringRepresentable {
    VANILLA(ModConstants.VANILLA_SERIALIZED_NAME),
    DARK("Dark"),
    TRUE_DARK("§7True Dark"),
    TRANSPARENT("Transparent");

    public static final Codec<Theme> CODEC = StringRepresentable.fromEnum(Theme::values);
    private final String name;

    Theme(final String name) {
        this.name = name;
    }

    public boolean searchBarTransparent() {
        return client().searching().searchBarAppearance.transparent() || transparent();
    }

    public boolean vanilla() {
        return this == VANILLA;
    }

    public boolean dark() {
        return this == DARK || this == TRUE_DARK;
    }

    public boolean transparent() {
        return this == TRANSPARENT;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}