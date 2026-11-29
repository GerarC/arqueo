package io.github.gerarc.arqueo.domain.analytics.model;

/** What a movement is for a cash-flow summary. Internal and investment movements are neither income nor expense. */
public enum FlowKind {
    INCOME,
    EXPENSE,
    INTERNAL,
    INVESTMENT
}
