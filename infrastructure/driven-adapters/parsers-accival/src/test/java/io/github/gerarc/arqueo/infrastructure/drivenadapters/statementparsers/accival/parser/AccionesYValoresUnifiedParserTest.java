package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.parser;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.*;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioFigure;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioSnapshot;
import io.github.gerarc.arqueo.domain.statement.model.PositionKind;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.SyntheticPages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Small synthetic unified statement with invented values: the summary page, the landscape detail page and one fund
 * page, laid out like the real ones. The negative cases change one word.
 */
class AccionesYValoresUnifiedParserTest {

    private final AcciValUnifiedParser parser = new AcciValUnifiedParser();

    private static ExtractedDocument base() {
        var summary = page(1, 596, 842,
                line(50.7, 321.7, "Extracto", 395.5, "de", 422.5, "Inversiones"),
                line(69.9, 372.4, "31", 387.4, "de", 402.4, "Octubre", 443.8, "2026"),
                line(197.1, 46.5, "Resumen"),
                line(221.8, 60.3, "Activos"),
                line(246.4, 86.1, "Saldos", 116.1, "en", 128.7, "Efectivo", 493.6, "$", 501.4, "50.000,00"),
                line(271.0, 86.1, "Renta", 112.5, "Variable", 499.0, "$", 506.8, "20.000,00"),
                line(295.6, 86.1, "Renta", 112.5, "Fija", 522.4, "$", 530.2, "0,00"),
                line(320.2, 86.1, "Repos", 114.3, "Activos", 522.4, "$", 530.2, "0,00"),
                line(344.8, 86.1, "Simultáneas", 139.5, "Activas", 522.4, "$", 530.2, "0,00"),
                line(369.4, 86.1, "Fondo", 114.9, "de", 127.5, "Inversión", 168.3, "Colectiva", 493.6, "$", 501.4,
                        "251.400,00"),
                line(394.0, 86.1, "Renta", 112.5, "Variable", 149.1, "-", 155.1, "Repo", 179.1, "y", 186.3, "otras",
                        209.8, "garantías", 522.4, "$", 530.2, "0,00"),
                line(418.6, 86.1, "Renta", 112.5, "Fija", 129.3, "-", 135.3, "Simultáneas", 188.7, "y", 195.9, "otras",
                        219.4, "garantías", 522.4, "$", 530.2, "0,00"),
                line(443.2, 86.1, "Total", 111.9, "Activos", 492.4, "$", 500.2, "321.400,00"),
                line(467.8, 60.3, "Pasivos"),
                line(492.4, 86.1, "Repos", 114.3, "Pasivos", 522.4, "$", 530.2, "0,00"),
                line(517.0, 86.1, "Simultáneas", 139.5, "Pasivas", 522.4, "$", 530.2, "0,00"),
                line(541.6, 86.1, "Total", 111.9, "Pasivos", 521.8, "$", 529.6, "0,00"),
                line(572.9, 60.3, "Total", 86.1, "Portafolio", 492.4, "$", 500.2, "321.400,00"));
        var detail = page(2, 842, 596,
                line(49.5, 504.0, "Extracto", 577.8, "de", 603.6, "Inversiones"),
                line(69.3, 554.4, "31", 569.4, "de", 584.4, "Octubre", 625.8, "2026"),
                line(98.1, 40.5, "Activos", 718.9, "$", 730.9, "321.400,00"),
                line(123.4, 40.5, "Saldos", 78.9, "en", 95.1, "Efectivo", 738.7, "$", 747.7, "50.000,00"),
                line(147.4, 179.5, "Cuenta", 375.5, "Saldo", 397.7, "Disponible", 496.5, "Saldo", 518.7, "en", 529.5,
                        "Canje", 612.3, "Saldo", 634.5, "Bloqueado", 733.3, "Saldo", 755.5, "Total"),
                line(160.6, 119.5, "123456-Ejemplo", 175.3, "Nombre", 382.1, "$", 388.7, "50.000,00", 512.1, "$", 518.7,
                        "0,00", 630.9, "$", 637.5, "0,00", 740.1, "$", 747.1, "50.000,00"),
                line(183.4, 40.5, "Renta", 74.1, "Variable", 744.7, "$", 753.7, "20.000,00"),
                line(207.4, 75.6, "Nemotecnico", 194.8, "Fecha", 218.8, "Compra", 308.6, "Cantidad", 402.5, "Precio",
                        427.1, "Compra", 539.7, "Precio", 564.3, "Valoración", 693.7, "Valor"),
                line(220.6, 84.6, "EJEMPLOA", 203.2, "9/04/2024", 321.8, "4", 410.0, "$", 416.6, "4.000,00", 552.0, "$",
                        558.6, "5.000,00", 703.9, "$", 710.5, "20.000,00"),
                line(243.4, 40.5, "Fondo", 76.5, "de", 92.7, "Inversión", 145.0, "Colectiva", 738.7, "$", 747.7,
                        "251.400,00"),
                line(267.4, 234.7, "Fondo", 258.7, "de", 269.5, "Inversión", 302.0, "Colectiva", 574.2, "Fideicomiso",
                        722.5, "Saldo"),
                line(280.6, 202.3, "FIC", 216.7, "ABIERTO", 252.7, "EJEMPLO", 573.0, "1-123456789", 709.9, "$", 716.5,
                        "251.400,00"),
                line(326.3, 40.5, "Pasivos", 762.1, "$", 774.1, "0,00"));
        var fund = page(3, 596, 842,
                line(95.4, 415.8, "Extracto", 475.7, "Fondos"),
                line(168.0, 303.9, "Comisión", 345.5, "fija", 360.3, "de", 372.8, "1.2%", 395.3, "E.A"),
                line(203.6, 303.9, "Valor", 321.7, "Unidad", 346.0, "Final"),
                line(210.1, 46.3, "Encargo", 168.6, "Rentabilidad", 209.5, "por", 222.0, "Valor", 239.8, "Unidad"),
                line(212.5, 303.9, "$", 311.6, "50.300,120048"),
                line(219.0, 46.3, "1-123456789", 168.6, "5,25", 197.7, "%", 207.8, "E.A"),
                line(227.9, 303.9, "Fecha", 324.1, "Inicio", 343.1, "Extracto", 423.2, "Fecha", 443.4, "Fin", 454.7,
                        "Extracto"),
                line(236.0, 303.9, "octubre-01-2026", 423.2, "octubre-31-2026"),
                line(266.5, 98.8, "Concepto", 200.9, "Valor", 222.3, "Pesos", 276.0, "Valor", 297.4, "Unidades"),
                line(279.0, 46.9, "Saldo", 65.9, "anterior", 236.8, "$", 242.8, "100.000,00", 318.1, "2,000000"),
                line(291.4, 46.9, "Adiciones", 214.3, "$", 220.2, "200.000,00", 318.1, "4,000000"),
                line(303.9, 46.9, "Retiros", 236.8, "$", 242.8, "50.000,00", 318.1, "1,000000"),
                line(316.4, 46.9, "GMF", 236.8, "$", 242.8, "0,00", 344.9, "0"),
                line(328.8, 46.9, "Rendimientos", 236.8, "$", 242.8, "1.500,00", 344.9, "0"),
                line(341.3, 46.9, "Pago", 64.7, "de", 74.2, "rendimientos", 236.8, "$", 242.8, "0,00", 344.9, "0"),
                line(353.8, 46.9, "Retención", 80.1, "en", 89.6, "la", 96.8, "fuente", 236.8, "$", 242.8, "100,00",
                        318.1, "0,002000"),
                line(366.2, 46.9, "Entradas", 75.4, "por", 87.9, "reclasificación", 236.8, "$", 242.8, "0,00", 344.9,
                        "0"),
                line(378.7, 46.9, "Salidas", 70.0, "por", 82.5, "reclasificación", 236.8, "$", 242.8, "0,00", 344.9,
                        "0"),
                line(391.2, 46.9, "Nuevo", 69.5, "saldo", 214.3, "$", 220.2, "251.400,00", 318.1, "4,998000"),
                line(413.7, 72.4, "Fecha", 98.5, "Transacción", 213.7, "Transacción", 331.5, "Valor", 406.0, "Unidades",
                        496.8, "Saldo"),
                line(429.7, 41.0, "14/10/2026", 179.9, "ADICION", 338.9, "$", 346.6, "200.000,00", 422.6, "4,000000",
                        505.1, "$", 512.8, "300.000,00"),
                line(445.8, 41.0, "20/10/2026", 179.9, "CANCELACION", 338.9, "$", 346.6, "50.000,00", 422.6,
                        "1,000000", 505.1, "$", 512.8, "250.000,00"),
                line(461.8, 41.0, "20/10/2026", 179.9, "RTE/FTE", 351.4, "$", 359.1, "100,00", 422.6, "0,002000",
                        505.1, "$", 512.8, "249.900,00"));
        return document(summary, detail, fund);
    }

    private static void assertCheck(Throwable e, Check... expected) {
        assertThat(e).isInstanceOf(StatementReconciliationException.class);
        assertThat(((StatementReconciliationException) e).check()).isIn((Object[]) expected);
    }

    @Test
    void returnsThePortfolioFirstAndThenTheFund() {
        var statements = parser.parse(base());

        assertThat(statements).hasSize(2);
        assertThat(statements.get(0)).isInstanceOf(PortfolioSnapshot.class);
        assertThat(statements.get(1)).isInstanceOf(FundStatement.class);
        assertThat(statements).allSatisfy(s -> assertThat(s.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED));
    }

    @Test
    void readsTheSnapshotFiguresAndPositions() {
        PortfolioSnapshot snapshot = (PortfolioSnapshot) parser.parse(base()).get(0);

        assertThat(snapshot.account().kind()).isEqualTo(AccountKind.BROKERAGE);
        assertThat(snapshot.asOf()).isEqualTo(LocalDate.of(2026, 10, 31));
        assertThat(snapshot.period().from()).isEqualTo(LocalDate.of(2026, 10, 1));
        assertThat(snapshot.figures().get(PortfolioFigure.TOTAL_PORTFOLIO).money().amount())
                .isEqualByComparingTo("321400.00");
        // The funds are accounts of their own, so the brokerage account keeps the total without them.
        assertThat(snapshot.closingBalance().money().amount()).isEqualByComparingTo("70000.00");
        assertThat(snapshot.figures().get(PortfolioFigure.COLLECTIVE_FUNDS).money().amount())
                .isEqualByComparingTo("251400.00");
        assertThat(snapshot.positions()).extracting(p -> p.kind())
                .containsExactly(PositionKind.CASH_ACCOUNT, PositionKind.EQUITY, PositionKind.FUND);
        // The holder's name next to the cash account code is never kept: only the last four digits.
        assertThat(snapshot.positions().get(0).label()).isEqualTo("****3456");
    }

    @Test
    void readsTheFundWithItsYieldAndMovements() {
        FundStatement fund = (FundStatement) parser.parse(base()).get(1);

        assertThat(fund.closingBalance().money().amount()).isEqualByComparingTo("251400.00");
        assertThat(fund.transactions()).extracting(t -> t.type()).containsExactly(TransactionType.FUND_DEPOSIT,
                TransactionType.FUND_WITHDRAWAL, TransactionType.WITHHOLDING_TAX, TransactionType.INTEREST);
    }

    @Test
    void aFundMovementDatedWithAOneDigitDayIsKept() {
        // The statement prints 4/10/2026 without a leading zero; the row must not be skipped (totals would not match).
        ExtractedDocument oneDigitDay = replaceAt(base(), 429.7, "14/10/2026", "4/10/2026");

        FundStatement fund = (FundStatement) parser.parse(oneDigitDay).get(1);

        assertThat(fund.transactions()).hasSize(4);
        assertThat(fund.transactions().get(0).date()).isEqualTo(LocalDate.of(2026, 10, 4));
    }

    @Test
    void aFundBalanceThatDiffersFromTheSummaryFails() {
        // The fund row of the detail page is the 280.6 line.
        ExtractedDocument broken = replaceAt(base(), 280.6, "251.400,00", "251.500,00");

        assertThatThrownBy(() -> parser.parse(broken))
                .satisfies(e -> assertCheck(e, Check.POSITIONS_TOTAL, Check.FUND_CROSS_CHECK));
    }

    @Test
    void anAssetsTotalThatDoesNotAddUpFails() {
        ExtractedDocument broken = replaceAt(base(), 443.2, "321.400,00", "321.401,00");

        assertThatThrownBy(() -> parser.parse(broken))
                .satisfies(e -> assertCheck(e, Check.ASSETS_TOTAL, Check.PORTFOLIO_TOTAL));
    }

    @Test
    void figuresWithoutASampleFailLoudly() {
        ExtractedDocument fixedIncome = replaceAt(base(), 295.6, "0,00", "10,00");
        ExtractedDocument gmf = replaceAt(base(), 316.4, "0,00", "5,00");

        assertThatThrownBy(() -> parser.parse(fixedIncome)).isInstanceOf(StatementParseException.class)
                .satisfies(e -> assertThat(((StatementParseException) e).code()).endsWith("unsupportedFigure"));
        assertThatThrownBy(() -> parser.parse(gmf)).isInstanceOf(StatementParseException.class)
                .satisfies(e -> assertThat(((StatementParseException) e).code()).endsWith("unsupportedFigure"));
    }

    /** Cash and one share only: the detail page prints no fund section and the statement has no fund page. */
    private static ExtractedDocument withoutFunds(String summaryFunds, String summaryTotal) {
        var summary = page(1, 596, 842,
                line(50.7, 321.7, "Extracto", 395.5, "de", 422.5, "Inversiones"),
                line(69.9, 372.4, "30", 387.4, "de", 402.4, "Abril", 443.8, "2024"),
                line(197.1, 46.5, "Resumen"),
                line(221.8, 60.3, "Activos"),
                line(246.4, 86.1, "Saldos", 116.1, "en", 128.7, "Efectivo", 493.6, "$", 501.4, "50.000,00"),
                line(271.0, 86.1, "Renta", 112.5, "Variable", 499.0, "$", 506.8, "20.000,00"),
                line(295.6, 86.1, "Renta", 112.5, "Fija", 522.4, "$", 530.2, "0,00"),
                line(320.2, 86.1, "Repos", 114.3, "Activos", 522.4, "$", 530.2, "0,00"),
                line(344.8, 86.1, "Simultáneas", 139.5, "Activas", 522.4, "$", 530.2, "0,00"),
                line(369.4, 86.1, "Fondo", 114.9, "de", 127.5, "Inversión", 168.3, "Colectiva", 522.4, "$", 530.2,
                        summaryFunds),
                line(394.0, 86.1, "Renta", 112.5, "Variable", 149.1, "-", 155.1, "Repo", 179.1, "y", 186.3, "otras",
                        209.8, "garantías", 522.4, "$", 530.2, "0,00"),
                line(418.6, 86.1, "Renta", 112.5, "Fija", 129.3, "-", 135.3, "Simultáneas", 188.7, "y", 195.9, "otras",
                        219.4, "garantías", 522.4, "$", 530.2, "0,00"),
                line(443.2, 86.1, "Total", 111.9, "Activos", 492.4, "$", 500.2, summaryTotal),
                line(467.8, 60.3, "Pasivos"),
                line(492.4, 86.1, "Repos", 114.3, "Pasivos", 522.4, "$", 530.2, "0,00"),
                line(517.0, 86.1, "Simultáneas", 139.5, "Pasivas", 522.4, "$", 530.2, "0,00"),
                line(541.6, 86.1, "Total", 111.9, "Pasivos", 521.8, "$", 529.6, "0,00"),
                line(572.9, 60.3, "Total", 86.1, "Portafolio", 492.4, "$", 500.2, summaryTotal));
        var detail = page(2, 842, 596,
                line(49.5, 504.0, "Extracto", 577.8, "de", 603.6, "Inversiones"),
                line(69.3, 554.4, "30", 569.4, "de", 584.4, "Abril", 625.8, "2024"),
                line(98.1, 40.5, "Activos", 718.9, "$", 730.9, "70.000,00"),
                line(123.4, 40.5, "Saldos", 78.9, "en", 95.1, "Efectivo", 738.7, "$", 747.7, "50.000,00"),
                line(147.4, 179.5, "Cuenta", 375.5, "Saldo", 397.7, "Disponible", 496.5, "Saldo", 518.7, "en", 529.5,
                        "Canje", 612.3, "Saldo", 634.5, "Bloqueado", 733.3, "Saldo", 755.5, "Total"),
                line(160.6, 119.5, "123456-Ejemplo", 175.3, "Nombre", 382.1, "$", 388.7, "50.000,00", 512.1, "$", 518.7,
                        "0,00", 630.9, "$", 637.5, "0,00", 740.1, "$", 747.1, "50.000,00"),
                line(183.4, 40.5, "Renta", 74.1, "Variable", 744.7, "$", 753.7, "20.000,00"),
                line(207.4, 75.6, "Nemotecnico", 194.8, "Fecha", 218.8, "Compra", 308.6, "Cantidad", 402.5, "Precio",
                        427.1, "Compra", 539.7, "Precio", 564.3, "Valoración", 693.7, "Valor"),
                line(220.6, 84.6, "EJEMPLOA", 203.2, "9/04/2024", 321.8, "4", 410.0, "$", 416.6, "4.000,00", 552.0, "$",
                        558.6, "5.000,00", 703.9, "$", 710.5, "20.000,00"),
                line(243.4, 40.5, "Pasivos", 762.1, "$", 774.1, "0,00"));
        return document(summary, detail);
    }

    @Test
    void aStatementWithoutFundsIsReadFromThePortfolioPagesAlone() {
        var statements = parser.parse(withoutFunds("0,00", "70.000,00"));

        assertThat(statements).hasSize(1);
        PortfolioSnapshot snapshot = (PortfolioSnapshot) statements.get(0);
        assertThat(snapshot.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
        assertThat(snapshot.asOf()).isEqualTo(LocalDate.of(2024, 4, 30));
        assertThat(snapshot.positions()).extracting(p -> p.kind())
                .containsExactly(PositionKind.CASH_ACCOUNT, PositionKind.EQUITY);
    }

    @Test
    void aFundBalanceInTheSummaryWithNoFundSectionFails() {
        // The summary claims 1.000,00 in funds but the detail page has no fund section: nothing backs the figure.
        ExtractedDocument broken = withoutFunds("1.000,00", "71.000,00");

        assertThatThrownBy(() -> parser.parse(broken)).satisfies(e -> assertCheck(e, Check.POSITIONS_TOTAL));
    }

    @Test
    void recognisesOnlyAUnifiedStatement() {
        assertThat(parser.supports(base())).isTrue();
        assertThat(parser.supports(document(page(1, 612, 792, line(50.0, 40.0, "otro", 80.0, "documento")))))
                .isFalse();
        assertThat(List.of(parser.id())).containsExactly("acciones-y-valores-unified");
    }
    @Test
    void translatesTheFundFiguresToTheCommonFacts() {
        FundStatement fund = (FundStatement) parser.parse(base()).get(1);

        assertThat(fund.facts()).extracting(fact -> fact.kind().name())
                .containsExactly("INVESTMENT_RETURN", "TAX");
        assertThat(fund.facts()).allSatisfy(fact -> assertThat(fact.value().source().fileSha256())
                .isEqualTo(fund.fileSha256()));
    }
}
