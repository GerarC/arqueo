package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.mapper;

import static io.github.gerarc.arqueo.domain.coverage.utils.constants.YearConstants.ALL_YEARS;
import java.util.UUID;
import java.util.Optional;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.coverage.model.YearEntry;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper.AccountLabelMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.*;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavigationVm;
import io.github.gerarc.arqueo.uikit.component.organism.model.RowContent;
import io.github.gerarc.arqueo.uikit.theme.Tone;

import java.util.*;

/**
 * Builds the navigation view model: years newest first, the institutions of a year sorted by the name shown, the
 * accounts of an institution sorted by the name shown, and the texts of every row.
 */
public final class NavigationMapper {

    private final Messages messages;
    private final EnumLabels labels;
    private final AccountLabelMapper accountLabels;

    public NavigationMapper(Messages messages, EnumLabels labels, AccountLabelMapper accountLabels) {
        this.messages = messages;
        this.labels = labels;
        this.accountLabels = accountLabels;
    }

    public NavigationVm map(List<YearEntry> entries) {
        Map<NavNode, RowContent> rows = new HashMap<>();
        List<YearGroup> groups = entries.stream()
                .sorted(Comparator.comparingInt(YearEntry::year).reversed())
                .map(entry -> yearGroup(entry, rows))
                .toList();
        return new NavigationVm(groups, rows, entries.isEmpty() ? Optional.empty() : Optional.of(all(entries, rows)));
    }

    /** Every account of every year, once each, as its newest year names it. */
    private YearGroup all(List<YearEntry> entries, Map<NavNode, RowContent> rows) {
        Map<UUID, AccountSummary> newest = new LinkedHashMap<>();
        entries.stream().sorted(Comparator.comparingInt(YearEntry::year).reversed())
                .forEach(entry -> entry.accounts()
                        .forEach(summary -> newest.putIfAbsent(summary.accountId(), summary)));
        return yearGroup(new YearEntry(ALL_YEARS, List.copyOf(newest.values())), rows);
    }

    private YearGroup yearGroup(YearEntry entry, Map<NavNode, RowContent> rows) {
        Map<String, List<AccountSummary>> byInstitution = new LinkedHashMap<>();
        for (AccountSummary summary : entry.accounts()) {
            byInstitution.computeIfAbsent(summary.account().institution().code(), code -> new ArrayList<>())
                    .add(summary);
        }
        List<InstitutionGroup> institutions = byInstitution.entrySet().stream()
                .map(each -> institutionGroup(entry.year(), each.getKey(), each.getValue(), rows))
                .sorted(Comparator.comparing(group -> group.institution().label(), String.CASE_INSENSITIVE_ORDER))
                .toList();

        YearNode year = new YearNode(entry.year());
        int accountCount = entry.accounts().size();
        String name = entry.year() == ALL_YEARS ? messages.get("nav.all") : String.valueOf(entry.year());
        rows.put(year, new RowContent(name, countText(accountCount), null, null,
                String.valueOf(accountCount)));
        return new YearGroup(year, institutions);
    }

    private InstitutionGroup institutionGroup(int year, String code, List<AccountSummary> summaries,
            Map<NavNode, RowContent> rows) {
        String label = labels.institution(code);
        InstitutionNode institution = new InstitutionNode(year, code, label);
        List<AccountNode> accounts = summaries.stream()
                .map(summary -> account(year, label, summary, rows))
                .sorted(Comparator.comparing(AccountNode::label, String.CASE_INSENSITIVE_ORDER))
                .toList();
        rows.put(institution, new RowContent(label, null, initial(label), Tone.INFO,
                String.valueOf(accounts.size())));
        return new InstitutionGroup(institution, accounts);
    }

    private AccountNode account(int year, String institution, AccountSummary summary, Map<NavNode, RowContent> rows) {
        AccountNode node = new AccountNode(year, summary.accountId(),
                accountLabels.label(summary.alias(), summary.account()),
                accountLabels.tooltip(summary.alias(), summary.account()), summary.alias(), summary.previousAccountId(),
                summary.account().kind(), accountLabels.suggestedAlias(summary.account()), institution);
        String technical = messages.get("nav.accountKind", labels.accountKind(summary.account().kind()),
                summary.account().last4());
        boolean hasAlias = summary.alias().filter(text -> !text.isBlank()).isPresent();
        rows.put(node, new RowContent(hasAlias ? node.label() : technical, hasAlias ? technical : null,
                labels.accountKindShort(summary.account().kind()), Tone.NEUTRAL, null));
        return node;
    }

    private String countText(int accounts) {
        return accounts == 1 ? messages.get("nav.accountsCount.one", String.valueOf(accounts))
                : messages.get("nav.accountsCount", String.valueOf(accounts));
    }

    private static String initial(String text) {
        return text.isBlank() ? "?" : text.substring(0, text.offsetByCodePoints(0, 1)).toUpperCase();
    }
}
