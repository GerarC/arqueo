package io.github.gerarc.arqueo.domain.classification.model;

/** Where the classification of a movement comes from. */
public enum ClassificationOrigin {
    /** Materialised from a rule; recomputed every time the rules are applied. */
    RULE,
    /** Set by the user; rules never change it and nothing else overwrites it. */
    MANUAL,
    /** Set by a plugin on the user's behalf; it wins over the rules and loses to a classification set by hand. */
    PLUGIN
}
