package net.dillon.qualityofqueso.option.custom.management.locked_slots;

import com.mojang.serialization.Codec;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.minecraft.util.StringRepresentable;

public enum ShowLock implements StringRepresentable {
    SCREENS_ONLY("§6Screens Only"),
    HUD_ONLY("§bHUD Only"),
    EVERYWHERE("§aEverywhere"),
    OFF(ModConstants.OFF_SERIALIZED_NAME);

    public static final Codec<ShowLock> CODEC = StringRepresentable.fromEnum(ShowLock::values);
    private final String name;

    ShowLock(final String name) {
        this.name = name;
    }

    public boolean inScreens() {
        return this == EVERYWHERE || this == SCREENS_ONLY;
    }

    public boolean inHud() {
        return this == EVERYWHERE || this == HUD_ONLY;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}