package net.godwand.progression;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.Set;

/** Forge/NeoForge persistent data, the storage 1.0.0 shipped with; kept so existing worlds keep their skills. */
final class PersistentStore implements Progression.Store {
    private static final String KEY = Progression.MOD_ID;

    private static CompoundTag data(Player player) { return player.getPersistentData().getCompound(KEY); }
    private static void save(Player player, CompoundTag tag) { player.getPersistentData().put(KEY, tag); }

    public boolean has(Player player, String skill) { return data(player).getBoolean(skill); }
    public void add(Player player, String skill) { CompoundTag t = data(player); t.putBoolean(skill, true); save(player, t); }
    public void remove(Player player, String skill) { CompoundTag t = data(player); t.remove(skill); save(player, t); }
    public Set<String> all(Player player) { return Set.copyOf(data(player).getAllKeys()); }
    public void clear(Player player) { player.getPersistentData().remove(KEY); }
    public void copy(Player from, Player to) { if (from.getPersistentData().contains(KEY)) save(to, data(from).copy()); }
}
