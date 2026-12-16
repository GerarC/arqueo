package io.github.gerarc.arqueo.domain.planning.model;

/** How much of a budget is used: under the alert threshold, from the threshold up to the cap, or past the cap. */
public enum BudgetStatus {
    OK,
    ALERT,
    EXCEEDED
}
