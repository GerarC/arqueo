package io.github.gerarc.arqueo.domain.tax.spi;

import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import java.util.Optional;

/** Reads and writes the per-year parameters file. */
public interface TaxParametersPort {

    /** The parameters of the year; empty when there is no file (nor a bundled one) for it. */
    Optional<TaxParameters> find(int year);

    /** Writes the whole parameters file of the year. */
    void save(TaxParameters parameters);
}
