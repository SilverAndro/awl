package dev.silverandro.awl.patching;

import dev.silverandro.awl.Constants;
import it.unimi.dsi.fastutil.ints.IntList;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.security.ProtectionDomain;

public class ClassBytecodeTransformer implements ClassFileTransformer {
    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined, ProtectionDomain protectionDomain, byte[] classfileBuffer) throws IllegalClassFormatException {
        ClassPatcher.loadedClasses.add(className);
        IntList listOfProbeIDs = ClassPatcher.probeIdsByClass.get(className);
        if (listOfProbeIDs != null && !listOfProbeIDs.isEmpty()) {
            Constants.LOG.info("Would be patching {} with {} probes", className, listOfProbeIDs.size());
        }
        return ClassFileTransformer.super.transform(loader, className, classBeingRedefined, protectionDomain, classfileBuffer);
    }
}
