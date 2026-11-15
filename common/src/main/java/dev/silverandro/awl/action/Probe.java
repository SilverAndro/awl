package dev.silverandro.awl.action;

import java.util.EnumSet;

public final class Probe {
    private Probe() {}

    public enum Action {
        TRACE_CALLER,
        COUNT_HIT,
    }

    String targetClass;
    String targetMethod;
    int targetOffset;
    EnumSet<Action> actions = EnumSet.noneOf(Action.class);

    public static final class ProbeBuilder {
        private final Probe workingProbe = new Probe();

        public ProbeBuilder inClass(String className) {
            workingProbe.targetClass = className;
            return this;
        }

        public ProbeBuilder inMethod(String methodName) {
            workingProbe.targetMethod = methodName;
            return this;
        }

        public ProbeBuilder atOffset(int offset) {
            workingProbe.targetOffset = offset;
            return this;
        }

        public ProbeBuilder withActions(Action... probeActions) {
            workingProbe.actions = EnumSet.of(probeActions[0], probeActions);
            return this;
        }

        public int submit() {
            return ProbeManager.installProbe(workingProbe);
        }
    }

    public String getTargetClass() {
        return targetClass;
    }

    public String getTargetMethod() {
        return targetMethod;
    }

    public int getTargetOffset() {
        return targetOffset;
    }

    public EnumSet<Action> getActions() {
        return actions;
    }
}
