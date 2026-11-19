package dev.silverandro.awl.action.memory;

import java.util.concurrent.atomic.LongAdder;

public final class AwlProbeMemory {
    private AwlProbeMemory() {}

    private static final int INITIAL_PROBE_ALLOCATION_COUNT = 16;
    private static final int GROWTH_FACTOR = 2;

    public static LongAdder[] hitCounters = new LongAdder[INITIAL_PROBE_ALLOCATION_COUNT];

    public static void prepareMemory(int newProbeID) {
        synchronized (hitCounters) {
            LongAdder[] cur = hitCounters;
            if (newProbeID >= cur.length) {
                int newSize = Math.max(cur.length, (newProbeID / GROWTH_FACTOR + 1) * GROWTH_FACTOR);
                LongAdder[] grown = new LongAdder[newSize];
                System.arraycopy(cur, 0, grown, 0, cur.length);
                hitCounters = grown;
            }
            hitCounters[newProbeID] = new LongAdder();
        }
    }
}
