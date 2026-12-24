package io.github.gerarc.arqueo.application.movement.usecase;

import io.github.gerarc.arqueo.domain.analytics.api.ListFlowRowsServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetail;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetailQuery;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GetMovementDetailUseCaseTest {

    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
    private static final UUID MOVEMENT = UUID.fromString("00000000-0000-0000-0000-0000000000b1");
    private static final UUID OTHER_MOVEMENT = UUID.fromString("00000000-0000-0000-0000-0000000000b2");
    private static final LocalDate DAY = LocalDate.of(2025, 3, 10);

    private static StatementLine line(UUID movement, String sha, LocalDate periodFrom, int row, String description,
            String balanceAfter) {
        return new StatementLine(UUID.nameUUIDFromBytes(sha.getBytes()), UUID.nameUUIDFromBytes(sha.getBytes()), sha,
                periodFrom, row, movement, ACCOUNT, DAY, Money.of("-40.00", "COP"), description,
                balanceAfter == null ? Optional.empty() : Optional.of(Money.of(balanceAfter, "COP")),
                new SourceRef(sha, 1, row));
    }

    private static FlowRow flow(UUID movement, TransactionType type, boolean internal) {
        return new FlowRow(movement, ACCOUNT, DAY, Money.of("-40.00", "COP"), type, internal, "synthetic");
    }

    private static GetMovementDetailUseCase useCase(List<StatementLine> lines, List<FlowRow> flows) {
        MovementQueryPort movements = (account, range) -> lines;
        ListFlowRowsServicePort analytics = (currency, range) -> flows;
        return new GetMovementDetailUseCase(movements, analytics);
    }

    @Test
    void listsEveryLineOfTheMovementPrimaryFirstAndLeavesOtherMovementsOut() {
        GetMovementDetailUseCase useCase = useCase(List.of(
                line(MOVEMENT, "sha-a", LocalDate.of(2025, 3, 1), 3, "Primary text", "960.00"),
                line(OTHER_MOVEMENT, "sha-a", LocalDate.of(2025, 3, 1), 4, "Another movement", "900.00"),
                line(MOVEMENT, "sha-b", LocalDate.of(2025, 3, 5), 1, "Second text", null)),
                List.of(flow(MOVEMENT, TransactionType.PURCHASE, false)));

        MovementDetail detail = useCase.getMovementDetail(new MovementDetailQuery(MOVEMENT, ACCOUNT, DAY)).orElseThrow();

        assertThat(detail.sources()).hasSize(2);
        assertThat(detail.sources().getFirst().description()).isEqualTo("Primary text");
        assertThat(detail.sources().getFirst().balanceAfter()).isPresent();
        assertThat(detail.sources().getLast().balanceAfter()).isEmpty();
        assertThat(detail.type()).isEqualTo(TransactionType.PURCHASE);
        assertThat(detail.kind()).isEqualTo(FlowKind.EXPENSE);
        assertThat(detail.internalTransfer()).isFalse();
    }

    @Test
    void marksAMovementOfAnActiveInternalTransferAsInternal() {
        GetMovementDetailUseCase useCase = useCase(
                List.of(line(MOVEMENT, "sha-a", LocalDate.of(2025, 3, 1), 1, "Text", null)),
                List.of(flow(MOVEMENT, TransactionType.UNCLASSIFIED, true)));

        MovementDetail detail = useCase.getMovementDetail(new MovementDetailQuery(MOVEMENT, ACCOUNT, DAY)).orElseThrow();

        assertThat(detail.internalTransfer()).isTrue();
        assertThat(detail.kind()).isEqualTo(FlowKind.INTERNAL);
    }

    @Test
    void returnsEmptyWhenNoLineListsTheMovement() {
        GetMovementDetailUseCase useCase = useCase(
                List.of(line(OTHER_MOVEMENT, "sha-a", LocalDate.of(2025, 3, 1), 1, "Text", null)), List.of());

        assertThat(useCase.getMovementDetail(new MovementDetailQuery(MOVEMENT, ACCOUNT, DAY))).isEmpty();
    }
}
