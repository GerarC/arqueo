package io.github.gerarc.arqueo.domain.planning.model;

/** What a node of the flow diagram stands for, and so which column it sits in. */
public enum FlowNodeKind {
    /** Income of one category (first column). */
    INCOME_CATEGORY,
    /** Small income categories grouped together (first column). */
    OTHER_INCOME,
    /** Spending that exceeds the income: it is covered from outside the period (first column). */
    DEFICIT,
    /** All the money that flowed through the period (middle column). */
    TOTAL,
    /** Spending of one category (last column). */
    SPENDING_CATEGORY,
    /** Small spending categories grouped together (last column). */
    OTHER_SPENDING,
    /** What was left of the income (last column). */
    SAVING
}
