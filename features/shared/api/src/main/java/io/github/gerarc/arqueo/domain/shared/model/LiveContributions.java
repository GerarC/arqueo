package io.github.gerarc.arqueo.domain.shared.model;


import java.util.AbstractList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/** A read-only list that reads its source on every access, so late contributions show up. */
public final class LiveContributions<T> extends AbstractList<T> {

    private final Supplier<List<T>> current;

    public LiveContributions(Supplier<List<T>> current) {
        this.current = Objects.requireNonNull(current, "current");
    }

    @Override
    public T get(int index) {
        return current.get().get(index);
    }

    @Override
    public int size() {
        return current.get().size();
    }
}
