package io.github.gerarc.arqueo.domain.planning.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * A node of the flow diagram.
 *
 * @param key        unique within the diagram; links refer to it
 * @param kind       what the node stands for
 * @param categoryId the category, for category nodes without one it is empty
 * @param value      the money that flows through the node (positive)
 */
public record FlowNode(String key, FlowNodeKind kind, Optional<UUID> categoryId, Money value) {

    public FlowNode {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(categoryId, "categoryId");
        Objects.requireNonNull(value, "value");
    }
}
