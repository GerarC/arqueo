package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

/** What a movement is, so Arqueo can count it correctly. */
public enum MovementKind {
    /** Money that comes in from outside. */
    INCOME,
    /** Money that goes out to outside. */
    EXPENSE,
    /** Between the user's own accounts: it counts neither as income nor as expense. */
    INTERNAL_TRANSFER,
    /** A fee or a tax charged by the bank. */
    FEE,
    /** Interest paid by the bank. */
    INTEREST
}
