package io.github.gerarc.arqueo.domain.coverage.api;

import io.github.gerarc.arqueo.domain.coverage.model.YearEntry;

import java.util.List;

/** Lists the calendar years that have stored statements. */
public interface ListYearsServicePort {

    /** Years in descending order; a statement belongs to every year its period touches. */
    List<YearEntry> listYears();
}
