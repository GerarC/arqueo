package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.importing.adapter;

import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImporterContribution;
import io.github.gerarc.arqueo.pluginapi.domain.parser.exception.StatementFormatException;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.MovementKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedStatement;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedTransaction;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.Position;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PluginStatementImporterTest {

    private static final String SHA = "c".repeat(64);
    private static final Position AT = new Position(1, 1);

    private static ParsedStatement statement(String closing) {
        return new ParsedStatement("example-bank", "900011112222", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                "COP", new BigDecimal("100"), AT, new BigDecimal(closing), AT,
                List.of(new ParsedTransaction(LocalDate.of(2026, 1, 5), new BigDecimal("30"), "Deposit",
                        MovementKind.INCOME, AT)));
    }

    private static PluginStatementImporter importer(java.util.function.Supplier<List<ParsedStatement>> reader) {
        return new PluginStatementImporter(new ImporterContribution("csv", "CSV", "csv", content -> reader.get()));
    }

    @Test
    void aStatementThatAddsUpIsReturnedAsReconciled() {
        var statements = importer(() -> List.of(statement("130"))).read(new byte[0], SHA);

        assertThat(statements).singleElement()
                .satisfies(statement -> assertThat(statement.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED));
    }

    @Test
    void aStatementThatDoesNotAddUpIsRefusedWhateverThePluginSays() {
        assertThatThrownBy(() -> importer(() -> List.of(statement("999"))).read(new byte[0], SHA))
                .isInstanceOf(StatementReconciliationException.class);
    }

    @Test
    void aFormatErrorAndABugBecomeParseFailures() {
        assertThatThrownBy(() -> importer(() -> {
            throw new StatementFormatException("badRow", 1, 3);
        }).read(new byte[0], SHA)).isInstanceOf(StatementParseException.class);
        assertThatThrownBy(() -> importer(() -> {
            throw new IllegalStateException("text of the file");
        }).read(new byte[0], SHA)).isInstanceOf(StatementParseException.class)
                .hasMessageNotContaining("text of the file");
    }

    @Test
    void anImporterForPdfIsRefusedAtConstruction() {
        assertThatThrownBy(() -> new ImporterContribution("x", "X", "pdf", content -> List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
