package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.mapper;

import io.github.gerarc.arqueo.domain.coverage.model.AccountYear;
import io.github.gerarc.arqueo.domain.coverage.model.BalanceBreak;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.coverage.model.YearOverview;
import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper.AccountLabelMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.coverage.mapper.ToneMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.AccountCardVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.BadgeVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.RejectedGroupVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.YearOverviewVm;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Turns the year overview of the domain into texts and tones for the screen. */
public final class YearOverviewMapper {

    private final Messages messages;
    private final DisplayFormats formats;
    private final EnumLabels labels;
    private final CodeMessages codes;
    private final AccountLabelMapper accountLabels;
    private final Clock clock;

    public YearOverviewMapper(Messages messages, DisplayFormats formats, EnumLabels labels, CodeMessages codes,
            AccountLabelMapper accountLabels, Clock clock) {
        this.messages = messages;
        this.formats = formats;
        this.labels = labels;
        this.codes = codes;
        this.accountLabels = accountLabels;
        this.clock = clock;
    }

    public YearOverviewVm map(YearOverview overview) {
        return map(overview, Optional.empty());
    }

    /**
     * The overview of the year, limited to the accounts of one institution (by code) when one is given. A
     * limited overview has no rejected-documents section: those documents belong to no institution.
     */
    public YearOverviewVm map(YearOverview overview, Optional<String> institutionCode) {
        List<AccountCardVm> cards = overview.accounts().stream()
                .filter(account -> institutionCode.isEmpty()
                        || account.account().institution().code().equals(institutionCode.get()))
                .map(account -> card(overview.year(), account, ledgerCount(overview, account))).toList();
        String year = String.valueOf(overview.year());
        String title = institutionCode
                .map(code -> messages.get("overview.entity.title", year, labels.institution(code)))
                .orElseGet(() -> messages.get("overview.year.title", year));
        return new YearOverviewVm(overview.year(), title, cards,
                institutionCode.isPresent() ? List.of() : rejected(overview.rejectedDocuments()));
    }

    /** How many currencies the account of this entry has in the year (a card per currency). */
    private static long ledgerCount(YearOverview overview, AccountYear account) {
        return overview.accounts().stream().filter(other -> other.accountId().equals(account.accountId())).count();
    }

    private AccountCardVm card(int year, AccountYear account, long ledgers) {
        List<BadgeVm> badges = new ArrayList<>();
        for (ReconciliationStatus status : ReconciliationStatus.values()) {
            long count = account.statements().stream().filter(s -> s.reconciliation() == status).count();
            if (count > 0) {
                badges.add(new BadgeVm(messages.get("overview.statement.badge", labels.reconciliation(status),
                        String.valueOf(count)), ToneMapper.tone(status)));
            }
        }
        String label = accountLabels.label(account.alias(), account.account());
        return new AccountCardVm(
                account.accountId(),
                ledgers > 1 ? messages.get("account.ledger.title", label, account.currency().getCurrencyCode()) : label,
                accountLabels.tooltip(account.alias(), account.account()),
                messages.get("overview.account.statements", String.valueOf(account.statements().size())),
                badges,
                account.covered().stream().map(this::range).toList(),
                account.gaps().stream().map(this::range).toList(),
                account.balanceBreaks().stream().map(this::balanceBreak).toList(),
                yearEndWarning(year, account));
    }

    /** No warning while the year is in progress: its last day has not happened yet. */
    private Optional<String> yearEndWarning(int year, AccountYear account) {
        boolean inProgress = year >= LocalDate.now(clock).getYear();
        if (account.coversYearEnd() || inProgress) {
            return Optional.empty();
        }
        return Optional.of(messages.get("overview.account.noYearEnd", String.valueOf(year)));
    }

    /** Dates only: the amounts of a break are not shown here. */
    private String balanceBreak(BalanceBreak balanceBreak) {
        return messages.get("overview.balanceBreak.item", formats.date(balanceBreak.previousTo()),
                formats.date(balanceBreak.nextFrom()));
    }

    private String range(DateRange range) {
        return messages.get("overview.range", formats.date(range.from()), formats.date(range.to()));
    }

    /** Grouped by status and reason, so a folder of identical failures reads as one line. */
    private List<RejectedGroupVm> rejected(List<DocumentOverview> documents) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Map<String, DocumentOverview> examples = new LinkedHashMap<>();
        for (DocumentOverview document : documents) {
            String group = document.status().name() + "|" + document.code();
            counts.merge(group, 1, Integer::sum);
            examples.putIfAbsent(group, document);
        }
        List<RejectedGroupVm> groups = new ArrayList<>();
        counts.forEach((group, count) -> {
            DocumentOverview example = examples.get(group);
            groups.add(new RejectedGroupVm(
                    new BadgeVm(labels.documentStatus(example.status()), ToneMapper.tone(example.status())),
                    codes.describe(example.code(), example.params()),
                    messages.get("overview.rejected.group", String.valueOf(count))));
        });
        return groups;
    }
}
