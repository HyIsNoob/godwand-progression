package net.godwand.progression;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * data/&lt;ns&gt;/godwand_boss_drops/*.json: which bosses give which cards. Entities are ids or #tags,
 * so a modpack can point any modded boss at any card. The card goes straight to the killer.
 */
public class BossDrops extends SimpleJsonResourceReloadListener {
    record Drop(List<String> entities, float chance, List<String> cards, ResourceLocation advancement) {}

    private static volatile List<Drop> drops = List.of();

    public BossDrops() { super(new Gson(), "godwand_boss_drops"); }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        List<Drop> next = new ArrayList<>();
        files.forEach((id, json) -> {
            try {
                JsonObject o = GsonHelper.convertToJsonObject(json, id.toString());
                String advancement = GsonHelper.getAsString(o, "requires_advancement", "godwand:root");  // "" = anyone
                next.add(new Drop(strings(o, "entities"), GsonHelper.getAsFloat(o, "chance"), strings(o, "cards"),
                        advancement.isBlank() ? null : ResourceLocation.tryParse(advancement)));
            } catch (RuntimeException e) {
                Progression.LOG.error("Skipping boss drop file {}: {}", id, e.getMessage());
            }
        });
        drops = List.copyOf(next);
    }

    private static List<String> strings(JsonObject o, String key) {
        List<String> out = new ArrayList<>();
        GsonHelper.getAsJsonArray(o, key).forEach(e -> out.add(e.getAsString()));
        return out;
    }

    public static void onDeath(LivingEntity boss, DamageSource source) {
        if (boss.level().isClientSide()) return;
        ServerPlayer killer = source.getEntity() instanceof ServerPlayer p ? p
                : boss.getKillCredit() instanceof ServerPlayer p ? p : null;
        if (killer == null) return;
        for (Drop drop : drops) {
            if (!drop.entities().stream().anyMatch(e -> matches(boss, e))) continue;
            if (drop.advancement() != null && !Progression.hasAdvancement.test(killer, drop.advancement())) continue;
            if (boss.getRandom().nextFloat() >= drop.chance() || drop.cards().isEmpty()) continue;
            ItemStack card = Progression.randomCard(drop.cards(), boss.getRandom());
            if (card.isEmpty()) continue;
            Component name = card.getHoverName();
            if (!killer.getInventory().add(card.copy())) killer.drop(card, false);
            killer.sendSystemMessage(Component.translatable("message.godwand_progression.boss_drop", boss.getDisplayName(), name)
                    .withStyle(ChatFormatting.GOLD));
        }
    }

    private static boolean matches(LivingEntity boss, String entry) {
        if (entry.startsWith("#")) {
            ResourceLocation tag = ResourceLocation.tryParse(entry.substring(1));
            return tag != null && boss.getType().is(TagKey.create(Registries.ENTITY_TYPE, tag));
        }
        return entry.equals(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(boss.getType())));
    }
}
