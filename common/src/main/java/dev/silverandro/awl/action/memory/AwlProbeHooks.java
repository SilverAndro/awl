package dev.silverandro.awl.action.memory;

import dev.silverandro.awl.action.ProbeManager;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.core.BlockPos;

import java.util.UUID;
import java.util.concurrent.atomic.LongAdder;

/**
 * @deprecated Do not invoke methods from this class. This class exists ONLY for dynamically injected probes into the game code.
 * If you need to disable or enable probes you go through {@link ProbeManager}
 */
@Deprecated
@SuppressWarnings("DeprecatedIsStillUsed")
public final class AwlProbeHooks {
    private AwlProbeHooks() {}

    private static final IntOpenHashSet disabledProbes = new IntOpenHashSet();

    private static final StackWalker WALKER = StackWalker.getInstance(
            StackWalker.Option.RETAIN_CLASS_REFERENCE
    );

    public static void disableProbe(int probeID) {
        disabledProbes.add(probeID);
    }

    public static void enableProbe(int probeID) {
        disabledProbes.remove(probeID);
    }

    public static void countHit(int probeID) {
        if (!disabledProbes.contains(probeID)) recordHit(AwlProbeMemory.globalMemory, probeID);
    }

    public static void countHit(UUID uuid, int probeID) {
        if (!disabledProbes.contains(probeID)) recordHit(AwlProbeMemory.ofContext(uuid), probeID);
    }

    public static void countHit(BlockPos blockPos, int probeID) {
        if (!disabledProbes.contains(probeID)) recordHit(AwlProbeMemory.ofContext(blockPos), probeID);
    }

    private static void recordHit(AwlProbeMemory memory, int probeID) {
        LongAdder[] counters = memory.hitCounters;
        if (probeID >= counters.length || counters[probeID] == null) {
            memory.prepareMemory(probeID);
            counters = memory.hitCounters;
        }
        counters[probeID].increment();
    }

    public static void traceCaller(int probeID) {
        if (!disabledProbes.contains(probeID)) {
            String caller = WALKER.walk(stream ->
                    stream.skip(2)
                            .findFirst()
                            .map(TraceLog::formatFrame)
                            .orElse("UNKNOWN")
            );

            recordCaller(AwlProbeMemory.globalMemory, probeID, caller);
        }
    }

    private static void recordCaller(AwlProbeMemory memory, int probeID, String caller) {
        TraceLog[] logs = memory.callerTraces;
        if (probeID >= logs.length || logs[probeID] == null) {
            memory.prepareTrace(probeID);
            logs = memory.callerTraces;
        }
        logs[probeID].record(caller);
    }
}
