package net.godwand.progression;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Every God Wand skill that has a card. The id is GodWandSkill.name() lowercased; mode is the wand's mode index. */
public final class Skills {
    private Skills() {}

    public enum Tier { START, RARE, EPIC, LEGENDARY }

    public record Skill(String id, int mode, Tier tier) {}

    public static final List<Skill> ALL = List.of(
            new Skill("spatial_path", 0, Tier.START),
            new Skill("stone_cannon", 4, Tier.START),
            new Skill("singularity", 1, Tier.RARE),
            new Skill("earth_drill", 2, Tier.RARE),
            new Skill("supernova", 3, Tier.EPIC),
            new Skill("fuga", 6, Tier.EPIC),
            new Skill("silent_gate", 7, Tier.EPIC),
            new Skill("block_dominion", 9, Tier.EPIC),
            new Skill("sword_rain", 10, Tier.EPIC),
            new Skill("atomic", 5, Tier.LEGENDARY),
            new Skill("purple", 8, Tier.LEGENDARY),
            new Skill("ice_domain", 11, Tier.LEGENDARY),
            new Skill("crimson_shrine", 12, Tier.LEGENDARY),
            new Skill("enuma_elish", 13, Tier.LEGENDARY),
            new Skill("ki", 14, Tier.LEGENDARY));

    public static final List<String> DEFAULT_START = List.of("spatial_path", "stone_cannon");

    public static Optional<Skill> byId(String id) {
        String key = id == null ? "" : id.toLowerCase(Locale.ROOT);
        return ALL.stream().filter(s -> s.id().equals(key)).findFirst();
    }

    public static boolean isId(Object id) {
        return id instanceof String s && byId(s).isPresent();
    }
}
