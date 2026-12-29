package net.dillon.qualityofqueso.sound;

import net.dillon.dillonlib.annotation.Dill;
import net.dillon.dillonlib.annotation.DillEnv;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import static net.dillon.qualityofqueso.helper.ModHelper.qoqIdentifier;

/**
 * All sounds for {@code Quality of Queso.}
 */
@Dill(env = DillEnv.COMMON)
public class ModSoundEvents {

    public static final SoundEvent SLOT_LOCKED = create("management.slot_locked");
    public static final SoundEvent SLOT_UNLOCKED = create("management.slot_unlocked");

    /**
     * Creates a sound event, without registering it.
     * <p>Do not register these. Registered sounds are synced to joining players, which kicks anyone who doesn't have the mod installed.
     * Unregistered sounds are sent by their id instead, so players without the mod simply won't hear them.</p>
     */
    private static SoundEvent create(String id) {
        return SoundEvent.createVariableRangeEvent(qoqIdentifier("qualityofqueso." + id));
    }

    /**
     * Item moved specific sounds (associated with {@link SoundEvents#BUNDLE_INSERT}.
     */
    public static class BundleInsert {
        public static final SoundEvent PICKUP_FILTER_ITEM = create("bundle_insert.pickup_filter_item");
        public static final SoundEvent PLACE_FILTER_ITEM = create("bundle_insert.place_filter_item");
        public static final SoundEvent REMOVE_FILTER_ITEM = create("bundle_insert.remove_filter_item");
        public static final SoundEvent OPENED_FILTER_SCREEN = create("bundle_insert.opened_filter_screen");
        public static final SoundEvent CLOSED_FILTER_SCREEN = create("bundle_insert.closed_filter_screen");
        public static final SoundEvent CONTAINER_FILTERED = create("bundle_insert.container_filtered");
        public static final SoundEvent CONTAINER_UNFILTERED = create("bundle_insert.container_unfiltered");
        public static final SoundEvent ITEMS_SWAPPED = create("bundle_insert.items_swapped");
        public static final SoundEvent ITEMS_SORTED = create("bundle_insert.items_sorted");
        public static final SoundEvent ITEMS_MOVED = create("bundle_insert.items_moved");
    }

    /**
     * Drop-specific sounds (associated with {@link SoundEvents#BUNDLE_DROP_CONTENTS}.
     */
    public static class BundleDropContents {
        public static final SoundEvent ITEMS_DROPPED = create("bundle_drop_contents.items_dropped");
    }

    /**
     * Rejected-specific sounds (associated with {@link SoundEvents#BUNDLE_INSERT_FAIL}.
     */
    public static class BundleInsertFail {
        public static final SoundEvent MOVE_REJECTED = create("bundle_insert_fail.move_rejected");
        public static final SoundEvent SWAP_REJECTED = create("bundle_insert_fail.swap_rejected");
        public static final SoundEvent SORT_REJECTED = create("bundle_insert_fail.sort_rejected");
        public static final SoundEvent DROP_REJECTED = create("bundle_insert_fail.drop_rejected");
    }

    /**
     * Sort-specific sounds (associated with {@link SoundEvents#BUNDLE_REMOVE_ONE}.
     */
    public static class BundleRemoveOne {
        public static final SoundEvent SINGLE_MOVE = create("bundle_remove_one.single_move");
        public static final SoundEvent SORT_MODE_CHANGED = create("bundle_remove_one.sort_mode_changed");
        public static final SoundEvent FILTER_MODE_CHANGED = create("bundle_remove_one.filter_mode_changed");
        public static final SoundEvent ITEMS_MOVED = create("bundle_remove_one.items_moved");
    }

    /**
     * Other sounds.
     */
    public static class Other {
        public static final SoundEvent ELYTRA_ALARM_RINGING = create("other.elytra_alarm_ringing");
        public static final SoundEvent ARMOR_DING_DINGING = create("other.armor_ding_dinging");
        public static final SoundEvent ALARM_RINGING = create("other.alarm_ringing");
        public static final SoundEvent ITEM_FRAMES_FOUND = create("other.item_frames_found");
        public static final SoundEvent ITEM_FRAMES_GLOW_REMOVED = create("other.item_frames_glow_removed");
        public static final SoundEvent ITEM_FRAME_SEARCH_FAILED = create("other.item_frame_search_failed");
        public static final SoundEvent MOB_HIT = create("other.mob_hit");
        public static final SoundEvent ENTITY_KILLED = create("other.entity_killed");
        public static final SoundEvent FILE_OPENED = create("other.file_opened");
    }
}