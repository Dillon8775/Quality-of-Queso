package net.dillon.qualityofqueso.option.custom.management;

import com.mojang.serialization.Codec;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.util.data.CachedInventorySlot;
import net.minecraft.util.StringRepresentable;

import static net.dillon.dillonlib.task.ClientTasks.getLocalPlayer;
import static net.dillon.qualityofqueso.helper.ManagementHelper.isInventoryScreen;

public enum RestoreInventoryArrangement implements StringRepresentable {
    ALWAYS(ModConstants.ALWAYS_SERIALIZED_NAME),
    ONE_TIME_USE("§bOne-Time Use"),
    OFF(ModConstants.OFF_SERIALIZED_NAME);

    public static final Codec<RestoreInventoryArrangement> CODEC = StringRepresentable.fromEnum(RestoreInventoryArrangement::values);
    private final String name;

    RestoreInventoryArrangement(final String name) {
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