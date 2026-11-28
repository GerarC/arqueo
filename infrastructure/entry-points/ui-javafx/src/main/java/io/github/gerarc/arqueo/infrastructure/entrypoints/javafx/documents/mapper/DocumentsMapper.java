package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.mapper;

import io.github.gerarc.arqueo.domain.coverage.model.AccountYear;
import io.github.gerarc.arqueo.domain.coverage.model.BalanceBreak;
import io.github.gerarc.arqueo.domain.coverage.model.CoveredDocument;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.coverage.mapper.ToneMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.viewmodel.DocumentRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.viewmodel.DocumentsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import java.util.List;

/** Turns the year of one account into the rows and notes of the documents tab. */
public final class DocumentsMapper {

    private static final int SHA_PREFIX_LENGTH = 8;

    private final Messages messages;
    private final DisplayFormats formats;
    private final EnumLabels labels;

    public DocumentsMapper(Messages messages, DisplayFormats formats, EnumLabels labels) {
        this.messages = messages;
        this.formats = formats;
        this.labels = labels;
    }

    public DocumentsVm map(AccountYear account) {
        return new DocumentsVm(
                account.statements().stream().map(this::row).toList(),
                account.gaps().stream().map(this::range).toList(),
                account.balanceBreaks().stream().map(this::balanceBreak).toList());
    }

    /** What the tab shows when the account has no statement in the year. */
    public DocumentsVm none() {
        return new DocumentsVm(List.of(), List.of(), List.of());
    }

    private DocumentRowVm row(CoveredDocument document) {
        String sha = document.sha256();
        return new DocumentRowVm(
                document.period().from(),
                messages.get("documents.period", formats.date(document.period().from()),
                        formats.date(document.period().to())),
                parser(document.parserId()),
                labels.reconciliation(document.reconciliation()),
                ToneMapper.tone(document.reconciliation()),
                sha.substring(0, Math.min(SHA_PREFIX_LENGTH, sha.length())),
                sha);
    }

    /** The translated parser name, or the raw id for a parser this screen does not know. */
    private String parser(String parserId) {
        return switch (parserId) {
            case "bancolombia-savings" -> messages.get("parser.bancolombiaSavings");
            case "nu-account" -> messages.get("parser.nuAccount");
            default -> messages.get("parser.unknown", parserId);
        };
    }

    private String range(DateRange range) {
        return messages.get("overview.range", formats.date(range.from()), formats.date(range.to()));
    }

    private String balanceBreak(BalanceBreak balanceBreak) {
        return messages.get("overview.balanceBreak.item", formats.date(balanceBreak.previousTo()),
                formats.date(balanceBreak.nextFrom()));
    }
}
