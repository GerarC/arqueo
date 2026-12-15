package io.github.gerarc.arqueo.domain.planning.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.util.Objects;

/** Money that flows from one node to another (positive). */
public record FlowLink(String sourceKey, String targetKey, Money value) {

    public FlowLink {
        Objects.requireNonNull(sourceKey, "sourceKey");
        Objects.requireNonNull(targetKey, "targetKey");
        Objects.requireNonNull(value, "value");
    }
}
