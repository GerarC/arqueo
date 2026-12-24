package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.mapper;

import io.github.gerarc.arqueo.domain.coverage.model.AccountYear;
import io.github.gerarc.arqueo.domain.coverage.model.BalanceBreak;
import io.github.gerarc.arqueo.domain.coverage.model.CoveredDocument;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ToneMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.viewmodel.DocumentRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.viewmodel.DocumentsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;

import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.utils.constants.DocumentsMapperConstants.SHA_PREFIX_LENGTH;

/** Turns the year of one account into the rows and notes of the documents tab. */
public final class DocumentsMapper {

    private final Messages messages;
    private final DisplayFormats formats;
    private final EnumLabels labels;

    public DocumentsMapper(Messages messages, DisplayFormats formats, EnumLabels labels) {
        this.messages = messages;
        this.formats = formats;
        this.labels = labels;
    }

    /**
     * The tab of an account: one entry per currency it has statements in. With a single currency the tab reads as it
     * always did; with several, every period, gap and break is tagged with its currency.
     */
    public DocumentsVm map(List<AccountYear> ledgers) {
        boolean several = ledgers.size() > 1;
        List<DocumentRowVm> rows = new ArrayList<>();
        List<String> gaps = new ArrayList<>();
        List<String> breaks = new ArrayList<>();
        for (AccountYear ledger : ledgers) {
            String currency = ledger.currency().getCurrencyCode();
            ledger.statements().forEach(document -> rows.add(row(document, several ? currency : null)));
            ledger.gaps().forEach(gap -> gaps.add(tag(several, currency, range(gap))));
            ledger.balanceBreaks().forEach(brk -> breaks.add(tag(several, currency, balanceBreak(brk))));
        }
        return new DocumentsVm(rows, gaps, breaks);
    }

    private String tag(boolean several, String currency, String text) {
        return several ? messages.get("documents.note.currency", currency, text) : text;
    }

    /** What the tab shows when the account has no statement in the year. */
    public DocumentsVm none() {
        return new DocumentsVm(List.of(), List.of(), List.of());
    }

    /** The currency code is given only for an account with several currencies. */
    private DocumentRowVm row(CoveredDocument document, String currency) {
        String sha = document.sha256();
        String period = messages.get("documents.period", formats.date(document.period().from()),
                formats.date(document.period().to()));
        return new DocumentRowVm(
                document.period().from(),
                currency == null ? period : messages.get("account.ledger.title", period, currency),
                document.readAgain() ? messages.get("documents.readAgain", parser(document.parserId()))
                        : parser(document.parserId()),
                labels.reconciliation(document.reconciliation()),
                ToneMapper.tone(document.reconciliation()),
                sha.substring(0, Math.min(SHA_PREFIX_LENGTH, sha.length())),
                sha);
    }

    /** The translated parser name, or the raw id for a parser this screen does not know. */
    private String parser(String parserId) {
        return switch (parserId) {
            case "bancolombia-savings" -> messages.get("parser.bancolombiaSavings");
            case "bancolombia-card", "bancolombia-card-legacy" -> messages.get("parser.bancolombiaCard");
            case "bancolombia-fund" -> messages.get("parser.bancolombiaFund");
            case "acciones-y-valores-unified" -> messages.get("parser.accionesYValoresUnified");
            case "nu-account", "nu-account-legacy" -> messages.get("parser.nuAccount");
            case "nu-card" -> messages.get("parser.nuCard");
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
