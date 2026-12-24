package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.SyntheticPages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Small synthetic fund statement (one page, invented values) that follows the layout of the real ones. */
class BancolombiaFundParserTest {

    private final BancolombiaFundParser parser = new BancolombiaFundParser();

    private static ExtractedDocument base() {
        return document(page(1, 612, 792,
                line(37.2, 332.0, "FONDO", 367.0, "DE", 381.9, "INVERSIÓN", 433.9, "COLECTIVA"),
                line(70.2, 332.0, "EXTRACTO", 383.8, "MENSUAL"),
                line(88.7, 332.0, "Cuenta", 360.0, "de", 371.1, "Inversión:", 428.0, "1234567890123"),
                line(99.7, 332.0, "Desde:", 360.0, "20261001", 428.0, "Hasta:", 458.0, "20261031"),
                line(110.6, 332.0, "Valor", 352.3, "Unidad", 379.8, "al", 388.3, "Final:", 428.0, "50.300,12004802"),
                line(122.0, 332.0, "Rentabilidad", 378.7, "Periodo:", 428.0, "5,25", 445.8, "%", 455.1, "NETA"),
                line(155.6, 332.0, "SOBRE", 358.4, "VALOR", 383.5, "DE", 395.2, "LA", 405.3, "CARTERA", 440.2, "1,50",
                        455.7, "%", 463.5, "ANUAL"),
                line(296.2, 369.1, "MOVIMIENTOS", 532.3, "SALDO"),
                line(302.2, 28.3, "FECHA.", 151.8, "TRANSACCIÓN"),
                line(311.4, 309.8, "VALOR", 339.4, "EN", 352.7, "PESOS", 403.7, "VALOR", 433.3, "EN", 446.6, "UNIDADES"),
                line(326.1, 27.2, "20261014", 70.0, "ADICION", 350.0, "200.000,00", 459.8, "4,00000000", 554.0,
                        "300.000,00"),
                line(339.2, 27.2, "20261020", 70.0, "RETIRO", 98.2, "TRASLA", 350.0, "50.000,00", 459.8, "1,00000000",
                        554.0, "250.000,00"),
                line(352.2, 27.2, "20261020", 70.0, "RETEFTE", 365.5, "100,00", 459.8, "0,00200000", 554.0,
                        "249.900,00"),
                line(626.4, 124.2, "SALDO", 154.1, "ANTERIOR", 350.3, "ADICIONES", 497.2, "RETIROS"),
                line(640.4, 55.8, "VALOR", 85.4, "EN", 98.7, "PESOS", 188.7, "VALOR", 218.3, "EN", 231.6, "UNIDADES"),
                line(655.2, 58.6, "100.000,00", 201.3, "2,00000000", 345.5, "200.000,00", 488.0, "50.000,00"),
                line(672.4, 63.8, "REND.", 90.9, "NETOS", 207.5, "RETENCIÓN", 413.2, "NUEVO", 443.8, "SALDO"),
                line(687.4, 55.8, "VALOR", 85.4, "EN", 98.7, "PESOS", 195.8, "VALOR", 225.4, "EN", 238.7, "PESOS"),
                line(704.2, 69.4, "1.500,00", 214.8, "100,00", 340.1, "251.400,00", 485.3, "4,99800000"),
                line(722.4, 37.9, "www.fiduciariabancolombia.com")));
    }

    private static void assertCheck(Throwable e, Check expected) {
        assertThat(e).isInstanceOf(StatementReconciliationException.class);
        assertThat(((StatementReconciliationException) e).check()).isEqualTo(expected);
    }

    @Test
    void readsTheFundAndReconcilesIt() {
        var statements = parser.parse(base());

        assertThat(statements).hasSize(1);
        FundStatement fund = (FundStatement) statements.get(0);
        assertThat(fund.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
        assertThat(fund.period().from()).isEqualTo(LocalDate.of(2026, 10, 1));
        assertThat(fund.period().to()).isEqualTo(LocalDate.of(2026, 10, 31));
        assertThat(fund.openingBalance().money().amount()).isEqualByComparingTo("100000.00");
        assertThat(fund.closingBalance().money().amount()).isEqualByComparingTo("251400.00");
        assertThat(fund.closingUnits().value()).isEqualByComparingTo("4.998");
    }

    @Test
    void typesEachMovementAndAddsTheNetYieldAsOneInterestMovement() {
        FundStatement fund = (FundStatement) parser.parse(base()).get(0);

        assertThat(fund.transactions()).extracting(t -> t.type()).containsExactly(TransactionType.FUND_DEPOSIT,
                TransactionType.FUND_WITHDRAWAL, TransactionType.WITHHOLDING_TAX, TransactionType.INTEREST);
        assertThat(fund.transactions().get(0).amount().amount()).isEqualByComparingTo("200000.00");
        assertThat(fund.transactions().get(1).amount().amount()).isEqualByComparingTo("-50000.00");
        assertThat(fund.transactions().get(2).amount().amount()).isEqualByComparingTo("-100.00");
        // The yield is not a printed row: it is generated at the end of the period.
        assertThat(fund.transactions().get(3).amount().amount()).isEqualByComparingTo("1500.00");
        assertThat(fund.transactions().get(3).date()).isEqualTo(LocalDate.of(2026, 10, 31));
    }

    @Test
    void recognisesOnlyAFundStatement() {
        assertThat(parser.supports(base())).isTrue();
        assertThat(parser.supports(document(page(1, 612, 792, line(50.0, 40.0, "otro", 80.0, "documento")))))
                .isFalse();
    }

    @Test
    void aNewBalanceThatDoesNotAddUpFailsTheBalanceEquation() {
        ExtractedDocument broken = replace(base(), "251.400,00", "251.401,00");

        assertThatThrownBy(() -> parser.parse(broken)).satisfies(e -> assertCheck(e, Check.BALANCE_EQUATION));
    }

    @Test
    void aWithholdingRowThatDoesNotMatchTheSummaryFails() {
        ExtractedDocument broken = replace(base(), "100,00", "101,00");

        assertThatThrownBy(() -> parser.parse(broken)).satisfies(e -> assertCheck(e, Check.WITHHOLDING));
    }

    @Test
    void aUnitValueThatDoesNotMatchTheBalanceFails() {
        ExtractedDocument broken = replace(base(), "50.300,12004802", "51.000,00000000");

        assertThatThrownBy(() -> parser.parse(broken)).satisfies(e -> assertCheck(e, Check.UNIT_VALUE));
    }

    @Test
    void anUnknownMovementCodeFailsLoudly() {
        ExtractedDocument broken = replace(base(), "ADICION", "OTRO");

        assertThatThrownBy(() -> parser.parse(broken)).isInstanceOf(StatementParseException.class)
                .satisfies(e -> assertThat(((StatementParseException) e).code()).endsWith("unrecognizedLine"));
    }
    @Test
    void translatesItsFiguresToTheCommonFacts() {
        FundStatement statement = (FundStatement) parser.parse(base()).get(0);

        assertThat(statement.facts()).extracting(fact -> fact.kind().name())
                .containsExactly("INVESTMENT_RETURN", "TAX");
        assertThat(statement.facts()).allSatisfy(fact -> assertThat(fact.value().source().fileSha256())
                .isEqualTo(statement.fileSha256()));
    }
}
