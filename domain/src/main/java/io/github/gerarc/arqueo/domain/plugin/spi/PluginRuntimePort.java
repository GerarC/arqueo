package io.github.gerarc.arqueo.domain.plugin.spi;

/**
 * Starts and stops plugins while the application runs. Starting runs the plugin's code, so it is only asked for a
 * file the user approved; stopping withdraws everything it contributed and the ports it was given.
 */
public interface PluginRuntimePort {

    /** Loads the plugin with that file hash and puts what it contributes in use; nothing when it is already in use. */
    void activate(String sha256);

    /** Stops the plugin with that file hash and withdraws what it contributed; nothing when it is not in use. */
    void deactivate(String sha256);

    /**
     * Looks at the plugins folder again: new files are listed (and loaded when approved), files that went away or
     * changed are stopped, the others stay as they are.
     */
    void rescan();
}
