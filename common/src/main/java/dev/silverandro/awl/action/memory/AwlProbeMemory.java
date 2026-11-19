package dev.silverandro.awl.action.memory;

import net.minecraft.core.BlockPos;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

public final class AwlProbeMemory {
    private static final int INITIAL_PROBE_ALLOCATION_COUNT = 16;
    private static final int GROWTH_FACTOR = 2;

    public static final Map<Long, AwlProbeMemory> blockMemory = new ConcurrentHashMap<>();
    public static final Map<UUID, AwlProbeMemory> entityMemory = new ConcurrentHashMap<>();
    public static final AwlProbeMemory globalMemory = new AwlProbeMemory();

    public static AwlProbeMemory ofContext(UUID uuid) {
        return entityMemory.computeIfAbsent(uuid, u -> new AwlProbeMemory());
    }

    public static AwlProbeMemory ofContext(BlockPos blockPos) {
        return blockMemory.computeIfAbsent(blockPos.asLong(), u -> new AwlProbeMemory());
    }

    public LongAdder[] hitCounters = new LongAdder[INITIAL_PROBE_ALLOCATION_COUNT];

    public AwlProbeMemory() {
    }

    public void prepareMemory(int newProbeID) {
        synchronized (this) {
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
