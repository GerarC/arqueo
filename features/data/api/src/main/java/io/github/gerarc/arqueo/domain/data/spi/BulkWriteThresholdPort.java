package io.github.gerarc.arqueo.domain.data.spi;

/** The size of a batch of writes above which the user must confirm it first; the user chooses it in Settings. */
public interface BulkWriteThresholdPort {

    int threshold();
}
