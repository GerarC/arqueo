package io.github.gerarc.arqueo.domain.classification.model;

/** How the pattern of a rule is compared with the normalised description of a movement. */
public enum MatchMode {
    /** The description contains the pattern. */
    CONTAINS,
    /** The description starts with the pattern. */
    PREFIX,
    /** The description has a part that matches the regular expression. */
    REGEX
}
