package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.mapper;

import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.transfer.model.TransferCandidate;
import io.github.gerarc.arqueo.domain.transfer.model.TransferPair;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.row.MovementSourceLineRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.row.TransferCandidateRow;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Maps internal-transfer rows to the domain. */
public final class TransferMapper {

    public TransferCandidate toCandidate(TransferCandidateRow row) {
        return new TransferCandidate(UUID.fromString(row.movementId()), UUID.fromString(row.accountId()),
                LocalDate.parse(row.bookingDate()), money(row.amount(), row.currency()), row.descriptionKey());
    }

    public TransferPair toPair(String outflowId, String inflowId) {
        return new TransferPair(UUID.fromString(outflowId), UUID.fromString(inflowId));
    }

    /**
     * A movement as a list shows it, from its live sources ordered with the primary one first. Empty when the
     * movement has no live source.
     */
    public Optional<MovementView> toView(List<MovementSourceLineRow> sources) {
        if (sources.isEmpty()) {
            return Optional.empty();
        }
        MovementSourceLineRow primary = sources.getFirst();
        Optional<Money> balance = primary.balanceAfter() == null
                ? Optional.empty()
                : Optional.of(money(primary.balanceAfter(), primary.balanceCurrency()));
        return Optional.of(new MovementView(
                UUID.fromString(primary.movementId()),
                UUID.fromString(primary.accountId()),
                LocalDate.parse(primary.bookingDate()),
                money(primary.amount(), primary.currency()),
                primary.description(),
                balance,
                sources.stream().map(s -> new SourceRef(s.sha256(), s.page(), s.line())).toList()));
    }

    private static Money money(String amount, String currency) {
        return new Money(new BigDecimal(amount), Currency.getInstance(currency));
    }
}
