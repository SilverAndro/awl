package dev.silverandro.awl.patching;

import it.unimi.dsi.fastutil.ints.IntList;
import org.objectweb.asm.ClassReader;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.security.ProtectionDomain;

public class ClassBytecodeTransformer implements ClassFileTransformer {
    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined, ProtectionDomain protectionDomain, byte[] classfileBuffer) throws IllegalClassFormatException {
        ClassPatcher.loadedClasses.add(className);
        IntList listOfProbeIDs = ClassPatcher.probeIdsByClass.get(className);
        if (listOfProbeIDs != null && !listOfProbeIDs.isEmpty()) {
            ClassReader classReader = new ClassReader(classfileBuffer);
            InjectionPointLocator inspector = new InjectionPointLocator(className, listOfProbeIDs);
            classReader.accept(inspector, 0);

            inspector.getInjectionPoints(); // TODO
        }
        return ClassFileTransformer.super.transform(loader, className, classBeingRedefined, protectionDomain, classfileBuffer);
    }
}
