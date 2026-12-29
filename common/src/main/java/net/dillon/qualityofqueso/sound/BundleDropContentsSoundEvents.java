package net.dillon.qualityofqueso.sound;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * Sounds for {@link SoundEvents#BUNDLE_DROP_CONTENTS}.
 */
public enum BundleDropContentsSoundEvents {
    ITEMS_DROPPED(ModSoundEvents.BundleDropContents.ITEMS_DROPPED);

    private final SoundEvent sound;

    BundleDropContentsSoundEvents(final SoundEvent sound) {
        this.sound = sound;
    }

    public SoundEvent sound() {
        return this.sound;
    }
}