package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.mapper;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetail;
import io.github.gerarc.arqueo.domain.movement.model.MovementSourceDetail;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.model.SourceVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.viewmodel.MovementDetailVm;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.utils.constants.MovementDetailMapperConstants.HASH_PREFIX;

/** Turns the detail of a movement into the view model of the inspector. */
public final class MovementDetailMapper {

    private final Messages messages;
    private final DisplayFormats formats;
    private final EnumLabels labels;
    private final Function<UUID, Optional<String>> accountLabel;
    private final Function<Optional<UUID>, String> categoryText;

    public MovementDetailMapper(Messages messages, DisplayFormats formats, EnumLabels labels,
            Function<UUID, Optional<String>> accountLabel) {
        this(messages, formats, labels, accountLabel, ignored -> "");
    }

    public MovementDetailMapper(Messages messages, DisplayFormats formats, EnumLabels labels,
            Function<UUID, Optional<String>> accountLabel, Function<Optional<UUID>, String> categoryText) {
        this.messages = messages;
        this.formats = formats;
        this.labels = labels;
        this.accountLabel = accountLabel;
        this.categoryText = categoryText;
    }

    public MovementDetailVm map(MovementDetail detail) {
        String description = detail.sources().isEmpty() ? "" : detail.sources().getFirst().description();
        return new MovementDetailVm(description, formats.dateWithWeekday(detail.date()),
                accountLabel.apply(detail.accountId()).orElseGet(() -> messages.get("transfers.account.unknown")),
                detail.amount().amount(), formats.money(detail.amount()), labels.transactionType(detail.type()),
                kind(detail.kind()), detail.internalTransfer(), detail.sources().stream().map(this::source).toList(),
                categoryText.apply(detail.categoryId()));
    }

    private SourceVm source(MovementSourceDetail source) {
        String hash = source.source().fileSha256();
        return new SourceVm(messages.get("inspector.source.period", formats.date(source.statementFrom())),
                hash.length() <= HASH_PREFIX ? hash : hash.substring(0, HASH_PREFIX), hash,
                messages.get("inspector.source.position", source.source().page(), source.source().line()),
                source.description(), source.balanceAfter().map(formats::money).orElse("-"));
    }

    private String kind(FlowKind kind) {
        return switch (kind) {
            case INCOME -> messages.get("summary.kind.income");
            case EXPENSE -> messages.get("summary.kind.expense");
            case INTERNAL -> messages.get("summary.kind.internal");
            case INVESTMENT -> messages.get("summary.kind.investment");
        };
    }
}
