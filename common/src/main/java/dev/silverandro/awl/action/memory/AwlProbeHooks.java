package dev.silverandro.awl.action.memory;

import dev.silverandro.awl.action.ProbeManager;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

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
        if (!disabledProbes.contains(probeID)) AwlProbeMemory.hitCounters[probeID].increment();
    }

    public static void traceCaller(int probeID) {
        if (!disabledProbes.contains(probeID)) {
            WALKER.walk(stream ->
                stream.skip(2)
                    .findFirst()
                    .map(StackWalker.StackFrame::getMethodName)
                    .orElse("UNKNOWN")
            );
            // TODO Log to tracker
        }
    }
}
