package dev.silverandro.awl.action.memory;

import net.minecraft.core.BlockPos;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

public final class AwlProbeMemory {
    private static final int INITIAL_ALLOCATION_COUNT = 16;
    private static final int GROWTH_FACTOR = 2;

    public static final Map<Long, AwlProbeMemory> blockMemory = new ConcurrentHashMap<>();
    public static final Map<UUID, AwlProbeMemory> entityMemory = new ConcurrentHashMap<>();
    public static final AwlProbeMemory globalMemory = new AwlProbeMemory();

    public static AwlProbeMemory ofContext(UUID uuid) {
        return entityMemory.computeIfAbsent(uuid, u -> new AwlProbeMemory(globalMemory.hitCounters.length));
    }

    public static AwlProbeMemory ofContext(BlockPos blockPos) {
        return blockMemory.computeIfAbsent(blockPos.asLong(), u -> new AwlProbeMemory(globalMemory.hitCounters.length));
    }


    public volatile LongAdder[] hitCounters;
    public volatile TraceLog[] callerTraces;

    private AwlProbeMemory(int allocationSize) {
        hitCounters = new LongAdder[allocationSize];
        callerTraces = new TraceLog[allocationSize];
    }

    public AwlProbeMemory() {
        this(INITIAL_ALLOCATION_COUNT);
    }

    public void prepareMemory(int newProbeID) {
        synchronized (this) {
            LongAdder[] cur = hitCounters;
            if (newProbeID < cur.length && cur[newProbeID] != null) {
                return;
            }
            LongAdder[] target = cur;
            if (newProbeID >= cur.length) {
                int newSize = Math.max(cur.length, (newProbeID / GROWTH_FACTOR + 1) * GROWTH_FACTOR);
                LongAdder[] grown = new LongAdder[newSize];
                System.arraycopy(cur, 0, grown, 0, cur.length);
                target = grown;
            }
            target[newProbeID] = new LongAdder();
            hitCounters = target;
        }
    }

    public void prepareTrace(int newProbeID) {
        synchronized (this) {
            TraceLog[] cur = callerTraces;
            if (newProbeID < cur.length && cur[newProbeID] != null) {
                return;
            }
            TraceLog[] target = cur;
            if (newProbeID >= cur.length) {
                int newSize = Math.max(cur.length, (newProbeID / GROWTH_FACTOR + 1) * GROWTH_FACTOR);
                TraceLog[] grown = new TraceLog[newSize];
                System.arraycopy(cur, 0, grown, 0, cur.length);
                target = grown;
            }
            target[newProbeID] = new TraceLog();
            callerTraces = target;
        }
    }
}
