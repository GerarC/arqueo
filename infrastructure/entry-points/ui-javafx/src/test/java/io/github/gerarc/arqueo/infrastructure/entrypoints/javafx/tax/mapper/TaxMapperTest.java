package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.export.model.TabularExport;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.tax.model.EquityReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntryBlock;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TaxMapperTest {

    private static final BigDecimal Z = BigDecimal.ZERO;

    private final Messages messages = new Messages(SupportedLanguage.ENGLISH);
    private final TaxMapper mapper = new TaxMapper(messages,
            DisplayFormats.forLanguage(SupportedLanguage.ENGLISH, Locale.US), id -> Optional.empty());

    private TaxReport report() {
        EquityReport equity = new EquityReport(2030, List.of(), List.of(), new BigDecimal("1234.5"), Z,
                new BigDecimal("1234.5"), List.of());
        TaxIncomeReport income = new TaxIncomeReport(2030, Z, Z, Z, Z, Z, Z, Z, Z, Z, Z, Z, Z, Z, List.of());
        TaxEntry entry = new TaxEntry(UUID.randomUUID(), 2030, TaxEntryBlock.DEPENDENT, "child",
                new Money(Z, Currency.getInstance("COP")), "note");
        return new TaxReport(2030, TaxParameters.blank(2030), Optional.empty(), equity, income, Optional.empty(),
                List.of(entry), List.of("rut"),
                List.of(TaxWarning.of("tax.parameters.missing", "parameter", "uvt", "year", "2030")));
    }

    @Test
    void exportHoldsPlainNumbersAndTranslatedTextsWithEverySectionAndTheWarningParametersInOrder() {
        TabularExport table = mapper.export(report());

        assertThat(table.headers()).containsExactly("Section", "Item", "Value", "Note");
        assertThat(table.rows()).anySatisfy(row -> assertThat(row).containsExactly("Equity",
                "Gross equity (box 29)", "1234.5", ""));
        assertThat(table.rows()).anySatisfy(row -> assertThat(row.get(1)).isEqualTo("Updated RUT"));
        assertThat(table.rows()).anySatisfy(row -> assertThat(row.get(1))
                .isEqualTo("Parameter \"uvt\" of year 2030 is empty: fill it in the Parameters tab or in the file."));
        // the filing and simulation sections are absent: one "not available" line each
        assertThat(table.rows().stream().filter(row -> row.get(1).startsWith("Not available"))).hasSize(2);
    }

    @Test
    void screenRowsFormatTheAmountsAndTheEntriesNameTheirBlock() {
        assertThat(mapper.rows(mapper.equity(report().equity()))).anySatisfy(row -> {
            assertThat(row.label()).isEqualTo("Net equity (box 31)");
            assertThat(row.value()).contains("1,235");
        });
        assertThat(mapper.entries(report().entries())).singleElement()
                .satisfies(row -> assertThat(row.blockText()).isEqualTo("Dependent"));
    }
}
