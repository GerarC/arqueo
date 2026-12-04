package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.mapper;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.transfer.model.InternalTransferView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.viewmodel.InternalTransferVm;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/** Turns the domain views into rows, newest first, naming accounts the way the navigation does. */
public final class InternalTransferMapper {

    private final Messages messages;
    private final DisplayFormats formats;
    private final Function<UUID, Optional<String>> accountLabel;

    public InternalTransferMapper(Messages messages, DisplayFormats formats,
            Function<UUID, Optional<String>> accountLabel) {
        this.messages = messages;
        this.formats = formats;
        this.accountLabel = accountLabel;
    }

    public List<InternalTransferVm> map(List<InternalTransferView> views) {
        return views.stream()
                .map(this::map)
                .sorted(Comparator.comparing(InternalTransferVm::date).reversed())
                .toList();
    }

    public InternalTransferVm map(InternalTransferView view) {
        Money amount = view.inflow().amount();
        return new InternalTransferVm(
                view.matchId(),
                view.outflow().date(),
                formats.date(view.outflow().date()),
                formats.money(new Money(amount.amount().abs(), amount.currency())),
                label(view.outflow().accountId()),
                label(view.inflow().accountId()),
                view.outflow().description(),
                view.inflow().description());
    }

    private String label(UUID accountId) {
        return accountLabel.apply(accountId).orElseGet(() -> messages.get("transfers.account.unknown"));
    }
}
