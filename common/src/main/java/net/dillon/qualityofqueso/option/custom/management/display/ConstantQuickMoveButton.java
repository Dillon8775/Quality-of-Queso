package net.dillon.qualityofqueso.option.custom.management.display;

import com.mojang.serialization.Codec;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.minecraft.util.StringRepresentable;

public enum ConstantQuickMoveButton implements StringRepresentable {
    WHEN_TOGGLED("§6When Toggled"),
    ALWAYS(ModConstants.ALWAYS_SERIALIZED_NAME);

    public static final Codec<ConstantQuickMoveButton> CODEC = StringRepresentable.fromEnum(ConstantQuickMoveButton::values);
    private final String name;

    ConstantQuickMoveButton(final String name) {
        this.name = name;
    }

    public boolean always() {
        return this == ALWAYS;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}