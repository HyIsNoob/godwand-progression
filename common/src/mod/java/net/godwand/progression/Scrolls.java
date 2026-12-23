package net.godwand.progression;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiPredicate;
import java.util.function.Supplier;

/** Config scrollCasts: a card in the inventory casts its skill once for a player who has not learned it. */
final class Scrolls {
    private Scrolls() {}

    /** Server thread only. */
    private static final Map<Player, ScrollUse> USES = new WeakHashMap<>();
    /** True while this player's domain for the skill stands; filled by SkillGateBridge. */
    static BiPredicate<ServerPlayer, String> domainUp = (p, s) -> false;

    /** Gate side: an open use, or a card to pay for one. */
    static boolean allows(ServerPlayer player, String skill) {
        if (!Progression.scrollCasts.getAsBoolean()) return false;
        ScrollUse use = USES.get(player);
        if (use != null && use.active(skill, player.level().getGameTime(), () -> domainUp.test(player, skill))) return true;
        return slot(player, skill) >= 0;
    }

    /** Cast side: the first cast of a use spends one card. */
    static void onCast(ServerPlayer player, String skill) {
        if (!Progression.scrollCasts.getAsBoolean() || Progression.knows(player, skill)) return;
        if (!USES.computeIfAbsent(player, p -> new ScrollUse()).cast(skill, player.level().getGameTime())) return;
        if (player.getAbilities().instabuild) return;
        int slot = slot(player, skill);
        if (slot < 0) return;
        player.getInventory().getItem(slot).shrink(1);
        Skills.byId(skill).ifPresent(s -> player.displayClientMessage(Component.translatable("message.godwand_progression.scroll_used",
                Progression.skillName(s).copy().withStyle(Progression.color(s.tier()))), true));
    }

    private static int slot(ServerPlayer player, String skill) {
        Supplier<net.minecraft.world.item.Item> card = Progression.CARDS.get(skill);
        if (card == null) return -1;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(card.get())) return i;
        }
        return -1;
    }
}
