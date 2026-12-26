package dev.silverandro.awl;

import dev.silverandro.awl.action.Probe;
import dev.silverandro.awl.command.AwlCommands;
import net.bytebuddy.agent.ByteBuddyAgent;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class Awl implements ModInitializer {
    @Override
    public void onInitialize() {
        Constants.LOG.info("Hello Fabric world!");

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> AwlCommands.register(dispatcher));

        try {
            bootstrap();
        } catch (ClassNotFoundException | NoSuchFieldException | IllegalAccessException | IOException e) {
            throw new RuntimeException(e);
        }

        Constants.LOG.info("Attempting to install zombie hook");
        new Probe.ProbeBuilder()
                .inClass("net/minecraft/world/entity/monster/Zombie")
                .inMethod("aiStep()V")
                .atOffset(0)
                .withActions(Probe.Action.TRACE_CALLER)
                .submit();
    }

    private void bootstrap() throws ClassNotFoundException, NoSuchFieldException, IllegalAccessException, IOException {
        // locate the agent
        InputStream resource;
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            resource = new FileInputStream("../../../agent/build/libs/agent-1.0.0.jar");
        } else {
            resource = Awl.class.getClassLoader().getResourceAsStream("/META-INF/jars/agent-1.0.0.jar");
        }

        // make sure we actually found the agent file
        if (resource == null) {
            throw new IllegalStateException("Could not get instrumentation agent file! Did you rename only part of it or forget to run build at least once in a dev env?");
        }

        // create a directory to hold the agent
        Path agentDir = FabricLoader.getInstance().getGameDir().resolve(".awl");
        agentDir.toFile().mkdirs();

        // create the temp file
        Path agentFile = agentDir.resolve("awl-agent.jar");
        Files.copy(resource, agentFile, StandardCopyOption.REPLACE_EXISTING);

        // attach the agent to this jvm, this *only* takes a file, hence all the previous work
        // note that ProcessHandle.current().pid().toString() is j9+, on j8 or lower you need to manually parse stuff
        ByteBuddyAgent.attach(agentFile.toFile(), String.valueOf(ProcessHandle.current().pid()));

        // now that our agent is loaded, we need to actually get the instrumentation object
        Class<?> agentClass = Class.forName(
                "dev.silverandro.awl.agent.AwlAgent",
                true,
                ClassLoader.getSystemClassLoader()
        );

        // get the field
        Field field = agentClass.getDeclaredField("instrumentation");
        // get the instrumentation object
        Instrumentation instrumentation = (Instrumentation) field.get(null);

        AwlCommon.init(instrumentation);
    }
}
