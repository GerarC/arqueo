package io.github.gerarc.arqueo.pluginapi.domain.plugin.exception;

/** A plugin asked for a port its permissions do not cover (or one the application does not offer). */
public class PluginPermissionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PluginPermissionException(String message) {
        super(message);
    }
}
