package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper;

import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementTotals;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementsVm;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.utils.constants.MovementRowMapperConstants.SHA_PREFIX_LENGTH;

/** Turns the movements of the domain into rows with formatted dates, money and source texts. */
public final class MovementRowMapper {

    private final Messages messages;
    private final DisplayFormats formats;
    private final EnumLabels labels;
    private final Function<Optional<UUID>, String> categoryText;

    public MovementRowMapper(Messages messages, DisplayFormats formats) {
        this(messages, formats, new EnumLabels(messages));
    }

    public MovementRowMapper(Messages messages, DisplayFormats formats, Function<Optional<UUID>, String> categoryText) {
        this(messages, formats, new EnumLabels(messages), categoryText);
    }

    public MovementRowMapper(Messages messages, DisplayFormats formats, EnumLabels labels) {
        this(messages, formats, labels, ignored -> "");
    }

    /** The category text of a row comes from the function (the name of the category, or a dash when it has none). */
    public MovementRowMapper(Messages messages, DisplayFormats formats, EnumLabels labels,
            Function<Optional<UUID>, String> categoryText) {
        this.messages = messages;
        this.formats = formats;
        this.labels = labels;
        this.categoryText = categoryText;
    }

    public MovementsVm map(int year, MovementList list, Map<UUID, AccountRef> accounts) {
        return new MovementsVm(year,
                list.rows().stream().map(row -> row(row, accounts)).toList(),
                list.truncated(),
                messages.get("movements.count", String.valueOf(list.rows().size())),
                list.totals().stream().map(this::totalLine).toList());
    }

    private String totalLine(MovementTotals totals) {
        return messages.get("movements.totals", totals.currency().getCurrencyCode(), String.valueOf(totals.count()),
                formats.money(new Money(totals.inflows(), totals.currency())),
                formats.money(new Money(totals.outflows(), totals.currency())),
                formats.money(new Money(totals.net(), totals.currency())));
    }

    private MovementRowVm row(MovementView view, Map<UUID, AccountRef> accounts) {
        AccountRef account = accounts.get(view.accountId());
        SourceRef primary = view.sources().get(0);
        return new MovementRowVm(
                view.movementId(),
                view.accountId(),
                account == null ? "" : account.label(),
                view.date(),
                view.amount().amount(),
                formats.money(view.amount()),
                view.description(),
                view.balanceAfter().map(formats::money).orElse(""),
                sourceText(primary),
                sourceTooltip(view),
                primary.fileSha256() + " " + primary.page() + " " + primary.line(),
                labels.transactionType(view.type()),
                view.internalTransfer(),
                view.anomaly(),
                categoryText.apply(view.categoryId()));
    }

    private String sourceText(SourceRef source) {
        return messages.get("source.text", shaPrefix(source), String.valueOf(source.page()),
                String.valueOf(source.line()));
    }

    private String sourceTooltip(MovementView view) {
        SourceRef primary = view.sources().get(0);
        String text = messages.get("source.tooltip", primary.fileSha256(), String.valueOf(primary.page()),
                String.valueOf(primary.line()));
        int others = view.sources().size() - 1;
        return others == 0 ? text : text + "\n" + messages.get("source.tooltip.others", String.valueOf(others));
    }

    private static String shaPrefix(SourceRef source) {
        String sha = source.fileSha256();
        return sha.substring(0, Math.min(SHA_PREFIX_LENGTH, sha.length()));
    }
}
