package io.github.gerarc.arqueo.domain.classification.model;

/**
 * Outcome of applying the rules.
 *
 * @param matched number of movements a rule classifies
 * @param written number of classifications created or changed
 * @param cleared number of classifications removed because no rule matches any more
 */
public record ApplyResult(int matched, int written, int cleared) {
}
