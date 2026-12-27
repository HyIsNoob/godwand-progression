package net.godwand.progression;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;

/**
 * One card pays for one use of a skill the player has not learned. God Wand reports a cast at every
 * commit, so the sub-moves of one use (Block Dominion actions, the Blue/Red/Purple combo, domain moves)
 * fall inside a hold window and cost nothing more.
 */
public final class ScrollUse {
    /** Skills whose one use is a series of casts; each cast keeps the use open. */
    static final Set<String> SESSION = Set.of("block_dominion", "purple", "spatial_path", "ice_domain", "crimson_shrine", "ki");
    static final long SESSION_HOLD = 200, SHOT_HOLD = 20;
    /** World Sphere casts when it starts to gather; God Wand takes the throw click up to 564 ticks later, only while the gate is open.
     *  Its clock follows real time, so the ticks a server runs to catch up after a hitch (up to 40) come on top. */
    static final long KI_HOLD = 620;
    /**
     * God Wand cancels these shots if the gate closes after the cast: Ea until it ends (about 260 ticks), Fuga until its
     * blast ends (45 flight + 14 + 305), Atomic until it detonates (up to 37). Each hold is shorter than the shot plus the
     * next charge, so it never pays for two.
     */
    static final Map<String, Long> LONG_SHOT = Map.of("enuma_elish", 360L, "fuga", 380L, "atomic", 60L);

    private static long hold(String skill) {
        if (skill.equals("ki")) return KI_HOLD;
        return SESSION.contains(skill) ? SESSION_HOLD : LONG_SHOT.getOrDefault(skill, SHOT_HOLD);
    }

    private final Map<String, Long> until = new HashMap<>();

    /** True while the use is open; past its hold, {@code stillUp} (its domain stands) keeps it open one more second. */
    public boolean active(String skill, long now, BooleanSupplier stillUp) {
        Long end = until.get(skill);
        if (end == null) return false;
        if (now <= end) return true;
        if (stillUp.getAsBoolean()) {
            until.put(skill, now + SHOT_HOLD);
            return true;
        }
        until.remove(skill);
        return false;
    }

    /** Records a cast; true if it starts a new use, so one card should be spent. */
    public boolean cast(String skill, long now) {
        boolean fresh = !active(skill, now, () -> false);
        if (fresh || SESSION.contains(skill)) until.put(skill, now + hold(skill));
        return fresh;
    }
}
