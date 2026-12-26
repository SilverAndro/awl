package dev.silverandro.awl.patching;

import dev.silverandro.awl.Context;
import dev.silverandro.awl.action.Probe;
import it.unimi.dsi.fastutil.ints.IntList;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.security.ProtectionDomain;
import java.util.EnumSet;
import java.util.List;

public class ClassBytecodeTransformer implements ClassFileTransformer {
    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined, ProtectionDomain protectionDomain, byte[] classfileBuffer) throws IllegalClassFormatException {
        Context.loadedClasses.add(className);
        IntList listOfProbeIDs = ClassPatcher.probeIdsByClass.get(className);
        if (listOfProbeIDs != null && !listOfProbeIDs.isEmpty()) {
            ClassReader classReader = new ClassReader(classfileBuffer);
            InjectionPointLocator inspector = new InjectionPointLocator(className, listOfProbeIDs);
            classReader.accept(inspector, 0);

            List<InjectionPointInfo> injectionPoints = inspector.getInjectionPoints();

            for (InjectionPointInfo info : injectionPoints) {
                Probe probe = ClassPatcher.probesById.get(info.probeId());
                MethodNode methodNode = info.methodNode();
                InsnList instructions = methodNode.instructions;
                AbstractInsnNode targetInsn = instructions.get(info.targetOffset());

                instructions.insert(targetInsn, generateProbeHooks(info.probeId(), probe));
            }

            ClassWriter classWriter = new ClassWriter(classReader, ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
            inspector.accept(classWriter);
            return classWriter.toByteArray();
        }
        return ClassFileTransformer.super.transform(loader, className, classBeingRedefined, protectionDomain, classfileBuffer);
    }

    // TODO: use INDY to resolve callsites based on the type of object we are (entity/blockentity, ect)
    private InsnList generateProbeHooks(int probeID, Probe probe) {
        InsnList insn = new InsnList();
        EnumSet<Probe.Action> actions = probe.getActions();

        if (actions.contains(Probe.Action.COUNT_HIT)) {
            insn.add(new LdcInsnNode(probeID));
            insn.add(new MethodInsnNode(
                    Opcodes.INVOKESTATIC,
                    "dev/silverandro/awl/action/memory/AwlProbeHooks",
                    "countHit",
                    "(I)V",
                    false
            ));
        }

        if (actions.contains(Probe.Action.TRACE_CALLER)) {
            insn.add(new LdcInsnNode(probeID));
            insn.add(new MethodInsnNode(
                    Opcodes.INVOKESTATIC,
                    "dev/silverandro/awl/action/memory/AwlProbeHooks",
                    "traceCaller",
                    "(I)V",
                    false
            ));
        }

        return insn;
    }
}
