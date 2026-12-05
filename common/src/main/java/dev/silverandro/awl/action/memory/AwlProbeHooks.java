package dev.silverandro.awl.action.memory;

import dev.silverandro.awl.action.ProbeManager;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.core.BlockPos;

import java.util.UUID;

/**
 * @deprecated Do not invoke methods from this class. This class exists ONLY for dynamically injected probes into the game code.
 * If you need to disable or enable probes you go through {@link ProbeManager}
 */
@Deprecated
@SuppressWarnings("DeprecatedIsStillUsed")
public final class AwlProbeHooks {
    private AwlProbeHooks() {}

    private static final IntOpenHashSet disabledProbes = new IntOpenHashSet();

    private static final StackWalker WALKER = StackWalker.getInstance();

    public static void disableProbe(int probeID) {
        disabledProbes.add(probeID);
    }

    public static void enableProbe(int probeID) {
        disabledProbes.remove(probeID);
    }

    public static void countHit(int probeID) {
        if (!disabledProbes.contains(probeID)) AwlProbeMemory.globalMemory.hitCounters[probeID].increment();
    }

    public static void countHit(UUID uuid, int probeID) {
        if (!disabledProbes.contains(probeID)) AwlProbeMemory.ofContext(uuid).hitCounters[probeID].increment();
    }

    public static void countHit(BlockPos blockPos, int probeID) {
        if (!disabledProbes.contains(probeID)) AwlProbeMemory.ofContext(blockPos).hitCounters[probeID].increment();
    }

    public static void traceCaller(int probeID) {
        if (!disabledProbes.contains(probeID)) {
            String name = WALKER.walk(stream ->
                    stream.skip(2)
                            .findFirst()
                            .map(StackWalker.StackFrame::getMethodName)
                            .orElse("UNKNOWN")
            );

            // TODO Log to tracker
        }
    }
}
