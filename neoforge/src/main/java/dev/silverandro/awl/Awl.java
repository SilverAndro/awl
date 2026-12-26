package dev.silverandro.awl;


import dev.silverandro.awl.command.AwlCommands;
import net.bytebuddy.agent.ByteBuddyAgent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Mod(Constants.MOD_ID)
public class Awl {
    public Awl(IEventBus eventBus) throws IOException, NoSuchFieldException, ClassNotFoundException, IllegalAccessException {
        Constants.LOG.info("Hello NeoForge world!");

        eventBus.addListener((RegisterCommandsEvent event) -> AwlCommands.register(event.getDispatcher()));

        bootstrap();
    }

    private void bootstrap() throws ClassNotFoundException, NoSuchFieldException, IllegalAccessException, IOException {
        // locate the agent
        InputStream resource;
        if (!FMLEnvironment.production) {
            resource = new FileInputStream("../../agent/build/libs/agent-1.0.0.jar");
        } else {
            resource = Awl.class.getClassLoader().getResourceAsStream("/META-INF/jarjar/dev.silverandro.awl.agent-1.0.0.jar");
        }

        // make sure we actually found the agent file
        if (resource == null) {
            throw new IllegalStateException("Could not get instrumentation agent file! Did you rename only part of it or forget to run build at least once in a dev env?");
        }

        // create a directory to hold the agent
        Path agentDir = FMLPaths.GAMEDIR.get().resolve(".awl");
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
        field.setAccessible(true); // safety:tm:
        // get the instrumentation object
        Instrumentation instrumentation = (Instrumentation) field.get(null);

        AwlCommon.init(instrumentation);
    }
}
