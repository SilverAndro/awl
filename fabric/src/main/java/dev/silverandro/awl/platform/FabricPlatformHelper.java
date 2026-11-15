package dev.silverandro.awl.platform;

import dev.silverandro.awl.model.EnvironmentContext;
import dev.silverandro.awl.platform.services.IPlatformHelper;
import dev.silverandro.awl.model.ModEntry;
import net.fabricmc.loader.api.FabricLoader;

import java.util.Collection;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public Collection<ModEntry> loadedMods() {
        return FabricLoader.getInstance()
                .getAllMods().stream()
                .map(modContainer -> new ModEntry(
                            modContainer.getMetadata().getId(),
                            modContainer.getMetadata().getName(),
                            modContainer.getMetadata().getVersion().toString()
                        )
                )
                .toList();
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public EnvironmentContext getEnvironmentContext() {
        return EnvironmentContext.INTEGRATED; // TODO
    }
}
