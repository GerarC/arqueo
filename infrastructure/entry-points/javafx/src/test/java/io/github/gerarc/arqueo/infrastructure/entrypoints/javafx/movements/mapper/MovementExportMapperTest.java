package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper;

import io.github.gerarc.arqueo.domain.export.model.TabularExport;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented descriptions, amounts and document hashes only. */
class MovementExportMapperTest {

    private static final Messages MESSAGES = new Messages(SupportedLanguage.ENGLISH);
    private static final String SHA = "c".repeat(64);
    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-4000-8000-000000000701");

    private static MovementExportMapper mapper() {
        return new MovementExportMapper(MESSAGES, new EnumLabels(MESSAGES), id -> "Synthetic account");
    }

    @Test
    void rowsUseIsoDatesPlainAmountsAndJoinTheFlagsOfTheMovement() {
        MovementView flagged = new MovementView(UUID.randomUUID(), ACCOUNT, LocalDate.of(2025, 3, 14),
                Money.of("-1250.50", "COP"), "Synthetic transfer", Optional.empty(),
                List.of(new SourceRef(SHA, 2, 17)), TransactionType.INTERNAL_TRANSFER, true, true);

        TabularExport table = mapper().map(List.of(flagged));
        List<String> row = table.rows().get(0);

        assertThat(row.get(0)).isEqualTo("2025-03-14");
        assertThat(row.get(4)).isEqualTo("-1250.50");
        assertThat(row.get(5)).isEqualTo("COP");
        assertThat(row.get(10)).isEqualTo(MESSAGES.get("movements.flag.internal") + " | "
                + MESSAGES.get("movements.flag.anomaly"));
    }

    @Test
    void balanceColumnIsBlankWhenTheStatementPrintedNone() {
        MovementView plain = new MovementView(UUID.randomUUID(), ACCOUNT, LocalDate.of(2025, 3, 15),
                Money.of("20.00", "COP"), "Synthetic shop", Optional.empty(), List.of(new SourceRef(SHA, 1, 9)));

        TabularExport table = mapper().map(List.of(plain));

        assertThat(table.rows().get(0).get(6)).isEmpty();
        assertThat(table.rows().get(0).get(10)).isEmpty();
        assertThat(table.headers()).hasSize(11);
    }
}
