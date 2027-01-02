package net.dillon.qualityofqueso.option.custom.management.display;

import com.mojang.serialization.Codec;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.util.data.DeathLayoutHistory;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Nullable;

import static net.dillon.dillonlib.task.ClientTasks.getLocalPlayer;
import static net.dillon.qualityofqueso.helper.ManagementHelper.isInventoryScreen;

public enum RestoreInventoryArrangementButton implements StringRepresentable {
    ONE_TIME_USE("§6One-Time Use"),
    ALWAYS(ModConstants.ALWAYS_SERIALIZED_NAME),
    OFF(ModConstants.OFF_SERIALIZED_NAME);

    public static final Codec<RestoreInventoryArrangementButton> CODEC = StringRepresentable.fromEnum(RestoreInventoryArrangementButton::values);
    private final String name;

    RestoreInventoryArrangementButton(final String name) {
        this.name = name;
    }

    public boolean allowed() {
        LocalPlayer player = getLocalPlayer();
        return player != null && isInventoryScreen() && findLayout(player) != null;
    }

    /**
     * @return the layout that the button would restore, or {@code null} if there is none.
     */
    public @Nullable DeathLayoutHistory.Match findLayout(LocalPlayer player) {
        return this == OFF ? null : DeathLayoutHistory.findBest(player, this == ALWAYS);
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}