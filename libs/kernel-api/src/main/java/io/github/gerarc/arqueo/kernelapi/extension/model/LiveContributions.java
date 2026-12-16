package io.github.gerarc.arqueo.kernelapi.extension.model;

import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;

import java.util.AbstractList;
import java.util.List;
import java.util.Objects;

/**
 * A read-only list that always shows what is contributed to a point now, so a use case built once sees the
 * contributions of plugins that start or stop later.
 */
public final class LiveContributions<T> extends AbstractList<T> {

    private final PluginContext context;
    private final ExtensionPoint<T> point;

    public LiveContributions(PluginContext context, ExtensionPoint<T> point) {
        this.context = Objects.requireNonNull(context, "context");
        this.point = Objects.requireNonNull(point, "point");
    }

    private List<T> current() {
        return context.contributions(point);
    }

    @Override
    public T get(int index) {
        return current().get(index);
    }

    @Override
    public int size() {
        return current().size();
    }
}
