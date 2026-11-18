package dev.silverandro.awl.patching;

import dev.silverandro.awl.Constants;
import dev.silverandro.awl.action.Probe;
import it.unimi.dsi.fastutil.ints.IntList;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

import java.util.ArrayList;
import java.util.List;

/**
 * ASM visitor that inspects a class's bytecode to locate injection points for probes
 */
public class InjectionPointLocator extends ClassNode {

    private final String className;
    private final IntList probeIds;
    private final List<InjectionPointInfo> injectionPoints = new ArrayList<>();

    public InjectionPointLocator(String className, IntList probeIds) {
        super(Opcodes.ASM9);
        this.className = className;
        this.probeIds = probeIds;
    }

    @Override
    public void visitEnd() {
        super.visitEnd();
        analyzeInjectionPoints();
    }

    /**
     * Returns the collected injection point information after visiting the class
     */
    public List<InjectionPointInfo> getInjectionPoints() {
        return injectionPoints;
    }

    /**
     * Locates and stores all injection points for all probes that target a class
     */
    private void analyzeInjectionPoints() {
        for (int probeId : probeIds) {
            Probe probe = ClassPatcher.probesById.get(probeId);
            if (probe == null) continue;

            String targetMethod = probe.getTargetMethod();
            int targetOffset = probe.getTargetOffset();

            // Find the matching method node
            MethodNode methodNode = findMethod(targetMethod);
            if (methodNode == null || methodNode.instructions == null) {
                throw new IllegalStateException("Attempting to inject to an offset that doesn't exist in the target method");
            }

            // Check if targetOffset is within the method's bytecode range
            int maxOffset = computeMaxOffset(methodNode.instructions);
            boolean exists = targetOffset >= 0 && targetOffset <= maxOffset;

            if (!exists) {
                throw new IllegalStateException("Attempting to inject to an offset that doesn't exist in the target method");
            }

            injectionPoints.add(new InjectionPointInfo(probeId, className, targetMethod, targetOffset, methodNode));
            Constants.LOG.info("Probe {} in {}.{}: target offset {}, method max offset {}, injection point exists: {}",
                    probeId, className, targetMethod, targetOffset, maxOffset, exists);
        }
    }

    private MethodNode findMethod(String methodName) {
        if (this.methods == null) return null;
        int descStart = methodName.lastIndexOf('(');
        String name = methodName.substring(0, descStart);
        String desc = methodName.substring(descStart);
        for (MethodNode method : this.methods) {
            if (method.name.equals(name) && method.desc.equals(desc)) {
                return method;
            }
        }
        return null;
    }

    /**
     * Computes the maximum bytecode offset in an instruction list by iterating
     * through all instructions and tracking the offset of each LabelNode
     */
    private static int computeMaxOffset(InsnList instructions) {
        int maxOffset = 0;
        for (AbstractInsnNode insn = instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn instanceof LabelNode labelNode) {
                int offset = labelNode.getLabel().getOffset();
                if (offset >= 0 && offset > maxOffset) {
                    maxOffset = offset;
                }
            }
        }
        return maxOffset;
    }
}
