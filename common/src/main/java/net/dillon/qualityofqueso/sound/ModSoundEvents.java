package net.dillon.qualityofqueso.sound;

import net.dillon.dillonlib.annotation.Dill;
import net.dillon.dillonlib.annotation.DillEnv;
import net.minecraft.sounds.SoundEvent;

import static net.dillon.qualityofqueso.helper.ModHelper.qoqIdentifier;

/**
 * All sounds for {@code Quality of Queso.}
 */
@Dill(env = DillEnv.COMMON)
public class ModSoundEvents {

    public static final SoundEvent SLOT_LOCKED = create("slot_locked");
    public static final SoundEvent SLOT_UNLOCKED = create("slot_unlocked");
    public static final SoundEvent BUNDLE_INSERT = create("bundle_insert");
    public static final SoundEvent BUNDLE_INSERT_FAIL = create("bundle_insert_fail");
    public static final SoundEvent BUNDLE_DROP_CONTENTS = create("bundle_drop_contents");
    public static final SoundEvent BUNDLE_REMOVE_ONE = create("bundle_remove_one");
    public static final SoundEvent DING = create("ding");
    public static final SoundEvent ENTITY_KILLED = create("entity_killed");
    public static final SoundEvent ITEM_FRAME_SEARCH_CLEAR = create("item_frame_search_clear");
    public static final SoundEvent ITEM_FRAME_SEARCH_FAILED = create("item_frame_search_failed");

    /**
     * Creates a sound event, without registering it.
     */
    private static SoundEvent create(String id) {
        return SoundEvent.createVariableRangeEvent(qoqIdentifier("qualityofqueso." + id));
    }
}