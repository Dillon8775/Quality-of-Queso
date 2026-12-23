package net.dillon.qualityofqueso.widget.management.toggleable;

import net.dillon.qualityofqueso.helper.ModConstants;
import net.dillon.qualityofqueso.widget.management.ManagementParams;
import net.dillon.qualityofqueso.widget.management.ManagementSprites;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

import static net.dillon.qualityofqueso.widget.management.ManagementSprites.basic;
import static net.dillon.qualityofqueso.widget.management.ManagementSprites.managementIdentifier;

/**
 * A management button to restore the player's last known inventory arrangement before their last death..
 */
public class RestoreInventoryArrangementButton extends ToggleableButton {

    public RestoreInventoryArrangementButton(ManagementParams params) {
        super(params, b -> params.managementEvents().sortingEvents().restoreLastKnownInventoryArrangement());
    }

    @Override
    public void playDownSound(SoundManager manager) {
    }

    @Override
    protected boolean toggle() {
        return ModConstants.DIED;
    }

    @Override
    protected ManagementSprites getManagementSprites() {
        return basic(managementIdentifier("restore_inventory_arrangement"));
    }

    @Override
    protected Component getDefaultTooltip() {
        return Component.translatable("qualityofqueso.gui.restore_inventory_arrangement");
    }
}