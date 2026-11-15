package dev.silverandro.awl.model;

public enum EnvironmentContext {
    /** Connected to an external server */
    CLIENT_ONLY,
    /** Server software, no client */
    SERVER_ONLY,
    /** Singleplayer and such, server is local to our game */
    INTEGRATED,
    /** On the main menu or similar, we have a UI but no actual "game" world running */
    SERVERLESS
}
