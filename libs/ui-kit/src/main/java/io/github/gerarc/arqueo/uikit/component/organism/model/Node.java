package io.github.gerarc.arqueo.uikit.component.organism.model;

import java.util.List;

/** A value with its children. */
public record Node<T>(T value, List<Node<T>> children) {

    public Node {
        children = List.copyOf(children);
    }

    public static <T> Node<T> leaf(T value) {
        return new Node<>(value, List.of());
    }
}
