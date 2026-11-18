package dev.silverandro.awl.action;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;

/**
 * @deprecated Do not invoke methods from this class. This class exists ONLY for dynamically injected probes into the game code.
 * If you need to disable or enable probes you go through {@link ProbeManager}
 */
@Deprecated
@SuppressWarnings("DeprecatedIsStillUsed")
public class AwlProbeHooks {
    private static final IntSet disabledProbes = new IntOpenHashSet();

    private static final StackWalker WALKER = StackWalker.getInstance();

    static void disableProbe(int probeID) {
        disabledProbes.add(probeID);
    }

    static void enableProbe(int probeID) {
        disabledProbes.remove(probeID);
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
