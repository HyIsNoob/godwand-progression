package net.godwand.progression;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

public final class CardLootModifier extends LootModifier {
    static final MapCodec<CardLootModifier> CODEC = RecordCodecBuilder.mapCodec(i ->
            codecStart(i).and(CardRule.FIELDS.forGetter(m -> m.rule)).apply(i, CardLootModifier::new));
    private final CardRule rule;

    CardLootModifier(LootItemCondition[] conditions, CardRule rule) {
        super(conditions);
        this.rule = rule;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        rule.apply(loot, context);
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() { return CODEC; }
}
