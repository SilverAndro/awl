package dev.silverandro.awl;

import java.lang.instrument.Instrumentation;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class Context {
    private Context() {}

    public static final Set<String> loadedClasses = Collections.synchronizedSet(new HashSet<>(1000));
    private static Instrumentation instrumentation;

    public static Instrumentation instrumentation() {
        if (instrumentation == null) throw new IllegalStateException("Instrumentation object not yet set");
        return instrumentation;
    }

    public static void setInstrumentation(Instrumentation instr) {
        if (instr == null) throw new IllegalArgumentException("Attempting to set instrumentation object to null");
        if (instrumentation != null) throw new IllegalStateException("Instrumentation object already set");
        // no need to check redefinition, we'll never need it
        if (!instr.isRetransformClassesSupported()) throw new IllegalArgumentException("Class retransformation not supported on this JVM");
        instrumentation = instr;
    }
}
