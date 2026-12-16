package io.github.gerarc.arqueo.kernelapi.plugin.model;

/**
 * The state of one plugin.
 *
 * @param id     the plugin
 * @param state  where it is
 * @param reason error code when it failed (see KernelErrorCodes), empty otherwise
 * @param detail extra text for the log or the diagnostics page (a plugin id, an exception message), may be empty
 */
public record PluginStatus(String id, PluginState state, String reason, String detail) {

    public PluginStatus {
        reason = reason == null ? "" : reason;
        detail = detail == null ? "" : detail;
    }

    public static PluginStatus running(String id) {
        return new PluginStatus(id, PluginState.RUNNING, "", "");
    }

    public static PluginStatus stopped(String id) {
        return new PluginStatus(id, PluginState.STOPPED, "", "");
    }

    public static PluginStatus failed(String id, String reason, String detail) {
        return new PluginStatus(id, PluginState.FAILED, reason, detail);
    }
}
