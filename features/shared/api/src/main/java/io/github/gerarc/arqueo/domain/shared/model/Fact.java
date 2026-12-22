package io.github.gerarc.arqueo.domain.shared.model;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** A figure of one statement in the common vocabulary, traceable to where it is printed. */
public record Fact(FactKind kind, String detail, SourcedMoney value) {

    public Fact {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(detail, "detail");
        Objects.requireNonNull(value, "value");
    }

    /** The one order facts are kept in, whoever built the list. */
    public static List<Fact> ordered(List<Fact> facts) {
        return facts.stream().sorted(Comparator.comparing(Fact::kind).thenComparing(Fact::detail)).toList();
    }
}
