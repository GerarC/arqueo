package io.github.gerarc.arqueo.domain.shared.model;

import java.util.Objects;

/** An amount together with the place in the source document it was read from. */
public record SourcedMoney(Money money, SourceRef source) {

    public SourcedMoney {
        Objects.requireNonNull(money, "money");
        Objects.requireNonNull(source, "source");
    }
}
