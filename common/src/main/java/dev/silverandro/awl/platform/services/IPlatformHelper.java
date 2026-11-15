package dev.silverandro.awl.platform.services;

import dev.silverandro.awl.model.EnvironmentContext;
import dev.silverandro.awl.model.ModEntry;

import java.util.Collection;

public interface IPlatformHelper {

    /**
     * Gets the name of the current platform
     *
     * @return The name of the current platform.
     */
    String getPlatformName();

    /**
     * Gets all mods loaded on the current platform
     *
     * @return A {@link ModEntry} for each mod loaded on the platform
     */
    Collection<ModEntry> loadedMods();

    /**
     * Check if the game is currently in a development environment.
     *
     * @return True if in a development environment, false otherwise.
     */
    boolean isDevelopmentEnvironment();


    /**
     * Get the current client/connection state of the game's environment. May change over time.
     *
     * @return A {@link EnvironmentContext} that describes the current game state
     */
    EnvironmentContext getEnvironmentContext();
}
