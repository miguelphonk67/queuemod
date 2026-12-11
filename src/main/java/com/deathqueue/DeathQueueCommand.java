package com.deathqueue;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * /deathqueue add eliminado <numero>
 * /deathqueue add pasa
 * /deathqueue status
 * /deathqueue clear
 */
public final class DeathQueueCommand {

    private DeathQueueCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("deathqueue")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("add")
                        .then(Commands.literal("eliminado")
                                .then(Commands.argument("number", IntegerArgumentType.integer(0))
                                        .executes(ctx -> addEliminado(ctx,
                                                IntegerArgumentType.getInteger(ctx, "number")))))
                        .then(Commands.literal("pasa")
                                .executes(DeathQueueCommand::addPasa)))
                .then(Commands.literal("status")
                        .executes(DeathQueueCommand::status))
                .then(Commands.literal("clear")
                        .executes(DeathQueueCommand::clear)));
    }

    private static int addEliminado(CommandContext<CommandSourceStack> ctx, int number) {
        return report(ctx, SoundQueue.addEliminado(number));
    }

    private static int addPasa(CommandContext<CommandSourceStack> ctx) {
        return report(ctx, SoundQueue.addPasa());
    }

    private static int report(CommandContext<CommandSourceStack> ctx, int ahead) {
        if (ahead < 0) {
            ctx.getSource().sendFailure(Component.literal("[DeathQueue] Cola llena, secuencia descartada."));
            return 0;
        }
        ctx.getSource().sendSuccess(
                () -> Component.literal("[DeathQueue] En cola. Secuencias por delante: " + ahead), false);
        return 1;
    }

    private static int status(CommandContext<CommandSourceStack> ctx) {
        int waiting = SoundQueue.waiting();
        boolean playing = SoundQueue.playing();
        ctx.getSource().sendSuccess(
                () -> Component.literal("[DeathQueue] Sonando: " + playing + " | En espera: " + waiting), false);
        return waiting;
    }

    private static int clear(CommandContext<CommandSourceStack> ctx) {
        SoundQueue.clear();
        ctx.getSource().sendSuccess(() -> Component.literal("[DeathQueue] Cola vaciada."), false);
        return 1;
    }
}
