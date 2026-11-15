package dev.silverandro.awl;

import dev.silverandro.awl.patching.ClassPatcher;
import dev.silverandro.awl.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.item.Items;

import java.lang.instrument.Instrumentation;

public class AwlCommon {
    public static void init(Instrumentation instrumentation) {
        Constants.LOG.info("Detected platform is {}.", Services.PLATFORM.getPlatformName());
        Constants.LOG.info("Instrumentation object: {}", instrumentation.toString());
        ClassPatcher.setInstrumentationObject(instrumentation);
    }
}
