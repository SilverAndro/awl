package dev.silverandro.awl.agent;

import java.lang.instrument.Instrumentation;

public final class AwlAgent {
    public static volatile Instrumentation instrumentation;

    private AwlAgent() {}

    public static void premain(String args, Instrumentation inst) {
        init(args, inst);
    }

    public static void agentmain(String args, Instrumentation inst) {
        init(args, inst);
    }

    private static synchronized void init(String args, Instrumentation inst) {
        if (instrumentation != null) {
            System.out.println("[awl-agent] already initialized, skipping");
            return;
        }
        instrumentation = inst;

        //System.setProperty("awl.agent.connected", "true");

        System.out.println("[awl-agent] connected.");
    }
}