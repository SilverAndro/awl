package dev.silverandro.awl.patching;

import org.objectweb.asm.tree.MethodNode;

/**
 * Holds information about a probe's injection point within a method
 */
public record InjectionPointInfo(int probeId, int targetOffset, MethodNode methodNode) {}
