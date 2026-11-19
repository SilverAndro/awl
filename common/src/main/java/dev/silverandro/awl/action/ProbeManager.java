package dev.silverandro.awl.action;

import dev.silverandro.awl.action.memory.AwlProbeHooks;
import dev.silverandro.awl.action.memory.AwlProbeMemory;
import dev.silverandro.awl.patching.ClassPatcher;

import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("deprecation")
public final class ProbeManager {
    private static final AtomicInteger nextProbeID = new AtomicInteger(1);

    private ProbeManager() {}

    static void disableProbe(int probeID) {
        AwlProbeHooks.disableProbe(probeID);
    }

    static void enableProbe(int probeID) {
        AwlProbeHooks.enableProbe(probeID);
    }

    static int installProbe(Probe probe) {
        int newProbeID = nextProbeID.getAndIncrement();
        AwlProbeMemory.prepareMemory(newProbeID);
        ClassPatcher.load(newProbeID, probe);
        ClassPatcher.updateClass(probe.targetClass);
        return newProbeID;
    }
}
