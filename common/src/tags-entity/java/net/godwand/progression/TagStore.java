package net.godwand.progression;

import net.minecraft.world.entity.player.Player;

import java.util.Set;
import java.util.stream.Collectors;

/** Learned skills as entity tags ("godwand_progression.<skill>"): saved with the player on every loader, no extra storage. */
final class TagStore implements Progression.Store {
    private static final String PREFIX = Progression.MOD_ID + ".";

    public boolean has(Player player, String skill) { return player.entityTags().contains(PREFIX + skill); }
    public void add(Player player, String skill) { player.addTag(PREFIX + skill); }
    public void remove(Player player, String skill) { player.removeTag(PREFIX + skill); }
    public Set<String> all(Player player) {
        return player.entityTags().stream().filter(t -> t.startsWith(PREFIX)).map(t -> t.substring(PREFIX.length())).collect(Collectors.toSet());
    }
    public void clear(Player player) { all(player).forEach(s -> remove(player, s)); }
    public void copy(Player from, Player to) { all(from).forEach(s -> add(to, s)); }
}
