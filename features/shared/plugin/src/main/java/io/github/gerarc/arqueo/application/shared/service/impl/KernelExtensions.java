package io.github.gerarc.arqueo.application.shared.service.impl;

import io.github.gerarc.arqueo.application.shared.handler.ExtensionRegistry;
import io.github.gerarc.arqueo.domain.shared.api.Extensions;
import io.github.gerarc.arqueo.domain.shared.model.ExtensionPoint;
import io.github.gerarc.arqueo.domain.shared.model.LiveContributions;

import java.util.List;

/** The read access to extension points the kernel offers to plugins. */
public final class KernelExtensions implements Extensions {

    private final ExtensionRegistry extensions;

    public KernelExtensions(ExtensionRegistry extensions) {
        this.extensions = extensions;
    }

    @Override
    public <T> List<T> live(ExtensionPoint<T> point) {
        return new LiveContributions<>(() -> extensions.contributions(point));
    }
}
