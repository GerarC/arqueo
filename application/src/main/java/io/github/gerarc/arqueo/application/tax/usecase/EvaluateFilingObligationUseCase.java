package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.application.tax.utils.EquityCalculator;
import io.github.gerarc.arqueo.application.tax.utils.FilingCalculator;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import io.github.gerarc.arqueo.domain.tax.api.EvaluateFilingObligationServicePort;
import io.github.gerarc.arqueo.domain.tax.model.EquityReport;
import io.github.gerarc.arqueo.domain.tax.model.FilingObligationQuery;
import io.github.gerarc.arqueo.domain.tax.model.FilingObligationReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.spi.TaxEntryQueryPort;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;
import java.time.LocalDate;
import java.util.Currency;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Evaluates the conditions of art. 592 ET for a year with the stored statements, the live movements and the
 * year's parameters. A threshold left empty in the parameters raises MissingTaxParametersException.
 */
public final class EvaluateFilingObligationUseCase implements EvaluateFilingObligationServicePort {

    private final StatementQueryPort statements;
    private final AnalyticsQueryPort analytics;
    private final TaxEntryQueryPort entries;
    private final TaxParametersPort parameters;

    public EvaluateFilingObligationUseCase(StatementQueryPort statements, AnalyticsQueryPort analytics,
            TaxEntryQueryPort entries, TaxParametersPort parameters) {
        this.statements = Objects.requireNonNull(statements, "statements");
        this.analytics = Objects.requireNonNull(analytics, "analytics");
        this.entries = Objects.requireNonNull(entries, "entries");
        this.parameters = Objects.requireNonNull(parameters, "parameters");
    }

    @Override
    public FilingObligationReport evaluateFilingObligation(FilingObligationQuery query) {
        int year = query.year();
        TaxParameters params = parameters.find(year).orElseGet(() -> TaxParameters.blank(year));
        List<StatementOverview> overviews = statements.findOverviews();
        EquityReport equity = EquityCalculator.calculate(year, overviews, entries.findByYear(year), params);

        DateRange range = new DateRange(LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
        Set<Currency> currencies = new LinkedHashSet<>();
        Map<UUID, AccountKind> kinds = new HashMap<>();
        for (StatementOverview overview : overviews) {
            kinds.put(overview.accountId(), overview.account().kind());
            if (!overview.period().from().isAfter(range.to()) && !overview.period().to().isBefore(range.from())) {
                currencies.add(overview.currency());
            }
        }
        Map<Currency, List<FlowRow>> flows = new LinkedHashMap<>();
        for (Currency currency : currencies) {
            flows.put(currency, analytics.findFlowRows(currency, range));
        }
        return FilingCalculator.calculate(year, query.vatResponsible(), equity, flows, kinds, params);
    }
}
