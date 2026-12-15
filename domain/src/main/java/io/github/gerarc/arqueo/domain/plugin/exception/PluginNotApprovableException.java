package io.github.gerarc.arqueo.domain.plugin.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;

/** The plugin file the request refers to is not there, or it cannot be approved (it is not compatible). */
public class PluginNotApprovableException extends DomainException {

    private static final long serialVersionUID = 1L;

    public PluginNotApprovableException(String sha256) {
        super("plugin.notApprovable", Map.of("sha256", sha256));
    }
}
