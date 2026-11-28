package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper;

import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementsVm;
import java.util.Map;
import java.util.UUID;

/** Turns the movements of the domain into rows with formatted dates, money and source texts. */
public final class MovementRowMapper {

    private static final int SHA_PREFIX_LENGTH = 8;

    private final Messages messages;
    private final DisplayFormats formats;

    public MovementRowMapper(Messages messages, DisplayFormats formats) {
        this.messages = messages;
        this.formats = formats;
    }

    public MovementsVm map(int year, MovementList list, Map<UUID, AccountRef> accounts) {
        return new MovementsVm(year,
                list.rows().stream().map(row -> row(row, accounts)).toList(),
                list.truncated(),
                messages.get("movements.count", String.valueOf(list.rows().size())));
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
                primary.fileSha256() + " " + primary.page() + " " + primary.line());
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
