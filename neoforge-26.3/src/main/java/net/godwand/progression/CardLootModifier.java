package net.godwand.progression;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.Optional;

public final class CardLootModifier extends LootModifier {
    static final MapCodec<CardLootModifier> CODEC = RecordCodecBuilder.mapCodec(i ->
            codecStart(i).and(CardRule.FIELDS.forGetter(m -> m.rule)).apply(i, CardLootModifier::new));
    private final CardRule rule;

    CardLootModifier(Optional<Holder<LootItemCondition>> condition, int priority, CardRule rule) {
        super(condition, priority);
        this.rule = rule;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (rule.cards().isEmpty() || !rule.pattern().matches(String.valueOf(context.getQueriedLootTableId()))) return loot;
        if (context.getRandom().nextFloat() >= rule.chance()) return loot;
        ItemStack card = Progression.randomCard(rule.cards(), context.getRandom());
        if (!card.isEmpty()) loot.add(card);
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() { return CODEC; }
}
