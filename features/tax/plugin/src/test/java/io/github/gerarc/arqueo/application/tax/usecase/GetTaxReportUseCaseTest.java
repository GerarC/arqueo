package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.application.tax.utils.constants.GetTaxReportUseCaseConstants;
import io.github.gerarc.arqueo.domain.tax.exception.MissingTaxParametersException;
import io.github.gerarc.arqueo.domain.tax.model.*;
import io.github.gerarc.arqueo.domain.tax.model.EquityReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxReportQuery;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GetTaxReportUseCaseTest {

    private static final BigDecimal Z = BigDecimal.ZERO;

    @Test
    void aSectionThatNeedsAnEmptyParameterIsLeftOutWithOneWarningAndTheRestIsStillBuilt() {
        GetTaxReportUseCase useCase = new GetTaxReportUseCase(
                TaxParameters::blank,
                query -> {
                    throw new MissingTaxParametersException(query.year(), "patrimonio.threshold.uvt");
                },
                year -> new EquityReport(year, List.of(), List.of(), Z, Z, Z, List.of()),
                year -> new TaxIncomeReport(year, Z, Z, Z, Z, Z, Z, Z, Z, Z, Z, Z, Z, Z, List.of()),
                year -> {
                    throw new MissingTaxParametersException(year, "bracket");
                },
                year -> List.of(),
                year -> List.of());

        TaxReport report = useCase.getTaxReport(new TaxReportQuery(2030, false));

        assertThat(report.filing()).isEmpty();
        assertThat(report.simulation()).isEmpty();
        assertThat(report.equity().year()).isEqualTo(2030);
        assertThat(report.warnings()).extracting(w -> w.params().get("parameter"))
                .containsExactly("patrimonio.threshold.uvt", "bracket");
        assertThat(report.checklist()).isEqualTo(GetTaxReportUseCaseConstants.CHECKLIST);
    }
}
