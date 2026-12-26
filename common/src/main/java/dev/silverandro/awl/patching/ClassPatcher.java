package dev.silverandro.awl.patching;

import dev.silverandro.awl.Constants;
import dev.silverandro.awl.Context;
import dev.silverandro.awl.action.Probe;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;

import java.lang.instrument.Instrumentation;
import java.lang.instrument.UnmodifiableClassException;
import java.util.*;

public final class ClassPatcher {
    private static boolean didInitialize = false;

    public static final Int2ObjectArrayMap<Probe> probesById = new Int2ObjectArrayMap<>();
    static final Map<String, IntList> probeIdsByClass = new HashMap<>();

    private ClassPatcher() {}

    private static Instrumentation instr() {
        return Context.instrumentation();
    }

    private static void initialize() {
        if (didInitialize) return;
        didInitialize = true;

        instr().addTransformer(new ClassBytecodeTransformer(), true);
        for (Class<?> clazz : instr().getAllLoadedClasses()) {
            Context.loadedClasses.add(clazz.getName().replace('.', '/'));
        }
    }

    public static void load(int probeID, Probe probe) {
        probesById.put(probeID, probe);
        var targetedClass = probe.getTargetClass();
        var list = probeIdsByClass.get(targetedClass);
        if (list != null) {
            list.add(probeID);
        } else {
            IntList newList = new IntArrayList();
            newList.add(probeID);
            probeIdsByClass.put(targetedClass, newList);
        }
    }

    public static void updateClass(String className) {
        initialize();
        if (Context.loadedClasses.contains(className)) {
            Constants.LOG.info("Updating already loaded class {}", className);
            try {
                instr().retransformClasses(Class.forName(className.replace('/', '.')));
            } catch (UnmodifiableClassException | ClassNotFoundException e) {
                throw new RuntimeException("Failure while trying to update already loaded class " + className, e);
            }
        } else {
            Constants.LOG.info("Not updating unloaded class {}", className);
        }
    }
}
