package dev.silverandro.awl.platform;

import dev.silverandro.awl.model.EnvironmentContext;
import dev.silverandro.awl.platform.services.IPlatformHelper;
import dev.silverandro.awl.model.ModEntry;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;

import java.util.Collection;

public class NeoForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public Collection<ModEntry> loadedMods() {
        return ModList.get()
                .getMods().stream()
                .map(iModInfo -> new ModEntry(iModInfo.getModId(), iModInfo.getDisplayName(), iModInfo.getVersion().toString()))
                .toList();
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.isProduction();
    }

    @Override
    public EnvironmentContext getEnvironmentContext() {
        return EnvironmentContext.INTEGRATED;// TODO
    }
}
