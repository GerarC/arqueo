package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.tools.fixtures.FixtureJson;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.SyntheticPages.document;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.SyntheticPages.line;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.SyntheticPages.page;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The older layout of the Nu account statement (2024): no summary title, other labels for credits and debits, and
 * the movements end at the customer-service heading. The documents are built here with invented values.
 */
class NuLegacyAccountParserTest {

    private final NuAccountParser legacy = NuAccountParser.legacy();
    private final NuAccountParser current = new NuAccountParser();

    /** A month without movements; the opening and closing balances are the only figures that vary. */
    private static ExtractedDocument month(String opening, String closing) {
        return document(
                page(1, 595, 839,
                        line(26.0, 260.0, "Nu.", 275.0, "Colombia", 313.0, "Compañía", 354.0, "de", 365.0,
                                "Financiamiento"),
                        line(281.0, 154.0, "Nu", 168.0, "Placa", 268.0, "Número", 305.0, "de", 318.0, "Cuenta",
                                420.0, "Período"),
                        line(295.0, 154.0, "ABC123", 268.0, "70318264", 420.0, "01", 432.0, "-", 437.0, "30", 451.0,
                                "SEP", 470.0, "2024"),
                        line(453.0, 307.0, "Tu", 320.0, "dinero", 349.0, "al", 359.0, "inicio", 384.0, "del", 400.0,
                                "mes", 512.0, opening),
                        line(485.0, 307.0, "Depósitos", 351.0, "que", 370.0, "hiciste", 512.0, "$0,00"),
                        line(517.0, 307.0, "Pagos", 335.0, "y", 342.0, "retiros", 371.0, "en", 384.0, "el", 394.0,
                                "mes", 512.0, "$0,00"),
                        line(549.0, 307.0, "Impuesto", 349.0, "del", 365.0, "4x1000", 512.0, "$0,00"),
                        line(581.0, 307.0, "Costos", 339.0, "por", 355.0, "retiro", 512.0, "$0,00"),
                        line(615.0, 307.0, "Rendimiento", 363.0, "total", 384.0, "de", 397.0, "tu", 408.0, "cuenta",
                                512.0, "$0,00"),
                        line(653.0, 307.0, "Tu", 320.0, "dinero", 350.0, "a", 357.0, "final", 378.0, "del", 394.0,
                                "mes", 511.0, closing)),
                page(2, 595, 842,
                        line(26.0, 257.0, "Nu.", 272.0, "Colombia", 310.0, "Compañía", 351.0, "de", 363.0,
                                "Financiamiento"),
                        line(126.0, 116.0, "Movimientos"),
                        line(168.0, 121.0, "No", 137.0, "hiciste", 170.0, "movimientos", 234.0, "con", 254.0, "tu",
                                266.0, "Cuenta", 303.0, "Nu", 319.0, "este", 341.0, "mes"),
                        line(546.0, 48.0, "¿Tienes", 101.0, "preguntas", 171.0, "sobre", 212.0, "tu", 229.0,
                                "extracto?")));
    }

    @Test
    void parsesAMonthWithoutMovementsThatReconciles() {
        AccountStatement statement = (AccountStatement) single(legacy.parse(month("$0,00", "$0,00")));

        assertThat(statement.period().from()).isEqualTo(LocalDate.of(2024, 9, 1));
        assertThat(statement.period().to()).isEqualTo(LocalDate.of(2024, 9, 30));
        assertThat(statement.openingBalance().money()).isEqualTo(Money.of("0", "COP"));
        assertThat(statement.transactions()).isEmpty();
        assertThat(statement.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
        assertThat(legacy.id()).isEqualTo("nu-account-legacy");
    }

    @Test
    void rejectsAMonthWhoseBalancesDoNotAddUp() {
        assertThatThrownBy(() -> legacy.parse(month("$1.000,00", "$0,00")))
                .isInstanceOf(StatementReconciliationException.class);
    }

    @Test
    void recognisesOnlyItsOwnLayout() throws IOException {
        ExtractedDocument newer;
        try (InputStream in = getClass().getResourceAsStream("/fixtures/nu-account-synthetic.json")) {
            newer = FixtureJson.read(in);
        }

        assertThat(legacy.supports(month("$0,00", "$0,00"))).isTrue();
        assertThat(current.supports(month("$0,00", "$0,00"))).isFalse();
        assertThat(legacy.supports(newer)).isFalse();
        assertThat(current.supports(newer)).isTrue();
    }

    private static Statement single(List<Statement> statements) {
        assertThat(statements).hasSize(1);
        return statements.getFirst();
    }

}
