package dev.silverandro.awl.action.memory;

import java.lang.StackWalker.StackFrame;
import java.util.ArrayList;
import java.util.List;

/**
 * Run-length compressed log of callers for a single probe. Consecutive hits by the
 * same caller collapse into one {@link Run} holding the repeat count, so the log stays ordered by
 * when each caller first appeared while costing O(runs) instead of O(hits).
 */
public final class TraceLog {
    public record Run(String caller, long consecutiveHits) {}

    private final List<Run> runs = new ArrayList<>();
    private String activeCaller;
    private long activeCount;

    public void record(String caller) {
        synchronized (this) {
            if (caller.equals(activeCaller)) {
                activeCount++;
                return;
            }
            closeActiveRun();
            activeCaller = caller;
            activeCount = 1;
        }
    }

    public List<Run> snapshot() {
        synchronized (this) {
            List<Run> copy = new ArrayList<>(runs.size() + 1);
            copy.addAll(runs);
            if (activeCaller != null) {
                copy.add(new Run(activeCaller, activeCount));
            }
            return List.copyOf(copy);
        }
    }

    private void closeActiveRun() {
        if (activeCaller != null) {
            runs.add(new Run(activeCaller, activeCount));
            activeCaller = null;
            activeCount = 0;
        }
    }

    public static String formatFrame(StackFrame frame) {
        return frame.getDeclaringClass().getName() + "." + frame.getMethodName();
    }
}
