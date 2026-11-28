package io.github.gerarc.arqueo.domain.coverage.api;

import io.github.gerarc.arqueo.domain.coverage.model.YearOverview;

/** Tells what is stored for one calendar year, account by account. */
public interface GetYearOverviewServicePort {

    YearOverview getYearOverview(int year);
}
