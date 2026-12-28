package net.dillon.qualityofqueso.option.custom.management.display;

import com.mojang.serialization.Codec;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.util.data.CachedInventorySlot;
import net.minecraft.util.StringRepresentable;

import static net.dillon.dillonlib.task.ClientTasks.getLocalPlayer;
import static net.dillon.qualityofqueso.helper.ManagementHelper.isInventoryScreen;

public enum RestoreInventoryArrangementButton implements StringRepresentable {
    ALWAYS(ModConstants.ALWAYS_SERIALIZED_NAME),
    ONE_TIME_USE("§6One-Time Use"),
    OFF(ModConstants.OFF_SERIALIZED_NAME);

    public static final Codec<RestoreInventoryArrangementButton> CODEC = StringRepresentable.fromEnum(RestoreInventoryArrangementButton::values);
    private final String name;

    RestoreInventoryArrangementButton(final String name) {
        this.name = name;
    }

    public boolean allowed() {
        if (this == OFF || !isInventoryScreen() || !CachedInventorySlot.cachedListMatchesInventory(getLocalPlayer())) {
            return false;
        }

        return this != ONE_TIME_USE || ModConstants.DIED;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}