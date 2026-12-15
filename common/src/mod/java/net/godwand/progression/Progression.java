package net.godwand.progression;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiPredicate;
import java.util.function.Supplier;

/** Shared state: which skills a player has learned, the card items, and the hooks each loader fills in. */
public final class Progression {
    public static final String MOD_ID = "godwand_progression";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);
    private static final String KEY = MOD_ID;

    /** Card item per skill id, filled by the loader at registration. */
    public static final Map<String, Supplier<Item>> CARDS = new LinkedHashMap<>();
    /** Starting skills from the server config. */
    public static Supplier<List<? extends String>> startingSkills = () -> Skills.DEFAULT_START;
    /** Loader-specific advancement lookup (the API differs between 1.20.1 and 1.21.1). */
    public static BiPredicate<ServerPlayer, ResourceLocation> hasAdvancement = (p, id) -> false;

    private Progression() {}

    public static ResourceLocation id(String path) { return ResourceLocation.tryParse(MOD_ID + ":" + path); }

    private static CompoundTag data(Player player) { return player.getPersistentData().getCompound(KEY); }

    public static boolean knows(Player player, String skill) {
        return startingSkills.get().contains(skill) || data(player).getBoolean(skill);
    }

    public static Set<String> learned(Player player) { return new TreeSet<>(data(player).getAllKeys()); }

    /** True if the skill was new to this player. */
    public static boolean learn(Player player, String skill) {
        if (knows(player, skill)) return false;
        CompoundTag tag = data(player);
        tag.putBoolean(skill, true);
        player.getPersistentData().put(KEY, tag);
        return true;
    }

    public static void forget(Player player, String skill) {
        CompoundTag tag = data(player);
        tag.remove(skill);
        player.getPersistentData().put(KEY, tag);
    }

    public static void reset(Player player) { player.getPersistentData().remove(KEY); }

    /** Learned skills survive death and the return from the End. */
    public static void copy(Player from, Player to) {
        if (from.getPersistentData().contains(KEY)) to.getPersistentData().put(KEY, data(from).copy());
    }

    /** A random card among {@code skills} that exists on this loader (Crimson Shrine has no card on 1.20.1). */
    public static ItemStack randomCard(List<String> skills, net.minecraft.util.RandomSource random) {
        List<String> present = skills.stream().filter(CARDS::containsKey).toList();
        return present.isEmpty() ? ItemStack.EMPTY : card(present.get(random.nextInt(present.size())));
    }

    public static List<Component> tooltip(Skills.Skill skill) {
        return List.of(Component.translatable("tooltip.godwand_progression.tier." + skill.tier().name().toLowerCase(java.util.Locale.ROOT))
                        .withStyle(color(skill.tier())),
                Component.translatable("tooltip.godwand_progression.use").withStyle(ChatFormatting.GRAY));
    }

    public static ItemStack card(String skill) {
        Supplier<Item> item = CARDS.get(skill);
        return item == null ? ItemStack.EMPTY : new ItemStack(item.get());
    }

    public static Component skillName(Skills.Skill skill) {
        return Component.translatable("skill.godwand." + skill.mode());
    }

    public static ChatFormatting color(Skills.Tier tier) {
        return switch (tier) {
            case START -> ChatFormatting.WHITE;
            case RARE -> ChatFormatting.AQUA;
            case EPIC -> ChatFormatting.LIGHT_PURPLE;
            case LEGENDARY -> ChatFormatting.GOLD;
        };
    }
}
