package io.github.gerarc.arqueo.domain.transfer.model;

/**
 * Outcome of a detection run.
 *
 * @param created matches created by this run
 * @param active  active matches after the run
 */
public record TransferDetectionResult(int created, int active) {
}
