package net.godwand.progression;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

import java.util.function.Supplier;

public final class CardLootModifier extends LootModifier {
    static final Supplier<Codec<CardLootModifier>> CODEC = Suppliers.memoize(() -> RecordCodecBuilder.create(i ->
            codecStart(i).and(CardRule.FIELDS.forGetter(m -> m.rule)).apply(i, CardLootModifier::new)));
    private final CardRule rule;

    CardLootModifier(LootItemCondition[] conditions, CardRule rule) {
        super(conditions);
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
    public Codec<? extends IGlobalLootModifier> codec() { return CODEC.get(); }
}
