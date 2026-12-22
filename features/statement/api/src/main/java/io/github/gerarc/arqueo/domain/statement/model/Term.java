package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.shared.model.SourceRef;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** A date or rate of a statement, traceable to where it is printed. */
public record Term(TermKind kind, String detail, String value, SourceRef source) {

    public Term {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(detail, "detail");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(source, "source");
    }

    /** The one order terms are kept in, so what is stored reads back equal. */
    public static List<Term> ordered(List<Term> terms) {
        return terms.stream().sorted(Comparator.comparing(Term::kind).thenComparing(Term::detail)).toList();
    }
}
