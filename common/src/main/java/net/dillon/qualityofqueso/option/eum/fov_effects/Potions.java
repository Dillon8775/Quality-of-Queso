package net.dillon.qualityofqueso.option.eum.fov_effects;

import com.mojang.serialization.Codec;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.minecraft.util.StringRepresentable;

public enum Potions implements StringRepresentable {
    ENABLED(ModConstants.ENABLED_SERIALiZED_NAME),
    NON_BEACON("§bNon-Beacon"),
    OFF(ModConstants.OFF_SERIALIZED_NAME);

    public static final Codec<Potions> CODEC = StringRepresentable.fromEnum(Potions::values);
    private final String name;

    Potions(final String name) {
        this.name = name;
    }

    public boolean enabled() {
        return this != OFF;
    }

    public boolean nonBeacon() {
        return this == NON_BEACON;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}