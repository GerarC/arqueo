package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.SyntheticPages.document;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.SyntheticPages.line;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.SyntheticPages.page;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The older layout of the Bancolombia credit card statement (2024): the payment coupon, the two summary boxes and the
 * movements table on one page per currency. The documents are built here with invented values.
 */
class BancolombiaLegacyCardParserTest {

    private final BancolombiaLegacyCardParser parser = new BancolombiaLegacyCardParser();

    /** A pesos page: previous balance 500, one purchase of 1,000 and one payment of 500, optionally a cash advance. */
    private static ExtractedDocument pesosPage(String paymentRow, boolean withAdvance, String unknownCell) {
        String advances = withAdvance ? "200.00" : "0.00";
        String otherCharges = withAdvance ? "10.00" : "0.00";
        String total = withAdvance ? "1,210.00" : "1,000.00";
        String available = withAdvance ? "998,790.00" : "999,000.00";
        List<List<TextWord>> lines = new ArrayList<>(List.of(
                line(24.0, 250.0, "CUPÓN", 280.0, "DE", 295.0, "PAGO", 315.0, "EN:", 330.0, "PESOS"),
                line(80.0, 500.0, "Tarjeta:"),
                line(93.0, 500.0, "************0081"),
                line(250.0, 100.0, "ESTADO", 130.0, "DE", 145.0, "CUENTA", 175.0, "EN:", 190.0, "PESOS"),
                line(341.0, 75.0, "Cupo", 93.0, "Total", 210.0, "Cupo", 229.0, "de", 238.0, "Avances", 420.0,
                        "Período", 446.0, "Facturado"),
                line(354.0, 70.0, "$", 75.8, "1,000,000.00", 210.0, "$", 215.8, "0.00", 353.0, "Desde:", 382.0,
                        "30/04/2024", 500.0, "Hasta:", 525.0, "30/05/2024"),
                line(366.0, 65.0, "Disponible", 99.0, "Total", 205.0, "Disponible", 239.0, "Avances"),
                line(381.0, 70.0, "$", 75.8, available, 210.0, "$", 215.8, "0.00"),
                line(403.0, 65.0, "Tasas", 85.0, "de", 95.0, "interés", 265.0, "Resumen", 297.0, "Saldo", 317.0,
                        "Total", 455.0, "Resumen", 487.0, "Pago", 505.0, "Mínimo"),
                line(417.0, 215.0, "Saldo", 232.0, "anterior", 363.0, "500.00", 420.0, "Saldo", 437.0, "en", 445.0,
                        "mora", 563.0, "0.00"),
                line(424.0, 215.0, "+", 220.0, "Compras", 246.0, "del", 256.0, "mes", 360.0, "1,000.00"),
                line(431.0, 215.0, "+", 220.0, "Intereses", 247.0, "de", 255.0, "mora", 378.0, "0.00"),
                line(439.0, 215.0, "+", 220.0, "Intereses", 247.0, "corrientes", 378.0, "0.00"),
                line(446.0, 215.0, "+", 220.0, "Avances", 378.0, advances),
                line(453.0, 215.0, "+", 220.0, "Otros", 237.0, "cargos", 378.0, otherCharges),
                line(460.0, 215.0, "-", 219.0, "Pagos", 237.0, "/", 241.0, "abonos", 363.0, "500.00"),
                line(467.0, 215.0, "Saldo", 232.0, "a", 237.0, "favor", 378.0, "0.00"),
                line(473.0, 215.0, "=", 220.0, "Pagos", 239.0, "total", 363.0, total, 420.0, "=", 425.0, "Pago",
                        441.0, "mínimo", 563.0, "100.00"),
                line(521.0, 35.0, "Número", 62.0, "de", 93.0, "Fecha", 115.0, "de"),
                line(526.0, 185.0, "Descripción", 292.0, "Valor", 310.0, "Original", 430.0, "Cargos", 460.0,
                        "Abonos"),
                line(543.0, 35.0, "T00001", 92.0, "10/05/2024", 135.0, "TEST", 160.0, "SHOP", 318.0, "1,000.00",
                        474.0, "0.00", 540.0, "0.00", 571.0, "1/1"),
                line(551.0, 35.0, "C00001", 92.0, "12/05/2024", 135.0, "ABONO", 158.0, "SUCURSAL", 192.0, "VIRTUAL",
                        313.0, paymentRow, 454.0, paymentRow, 540.0, "0.00")));
        if (withAdvance) {
            lines.add(line(559.0, 35.0, "000000", 92.0, "13/05/2024", 135.0, "COMISION", 170.0, "AVANCE", 318.0,
                    "10.00", 459.0, "10.00", 540.0, "0.00"));
            lines.add(line(567.0, 35.0, "C00002", 92.0, "13/05/2024", 135.0, "AVANCE", 165.0, "SUCURSAL", 318.0,
                    "200.00", 474.0, "0.00", 540.0, "0.00", 571.0, "1/12"));
        }
        if (unknownCell != null) {
            lines.add(line(575.0, 35.0, "T00002", 92.0, "14/05/2024", 135.0, "OTHER", 318.0, "0.00", 474.0,
                    unknownCell));
        }
        List<TextWord> words = lines.stream().flatMap(List::stream).toList();
        return document(new PageContent(1, 595, 842, words));
    }

    @Test
    void parsesAPesosPageWithItsRowsAndReconciles() {
        CardStatement statement = (CardStatement) single(parser.parse(pesosPage("500.00-", false, null)));

        assertThat(statement.period().from()).isEqualTo(LocalDate.of(2024, 5, 1));
        assertThat(statement.period().to()).isEqualTo(LocalDate.of(2024, 5, 30));
        assertThat(statement.transactions()).hasSize(2);
        assertThat(statement.closingBalance().money()).isEqualTo(Money.of("-1000", "COP"));
        assertThat(statement.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
        assertThat(parser.id()).isEqualTo("bancolombia-card-legacy");
    }

    @Test
    void readsACashAdvanceAndItsCommissionAndReconcilesThem() {
        CardStatement statement = (CardStatement) single(parser.parse(pesosPage("500.00-", true, null)));

        assertThat(statement.transactions()).hasSize(4);
        assertThat(statement.closingBalance().money()).isEqualTo(Money.of("-1210", "COP"));
    }

    @Test
    void failsWhenThePaymentRowsDoNotMatchThePrintedPayments() {
        assertThatThrownBy(() -> parser.parse(pesosPage("400.00-", false, null)))
                .isInstanceOfSatisfying(StatementReconciliationException.class,
                        e -> assertThat(e.check()).isEqualTo(Check.TOTAL_CREDITS));
    }

    @Test
    void failsOnAnUnknownCellAfterTheRowValue() {
        assertThatThrownBy(() -> parser.parse(pesosPage("500.00-", false, "XYZ")))
                .isInstanceOf(StatementParseException.class)
                .hasMessageContaining("unrecognizedLine");
    }

    @Test
    void recognisesOnlyTheOlderLayout() {
        ExtractedDocument legacy = pesosPage("500.00-", false, null);

        assertThat(parser.supports(legacy)).isTrue();
        assertThat(new BancolombiaCardParser().supports(legacy)).isFalse();
        assertThat(parser.supports(document(page(1, 595, 842, line(30.0, 40.0, "other"))))).isFalse();
    }

    private static Statement single(List<Statement> statements) {
        assertThat(statements).hasSize(1);
        return statements.getFirst();
    }
    @Test
    void translatesItsFiguresToTheCommonFacts() {
        CardStatement statement = (CardStatement) single(parser.parse(pesosPage("500.00-", false, null)));

        assertThat(statement.facts()).extracting(fact -> fact.kind().name())
                .containsExactly("INTEREST_CHARGED", "INTEREST_CHARGED", "FEE_CHARGED", "CREDIT_LIMIT", "CREDIT_AVAILABLE", "MINIMUM_PAYMENT", "TOTAL_PAYMENT");
        assertThat(statement.facts()).allSatisfy(fact -> assertThat(fact.value().source().fileSha256())
                .isEqualTo(statement.fileSha256()));
    }
}
