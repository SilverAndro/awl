package dev.silverandro.awl.patching;

import org.objectweb.asm.tree.MethodNode;

/**
 * Holds information about a probe's injection point within a method
 */
public class InjectionPointInfo {

    private final int probeId;
    private final String className;
    private final String methodName;
    private final int targetOffset;
    private final MethodNode methodNode;

    public InjectionPointInfo(int probeId, String className, String methodName, int targetOffset, MethodNode methodNode) {
        this.probeId = probeId;
        this.className = className;
        this.methodName = methodName;
        this.targetOffset = targetOffset;
        this.methodNode = methodNode;
    }

    public int getProbeId() {
        return probeId;
    }

    public String getClassName() {
        return className;
    }

    public String getMethodName() {
        return methodName;
    }

    public int getTargetOffset() {
        return targetOffset;
    }

    public MethodNode getMethodNode() {
        return methodNode;
    }
}
