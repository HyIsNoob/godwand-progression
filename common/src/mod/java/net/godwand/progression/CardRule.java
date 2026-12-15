package net.godwand.progression;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.List;

/**
 * One chest loot rule from a datapack: on a matching loot table, add one of {@code cards} with {@code chance}.
 * The loader wraps it in a global loot modifier, so it covers modded structures and Lootr chests.
 */
public record CardRule(List<String> tables, List<String> exclude, float chance, List<String> cards, TablePattern pattern) {
    public static final MapCodec<CardRule> FIELDS = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.listOf().fieldOf("tables").forGetter(CardRule::tables),
            Codec.STRING.listOf().optionalFieldOf("exclude", List.of()).forGetter(CardRule::exclude),
            Codec.floatRange(0, 1).fieldOf("chance").forGetter(CardRule::chance),
            Codec.STRING.listOf().fieldOf("cards").forGetter(CardRule::cards)
    ).apply(i, CardRule::of));

    public static CardRule of(List<String> tables, List<String> exclude, float chance, List<String> cards) {
        return new CardRule(tables, exclude, chance, cards, new TablePattern(tables, exclude));
    }

    public void apply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (cards.isEmpty() || !pattern.matches(String.valueOf(context.getQueriedLootTableId()))) return;
        if (context.getRandom().nextFloat() >= chance) return;
        ItemStack card = Progression.randomCard(cards, context.getRandom());
        if (!card.isEmpty()) loot.add(card);
    }
}
