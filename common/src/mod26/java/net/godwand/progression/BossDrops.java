package net.godwand.progression;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * data/&lt;ns&gt;/godwand_boss_drops/*.json: which bosses give which cards. Entities are ids or #tags,
 * so a modpack can point any modded boss at any card. The card goes straight to the killer.
 */
public class BossDrops extends SimpleJsonResourceReloadListener<BossDrops.Drop> {
    public record Drop(List<String> entities, float chance, List<String> cards, Optional<String> requiresAdvancement) {
        static final Codec<Drop> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.listOf().fieldOf("entities").forGetter(Drop::entities),
                Codec.FLOAT.fieldOf("chance").forGetter(Drop::chance),
                Codec.STRING.listOf().fieldOf("cards").forGetter(Drop::cards),
                Codec.STRING.optionalFieldOf("requires_advancement").forGetter(Drop::requiresAdvancement)
        ).apply(i, Drop::new));

        /** null when the file sets "requires_advancement": "" (anyone can get the card). */
        Identifier advancement() {
            String id = requiresAdvancement.orElse("godwand:root");
            return id.isBlank() ? null : Identifier.tryParse(id);
        }
    }

    private static volatile List<Drop> drops = List.of();

    public BossDrops() { super(Drop.CODEC, FileToIdConverter.json("godwand_boss_drops")); }

    @Override
    protected void apply(Map<Identifier, Drop> files, ResourceManager manager, ProfilerFiller profiler) {
        drops = List.copyOf(files.values());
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
            if (!killer.getInventory().add(card.copy())) killer.level().addFreshEntity(new ItemEntity(killer.level(), killer.getX(), killer.getY(), killer.getZ(), card));
            killer.sendSystemMessage(Component.translatable("message.godwand_progression.boss_drop", boss.getDisplayName(), name)
                    .withStyle(ChatFormatting.GOLD));
        }
    }

    private static boolean matches(LivingEntity boss, String entry) {
        if (entry.startsWith("#")) {
            Identifier tag = Identifier.tryParse(entry.substring(1));
            return tag != null && boss.getType().builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, tag));
        }
        return entry.equals(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(boss.getType())));
    }
}
