package dev.silverandro.awl.action;

import dev.silverandro.awl.patching.ClassPatcher;

@SuppressWarnings("deprecation")
public final class ProbeManager {
    private static int nextProbeID = 1;

    private ProbeManager() {}

    static void disableProbe(int probeID) {
        AwlProbeHooks.enableProbe(probeID);
    }

    static void enableProbe(int probeID) {
        AwlProbeHooks.disableProbe(probeID);
    }

    static int installProbe(Probe probe) {
        int newProbeID = nextProbeID++;
        ClassPatcher.load(newProbeID, probe);
        ClassPatcher.updateClass(probe.targetClass);
        return newProbeID;
    }
}
