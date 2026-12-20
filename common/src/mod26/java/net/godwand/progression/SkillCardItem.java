package net.godwand.progression;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Right-click to learn the skill for good. Duplicates stay in hand to trade. */
public final class SkillCardItem extends Item {
    public final Skills.Skill skill;

    public SkillCardItem(Skills.Skill skill, Properties properties) {
        super(properties.stacksTo(16));
        this.skill = skill;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.godwand_progression.card", Progression.skillName(skill))
                .withStyle(Progression.color(skill.tier()));
    }

    @Override
    public boolean isFoil(ItemStack stack) { return skill.tier() == Skills.Tier.LEGENDARY; }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        Component name = Progression.skillName(skill).copy().withStyle(Progression.color(skill.tier()));
        if (!Progression.learn(player, skill.id())) {
            ((ServerPlayer) player).sendSystemMessage(Component.translatable("message.godwand_progression.known", name), true);
            return InteractionResult.FAIL;
        }
        if (!player.getAbilities().instabuild) stack.shrink(1);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1f, 1.2f);
        ((ServerPlayer) player).sendSystemMessage(Component.translatable("message.godwand_progression.learned", name), false);
        return InteractionResult.CONSUME;
    }
}
