package dev.silverandro.awl;

import dev.silverandro.awl.external.vineflower.VineflowerManager;
import dev.silverandro.awl.platform.Services;

import java.lang.instrument.Instrumentation;

public class AwlCommon {
    public static void init(Instrumentation instrumentation) {
        Constants.LOG.info("Detected platform is {}.", Services.PLATFORM.getPlatformName());
        Constants.LOG.info("Instrumentation object: {}", instrumentation.toString());

        Context.setInstrumentation(instrumentation);

        // TODO: User prompts
        VineflowerManager.submit(new VineflowerManager.Task.EnsureVineflower());
    }
}
