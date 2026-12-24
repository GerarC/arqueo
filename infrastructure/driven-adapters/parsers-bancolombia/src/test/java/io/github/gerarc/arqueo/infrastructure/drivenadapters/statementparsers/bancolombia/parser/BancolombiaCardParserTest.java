package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.*;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.SyntheticPages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Small synthetic card statement (one pesos section, invented values) that follows the layout of the real ones:
 * a summary page and a detail page. The negative cases change one word of it.
 */
class BancolombiaCardParserTest {

    private final BancolombiaCardParser parser = new BancolombiaCardParser();

    private static ExtractedDocument base() {
        var summary = page(1, 612, 792,
                line(32.2, 485.1, "Tarjeta:", 517.0, "************1234"),
                line(188.0, 90.0, "Información", 146.4, "de", 159.4, "la", 169.5, "Tarjeta", 203.2, "*1234"),
                line(203.0, 90.0, "Moneda:", 130.6, "PESOS"),
                line(247.6, 325.5, "Información", 393.3, "de", 408.9, "pago", 438.4, "en", 453.8, "pesos"),
                line(273.8, 68.0, "Deuda", 101.6, "a", 109.8, "la", 120.8, "fecha", 149.7, "de", 164.3, "corte:",
                        287.0, "Periodo", 326.6, "facturado", 473.2, "Pago", 499.9, "Total:"),
                line(292.7, 275.3, "30", 291.5, "sep", 312.6, "-", 319.2, "31", 335.4, "oct.", 358.3, "2026",
                        459.1, "$", 471.1, "146.700,00"),
                line(304.4, 85.8, "$146.700,00"),
                line(318.8, 295.3, "Pagar", 325.1, "antes", 354.1, "de:", 467.1, "Pago", 493.7, "mínimo:"),
                line(328.8, 60.0, "Cupo", 88.3, "total:", 124.0, "$", 132.8, "4.200.000,00"),
                line(340.8, 288.3, "nov.", 321.6, "17,", 346.5, "2026", 459.1, "$", 471.1, "21.700,00"),
                line(343.8, 60.0, "Disponible:", 124.0, "$", 132.8, "4.053.300,00"),
                line(387.6, 110.6, "Resumen", 162.0, "saldo", 193.2, "total", 380.7, "Detalle", 421.7, "del",
                        440.7, "pago", 470.2, "mínimo"),
                line(432.2, 108.0, "+", 115.2, "Saldo", 139.0, "anterior", 210.0, "$", 255.7, "120.000,00"),
                line(447.2, 108.0, "+", 115.2, "Compras", 152.6, "del", 166.7, "mes", 210.0, "$", 250.8, "125.000,00"),
                line(462.2, 108.0, "+", 115.2, "Intereses", 153.0, "de", 164.9, "mora", 210.0, "$", 277.8, "0,00"),
                line(476.2, 108.0, "+", 115.2, "Intereses", 153.0, "corrientes", 210.0, "$", 277.8, "0,00"),
                line(492.2, 108.0, "+", 115.2, "Avances", 210.0, "$", 277.8, "0,00"),
                line(506.2, 108.0, "+", 115.2, "Otros", 139.5, "cargos", 210.0, "$", 255.7, "21.700,00"),
                line(532.2, 108.0, "(-)", 119.3, "Pagos", 145.0, "/", 149.5, "abonos", 210.0, "$", 250.8, "120.000,00"),
                line(547.2, 108.0, "(-)", 119.3, "Saldo", 143.1, "a", 149.8, "favor", 210.0, "$", 277.8, "0,00"));
        var detail = page(2, 612, 792,
                line(32.2, 485.1, "Tarjeta:", 517.0, "************1234"),
                line(51.1, 62.7, "NIT:", 80.5, "800.000.000-1", 180.0, "ESTADO", 206.7, "DE", 217.0, "CUENTA", 244.3, "EN:",
                        266.0, "PESOS"),
                line(80.4, 30.0, "Detalles", 80.2, "del", 100.7, "movimiento"),
                line(205.4, 30.0, "Nuevos", 75.7, "movimientos", 154.2, "entre"),
                line(225.6, 40.0, "Número", 66.8, "de", 275.2, "Valor", 324.3, "N", 329.4, "úmero", 381.7, "Valor",
                        430.9, "%", 437.2, "Interés", 471.9, "%", 478.2, "Interés", 534.3, "Saldo"),
                line(228.6, 93.8, "Fecha", 165.1, "Movimientos"),
                line(232.6, 40.0, "autorización", 264.6, "movimiento", 326.6, "cuotas", 369.2, "Couta/Abono", 431.8,
                        "mensual", 477.3, "anual", 527.1, "pendiente"),
                line(255.6, 40.0, "000000", 85.8, "31/10/2026", 155.6, "CUOTA", 179.1, "DE", 189.4, "MANEJO",
                        265.4, "$", 271.0, "21.700,00", 371.9, "$", 377.5, "21.700,00", 533.5, "$", 539.1, "0,00"),
                line(280.6, 40.0, "C12345", 85.8, "30/10/2026", 142.9, "ABONO", 167.9, "SUCURSAL", 202.2, "VIRTUAL",
                        264.4, "$", 270.0, "-120.000,00", 370.9, "$", 376.5, "-120.000,00", 533.5, "$", 539.1, "0,00"),
                line(305.6, 40.0, "R12345", 85.8, "27/10/2026", 160.8, "TIENDA", 191.1, "EJEMPLO", 265.4, "$",
                        271.0, "85.000,00", 332.3, "1/1", 380.5, "$", 386.1, "0,00", 533.5, "$", 539.1, "0,00"),
                line(330.6, 40.0, "045833", 85.8, "29/09/2026", 162.8, "OTRA", 193.1, "TIENDA", 265.4, "$",
                        271.0, "40.000,00", 332.3, "3/3", 380.5, "$", 386.1, "0,00", 533.5, "$", 539.1, "0,00"));
        return document(summary, detail);
    }

    private static String reason(StatementParseException e) {
        return e.code().substring(e.code().lastIndexOf('.') + 1);
    }

    @Test
    void readsTheSectionAndReconcilesIt() {
        var statements = parser.parse(base());

        assertThat(statements).hasSize(1);
        CardStatement card = (CardStatement) statements.get(0);
        assertThat(card.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
        // The printed start is the previous cut day: the cycle starts the day after.
        assertThat(card.period().from()).isEqualTo(LocalDate.of(2026, 10, 1));
        assertThat(card.period().to()).isEqualTo(LocalDate.of(2026, 10, 31));
        assertThat(card.openingBalance().money().amount()).isEqualByComparingTo("-120000.00");
        assertThat(card.closingBalance().money().amount()).isEqualByComparingTo("-146700.00");
    }

    @Test
    void typesAndSignsEachRowOnTheUsersSide() {
        CardStatement card = (CardStatement) parser.parse(base()).get(0);

        List<Transaction> rows = card.transactions();
        assertThat(rows).hasSize(4);
        assertThat(rows).extracting(t -> t.type()).containsExactlyInAnyOrder(TransactionType.COMMISSION,
                TransactionType.CARD_PAYMENT, TransactionType.UNCLASSIFIED, TransactionType.UNCLASSIFIED);
        assertThat(rows).filteredOn(t -> t.type() == TransactionType.CARD_PAYMENT)
                .singleElement().satisfies(t -> assertThat(t.amount().amount()).isEqualByComparingTo("120000.00"));
        assertThat(rows).filteredOn(t -> t.type() == TransactionType.COMMISSION)
                .singleElement().satisfies(t -> assertThat(t.amount().amount()).isEqualByComparingTo("-21700.00"));
        // A purchase may be dated before the billed period (posted late).
        assertThat(rows).anySatisfy(t -> assertThat(t.date()).isEqualTo(LocalDate.of(2026, 9, 29)));
    }

    @Test
    void aNegativePurchaseRowIsAReversalCountedAsACredit() {
        // The 40.000 purchase becomes a -5.000 reversal; the other purchase and the printed totals move so that the
        // balance equation still holds (purchases +5.000, payments and credits +5.000).
        ExtractedDocument reversal = replace(base(), "40.000,00", "-5.000,00");
        reversal = replace(reversal, "85.000,00", "130.000,00");
        reversal = replaceAt(reversal, 447.2, "125.000,00", "130.000,00");
        reversal = replaceAt(reversal, 532.2, "120.000,00", "125.000,00");

        CardStatement card = (CardStatement) parser.parse(reversal).get(0);

        assertThat(card.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
        assertThat(card.transactions()).filteredOn(t -> t.type() == TransactionType.CARD_REFUND).singleElement()
                .satisfies(t -> assertThat(t.amount().amount()).isEqualByComparingTo("5000.00"));
    }

    @Test
    void recognisesOnlyAStatementOfThisLayout() {
        assertThat(parser.supports(base())).isTrue();
        assertThat(parser.supports(document(page(1, 612, 792, line(50.0, 40.0, "otro", 80.0, "documento")))))
                .isFalse();
    }

    @Test
    void aWrongPrintedDebtFailsTheRoundedDebtCheck() {
        ExtractedDocument broken = replace(base(), "$146.700,00", "$146.701,00");

        assertThatThrownBy(() -> parser.parse(broken)).isInstanceOf(StatementReconciliationException.class)
                .extracting(e -> ((StatementReconciliationException) e).check()).isEqualTo(Check.PRINTED_DEBT);
    }

    @Test
    void aPurchaseRowThatDoesNotMatchThePurchasesOfTheMonthFails() {
        ExtractedDocument broken = replace(base(), "40.000,00", "41.000,00");

        assertThatThrownBy(() -> parser.parse(broken)).isInstanceOf(StatementReconciliationException.class)
                .extracting(e -> ((StatementReconciliationException) e).check()).isEqualTo(Check.TOTAL_DEBITS);
    }

    @Test
    void theCreditLineMustAddUpWhenNoOtherSectionOwes() {
        ExtractedDocument broken = replace(base(), "4.053.300,00", "4.053.301,00");

        assertThatThrownBy(() -> parser.parse(broken)).isInstanceOf(StatementReconciliationException.class)
                .extracting(e -> ((StatementReconciliationException) e).check()).isEqualTo(Check.CREDIT_LINE);
    }

    @Test
    void anInstallmentInTheMiddleOfItsPlanIsNotSupported() {
        ExtractedDocument broken = replace(base(), "3/3", "2/3");

        assertThatThrownBy(() -> parser.parse(broken)).isInstanceOf(StatementParseException.class)
                .satisfies(e -> assertThat(reason((StatementParseException) e)).isEqualTo("unsupportedInstallment"));
    }

    @Test
    void advancesWithAValueHaveNoSampleAndFailLoudly() {
        // The amount of the "Avances" line of the summary box is the "0,00" at y=492.2.
        ExtractedDocument withAdvance = new ExtractedDocument(base().sha256(), base().pages().stream()
                .map(p -> new io.github.gerarc.arqueo.domain.extraction.model.PageContent(p.pageNumber(), p.width(),
                        p.height(), p.words().stream().map(w -> w.y() == 492.2 && w.text().equals("0,00")
                                ? new io.github.gerarc.arqueo.domain.extraction.model.TextWord("10,00", w.x(), w.y(),
                                        w.width(), w.height()) : w).toList()))
                .toList());

        assertThatThrownBy(() -> parser.parse(withAdvance)).isInstanceOf(StatementParseException.class)
                .satisfies(e -> assertThat(reason((StatementParseException) e)).isEqualTo("unsupportedCharge"));
    }

    @Test
    void aMovementDatedAfterTheEndOfThePeriodIsRejected() {
        ExtractedDocument broken = replace(base(), "27/10/2026", "02/11/2026");

        assertThatThrownBy(() -> parser.parse(broken)).isInstanceOf(StatementParseException.class)
                .satisfies(e -> assertThat(reason((StatementParseException) e)).isEqualTo("dateOutsidePeriod"));
    }

    @Test
    void theBalanceKeepsItsScale() {
        CardStatement card = (CardStatement) parser.parse(base()).get(0);

        assertThat(card.closingBalance().money().amount()).isEqualTo(new BigDecimal("-146700.00"));
    }
    @Test
    void translatesItsFiguresToTheCommonFacts() {
        CardStatement statement = (CardStatement) parser.parse(base()).get(0);

        assertThat(statement.facts()).extracting(fact -> fact.kind().name())
                .containsExactly("INTEREST_CHARGED", "INTEREST_CHARGED", "FEE_CHARGED", "CREDIT_LIMIT", "CREDIT_AVAILABLE", "MINIMUM_PAYMENT", "TOTAL_PAYMENT");
        assertThat(statement.facts()).allSatisfy(fact -> assertThat(fact.value().source().fileSha256())
                .isEqualTo(statement.fileSha256()));
    }
}
