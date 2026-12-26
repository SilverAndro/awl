package dev.silverandro.awl.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.silverandro.awl.action.Probe;
import dev.silverandro.awl.action.ProbeManager;
import dev.silverandro.awl.action.memory.AwlProbeMemory;
import dev.silverandro.awl.action.memory.TraceLog;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.UUID;
import java.util.concurrent.atomic.LongAdder;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public final class AwlCommands {
    private static final int ALL_PROBES = -1;

    private AwlCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("awl")
                .then(literal("probes").executes(AwlCommands::listProbes))
                .then(literal("data")
                        .then(argument("probe", IntegerArgumentType.integer(1))
                                .then(dataTarget()))
                        .then(literal("all")
                                .then(dataTarget()))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> dataTarget() {
        return literal("target")
                .then(literal("global").executes(ctx -> printGlobal(ctx, probeID(ctx))))
                .then(literal("entity")
                        .then(argument("entity", EntityArgument.entity())
                                .executes(ctx -> printEntity(ctx, probeID(ctx)))))
                .then(literal("block")
                        .then(argument("pos", BlockPosArgument.blockPos())
                                .executes(ctx -> printBlock(ctx, probeID(ctx)))));
    }

    private static int printGlobal(CommandContext<CommandSourceStack> ctx, int probeID) {
        return printData(AwlProbeMemory.globalMemory, probeID, "global", ctx);
    }

    private static int printEntity(CommandContext<CommandSourceStack> ctx, int probeID) {
        try {
            Entity entity = EntityArgument.getEntity(ctx, "entity");
            UUID uuid = entity.getUUID();
            AwlProbeMemory memory = AwlProbeMemory.entityMemory.get(uuid);
            if (memory == null) {
                ctx.getSource().sendFailure(Component.literal("No probe data recorded for entity " + uuid));
                return 0;
            }
            return printData(memory, probeID, "entity " + uuid, ctx);
        } catch (CommandSyntaxException e) {
            ctx.getSource().sendFailure(Component.literal(e.getMessage()));
            return 0;
        }
    }

    private static int printBlock(CommandContext<CommandSourceStack> ctx, int probeID) {
        BlockPos pos = BlockPosArgument.getBlockPos(ctx, "pos");
        AwlProbeMemory memory = AwlProbeMemory.blockMemory.get(pos.asLong());
        if (memory == null) {
            ctx.getSource().sendFailure(Component.literal("No probe data recorded for block " + pos.toShortString()));
            return 0;
        }
        return printData(memory, probeID, "block " + pos.toShortString(), ctx);
    }

    private static int listProbes(CommandContext<CommandSourceStack> ctx) {
        ctx.getSource().sendSuccess(() -> Component.literal("Installed probes:"), false);
        for (var entry : ProbeManager.getInstalledProbesById().int2ObjectEntrySet()) {
            Probe probe = entry.getValue();
            var builder = new StringBuilder()
                    .append("  #").append(entry.getIntKey())
                    .append(": ")
                    .append(probe.getTargetClass())
                    .append('.')
                    .append(probe.getTargetMethod())
                    .append('@')
                    .append(probe.getTargetOffset())
                    .append(" actions:");
            for (var action : probe.getActions()) {
                builder.append(' ').append(action.name());
            }
            ctx.getSource().sendSuccess(() -> Component.literal(builder.toString()), false);
        }
        return Command.SINGLE_SUCCESS;
    }

    /** Resolves the {@code probe} argument; {@code all} becomes {@link #ALL_PROBES}. */
    private static int probeID(CommandContext<CommandSourceStack> ctx) {
        return ctx.getNodes().stream()
                .filter(node -> node.getNode().getName().equals("probe"))
                .findFirst()
                .filter(node -> !(node.getNode() instanceof LiteralCommandNode<CommandSourceStack>))
                .map(node -> IntegerArgumentType.getInteger(ctx, "probe"))
                .orElse(ALL_PROBES);
    }

    private static int printData(AwlProbeMemory memory, int probeID, String label, CommandContext<CommandSourceStack> ctx) {
        ctx.getSource().sendSuccess(() -> Component.literal("Probe data for " + label + ":"), false);
        LongAdder[] counters = memory.hitCounters;
        TraceLog[] callerTraces = memory.callerTraces;
        int printed = 0;

        for (int i = 0; i < counters.length; i++) {
            if (probeID != ALL_PROBES && i != probeID) continue; // Skip iteration if this isnt a probe ID we care about
            LongAdder counter = counters[i];
            TraceLog log = i < callerTraces.length ? callerTraces[i] : null;

            if ((counter == null || counter.sum() == 0) && log == null) continue; // No data

            final int id = i;
            final long hits = counter == null ? 0 : counter.sum();

            if (hits > 0) {
                ctx.getSource().sendSuccess(() -> hitsLine(id, hits), false);
            }

            printed++;

            if (log != null) {
                for (TraceLog.Run run : log.snapshot()) {
                    final TraceLog.Run captured = run;
                    ctx.getSource().sendSuccess(() -> Component.literal("  Caller: " + captured.caller() + " x" + captured.consecutiveHits()), false);
                }
            }
        }

        if (printed == 0) {
            ctx.getSource().sendSuccess(() -> Component.literal("  (no hits recorded)"), false);
        }

        return Command.SINGLE_SUCCESS;
    }

    private static MutableComponent hitsLine(int probeID, long hits) {
        return Component.literal("  #" + probeID + ": " + hits + " hits")
                .withStyle(style -> style.withColor(ChatFormatting.AQUA));
    }
}
