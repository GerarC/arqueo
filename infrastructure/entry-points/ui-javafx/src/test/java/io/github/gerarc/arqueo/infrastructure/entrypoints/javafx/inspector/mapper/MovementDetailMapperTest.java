package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.mapper;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetail;
import io.github.gerarc.arqueo.domain.movement.model.MovementSourceDetail;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.model.SourceVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.viewmodel.MovementDetailVm;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented descriptions, amounts and document hashes only. */
class MovementDetailMapperTest {

    private static final Messages MESSAGES = new Messages(SupportedLanguage.ENGLISH);
    private static final String SHA = "b".repeat(64);
    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-4000-8000-000000000901");

    private static MovementDetailMapper mapper() {
        return new MovementDetailMapper(MESSAGES, new DisplayFormats(Locale.US), new EnumLabels(MESSAGES),
                id -> Optional.of("Synthetic account"));
    }

    private static MovementSourceDetail source(String description, int page) {
        return new MovementSourceDetail(new SourceRef(SHA, page, 4), LocalDate.of(2025, 2, 1), description,
                Optional.empty());
    }

    @Test
    void theDescriptionShownIsTheOneOfThePrimarySource() {
        MovementDetail detail = new MovementDetail(UUID.randomUUID(), ACCOUNT, LocalDate.of(2025, 2, 10),
                Money.of("-45.00", "COP"), TransactionType.PURCHASE, FlowKind.EXPENSE, false,
                List.of(source("Synthetic primary", 1), source("Synthetic secondary", 2)));

        MovementDetailVm vm = mapper().map(detail);

        assertThat(vm.description()).isEqualTo("Synthetic primary");
        assertThat(vm.sources()).extracting(SourceVm::description)
                .containsExactly("Synthetic primary", "Synthetic secondary");
    }

    @Test
    void internalFlagAndKindTextFollowTheMovement() {
        MovementDetail detail = new MovementDetail(UUID.randomUUID(), ACCOUNT, LocalDate.of(2025, 2, 10),
                Money.of("-300.00", "COP"), TransactionType.INTERNAL_TRANSFER, FlowKind.INTERNAL, true,
                List.of(source("Synthetic transfer", 1)));

        MovementDetailVm vm = mapper().map(detail);

        assertThat(vm.internalTransfer()).isTrue();
        assertThat(vm.kindText()).isEqualTo(MESSAGES.get("summary.kind.internal"));
        assertThat(vm.accountLabel()).isEqualTo("Synthetic account");
    }
}
