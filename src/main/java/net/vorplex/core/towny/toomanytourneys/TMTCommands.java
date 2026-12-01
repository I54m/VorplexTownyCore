package net.vorplex.core.towny.toomanytourneys;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.entity.Player;

public class TMTCommands {

    public static final LiteralCommandNode<CommandSourceStack> COMMAND_NODE = Commands.literal("toggletourneys")
            .requires(ctx -> ctx.getSender() instanceof Player
                    && ctx.getSender().hasPermission("vorplexcore.towny.tmt.toggle"))
            .executes(TMTCommands::toggle)
            .build();

    private static int toggle(final CommandContext<CommandSourceStack> ctx) {
        final Player player = (Player) ctx.getSource().getSender();

        if (TMTUtils.toggle(player)) {
            player.sendRichMessage("<gray>Tournament messages hidden.");
        } else {
            player.sendRichMessage("<green>Tournament messages shown.");
        }
        return Command.SINGLE_SUCCESS;
    }
}