package net.godwand.progression;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

/** /godwand_progress unlock|lock|reset|list for admins. */
public final class ProgressCommands {
    private ProgressCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("godwand_progress").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("unlock").then(Commands.argument("players", EntityArgument.players()).then(skillArg(true))))
                .then(Commands.literal("lock").then(Commands.argument("players", EntityArgument.players()).then(skillArg(false))))
                .then(Commands.literal("reset").then(Commands.argument("players", EntityArgument.players()).executes(c -> {
                    Collection<ServerPlayer> players = EntityArgument.getPlayers(c, "players");
                    players.forEach(Progression::reset);
                    c.getSource().sendSuccess(() -> Component.translatable("command.godwand_progression.reset", players.size()), true);
                    return players.size();
                })))
                .then(Commands.literal("list").then(Commands.argument("players", EntityArgument.players()).executes(c -> {
                    for (ServerPlayer p : EntityArgument.getPlayers(c, "players"))
                        c.getSource().sendSuccess(() -> Component.translatable("command.godwand_progression.list",
                                p.getDisplayName(), String.join(", ", Skills.ALL.stream().map(Skills.Skill::id).filter(id -> Progression.knows(p, id)).toList())), false);
                    return 1;
                }))));
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> skillArg(boolean unlock) {
        return Commands.argument("skill", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(Stream.concat(Stream.of("all"), Skills.ALL.stream().map(Skills.Skill::id)), b))
                .executes(c -> change(c, unlock));
    }

    private static int change(CommandContext<CommandSourceStack> c, boolean unlock) throws CommandSyntaxException {
        String arg = StringArgumentType.getString(c, "skill");
        List<String> ids = arg.equals("all") ? Skills.ALL.stream().map(Skills.Skill::id).toList()
                : Skills.byId(arg).map(s -> List.of(s.id())).orElse(List.of());
        if (ids.isEmpty()) {
            c.getSource().sendFailure(Component.translatable("command.godwand_progression.unknown", arg));
            return 0;
        }
        Collection<ServerPlayer> players = EntityArgument.getPlayers(c, "players");
        for (ServerPlayer p : players)
            for (String id : ids) { if (unlock) Progression.learn(p, id); else Progression.forget(p, id); }
        c.getSource().sendSuccess(() -> Component.translatable(unlock ? "command.godwand_progression.unlocked"
                : "command.godwand_progression.locked", arg, players.size()), true);
        return players.size();
    }
}
