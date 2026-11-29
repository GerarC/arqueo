package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.coverage.model.YearEntry;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper.AccountLabelMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavNode.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavNode.InstitutionNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavNode.YearNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavigationVm;
import io.github.gerarc.arqueo.uikit.component.organism.GenericTree.RowContent;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Invented accounts only: the institutions are made up and the numbers are placeholders. */
class NavigationMapperTest {

    private final Messages messages = new Messages(SupportedLanguage.ENGLISH);
    private final EnumLabels labels = new EnumLabels(messages);
    private final NavigationMapper mapper = new NavigationMapper(messages, labels,
            new AccountLabelMapper(messages, labels));

    private static final Account FIRST = Account.identify(new Institution("bancolombia"), AccountKind.SAVINGS,
            "1000200030004444");
    private static final Account SECOND = Account.identify(new Institution("nu"), AccountKind.SAVINGS,
            "2000300040005555");
    private static final UUID FIRST_ID = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final UUID SECOND_ID = UUID.fromString("00000000-0000-4000-8000-000000000002");

    @Test
    void yearsAreListedNewestFirst() {
        NavigationVm vm = mapper.map(List.of(
                new YearEntry(2024, List.of()),
                new YearEntry(2026, List.of()),
                new YearEntry(2025, List.of())));

        assertThat(vm.years()).extracting(group -> group.year().year()).containsExactly(2026, 2025, 2024);
    }

    @Test
    void accountsAreGroupedUnderTheYearTheyHaveStatementsIn() {
        NavigationVm vm = mapper.map(List.of(
                new YearEntry(2025, List.of(summary(FIRST_ID, FIRST, Optional.empty()))),
                new YearEntry(2026, List.of(summary(SECOND_ID, SECOND, Optional.empty())))));

        assertThat(vm.years().get(0).year()).isEqualTo(new YearNode(2026));
        assertThat(vm.years().get(0).accounts()).extracting(AccountNode::accountId).containsExactly(SECOND_ID);
        assertThat(vm.years().get(1).accounts()).extracting(AccountNode::accountId).containsExactly(FIRST_ID);
    }

    @Test
    void accountWithAliasIsLabelledWithTheAlias() {
        AccountNode node = singleAccount(summary(FIRST_ID, FIRST, Optional.of("Holiday fund")));

        assertThat(node.label()).isEqualTo("Holiday fund");
        assertThat(node.alias()).contains("Holiday fund");
    }

    @Test
    void accountWithoutAliasIsLabelledWithInstitutionKindAndLastDigits() {
        AccountNode node = singleAccount(summary(FIRST_ID, FIRST, Optional.empty()));

        assertThat(node.label()).isEqualTo(labels.account(FIRST));
        assertThat(node.label()).endsWith("****4444");
        assertThat(node.alias()).isEmpty();
    }

    @Test
    void tooltipShowsTheAliasAndTheDescriptorTogether() {
        AccountNode node = singleAccount(summary(FIRST_ID, FIRST, Optional.of("Holiday fund")));

        assertThat(node.tooltip()).isEqualTo(messages.get("account.label.withDetail", "Holiday fund",
                labels.account(FIRST)));
        assertThat(node.tooltip()).contains("Holiday fund").contains("****4444");
    }

    @Test
    void tooltipWithoutAliasIsTheSameAsTheLabel() {
        AccountNode node = singleAccount(summary(FIRST_ID, FIRST, Optional.empty()));

        assertThat(node.tooltip()).isEqualTo(node.label());
    }

    @Test
    void accountsOfAnInstitutionAreSortedByLabelIgnoringCase() {
        NavigationVm vm = mapper.map(List.of(new YearEntry(2025, List.of(
                summary(FIRST_ID, FIRST, Optional.of("zebra savings")),
                summary(THIRD_ID, THIRD, Optional.of("Apple savings"))))));

        assertThat(vm.years().get(0).accounts()).extracting(AccountNode::label)
                .containsExactly("Apple savings", "zebra savings");
    }

    @Test
    void emptyHistoryGivesAnEmptyNavigation() {
        NavigationVm vm = mapper.map(List.of());

        assertThat(vm.isEmpty()).isTrue();
        assertThat(vm.years()).isEmpty();
    }

    @Test
    void yearWithoutAccountsStillAppearsInTheTree() {
        NavigationVm vm = mapper.map(List.of(new YearEntry(2025, List.of())));

        assertThat(vm.isEmpty()).isFalse();
        assertThat(vm.years().get(0).accounts()).isEmpty();
    }

    private static final Account THIRD = Account.identify(new Institution("bancolombia"), AccountKind.CREDIT_CARD,
            "3000400050006666");
    private static final Account UNKNOWN = Account.identify(new Institution("zzz-made-up"), AccountKind.SAVINGS,
            "4000500060007777");
    private static final UUID THIRD_ID = UUID.fromString("00000000-0000-4000-8000-000000000003");
    private static final UUID UNKNOWN_ID = UUID.fromString("00000000-0000-4000-8000-000000000004");

    @Test
    void accountsOfAYearAreGroupedByInstitutionSortedByTheLabelShownIgnoringCase() {
        NavigationVm vm = mapper.map(List.of(new YearEntry(2025, List.of(
                summary(UNKNOWN_ID, UNKNOWN, Optional.empty()),
                summary(SECOND_ID, SECOND, Optional.empty()),
                summary(FIRST_ID, FIRST, Optional.empty()),
                summary(THIRD_ID, THIRD, Optional.of("zeta card"))))));

        assertThat(vm.years().get(0).institutions()).extracting(group -> group.institution().institutionCode())
                .containsExactly("bancolombia", "nu", "zzz-made-up");
        assertThat(vm.years().get(0).institutions().get(0).accounts()).extracting(AccountNode::accountId)
                .containsExactly(FIRST_ID, THIRD_ID);
        assertThat(vm.years().get(0).accounts()).hasSize(4);
    }

    @Test
    void institutionLabelComesFromTheBundleWithTheRawCodeAsFallback() {
        NavigationVm vm = mapper.map(List.of(new YearEntry(2025, List.of(
                summary(FIRST_ID, FIRST, Optional.empty()),
                summary(UNKNOWN_ID, UNKNOWN, Optional.empty())))));

        assertThat(vm.years().get(0).institutions()).extracting(group -> group.institution().label())
                .containsExactly(labels.institution("bancolombia"), "zzz-made-up");
    }

    @Test
    void sameInstitutionInTwoYearsGivesTwoDifferentNodes() {
        NavigationVm vm = mapper.map(List.of(
                new YearEntry(2025, List.of(summary(FIRST_ID, FIRST, Optional.empty()))),
                new YearEntry(2026, List.of(summary(FIRST_ID, FIRST, Optional.empty())))));

        InstitutionNode in2026 = vm.years().get(0).institutions().get(0).institution();
        InstitutionNode in2025 = vm.years().get(1).institutions().get(0).institution();
        assertThat(in2026).isNotEqualTo(in2025);
    }

    @Test
    void rowsGiveEveryNodeItsAvatarTextsAndCounts() {
        NavigationVm vm = mapper.map(List.of(new YearEntry(2026, List.of(
                summary(FIRST_ID, FIRST, Optional.of("Holiday fund")),
                summary(THIRD_ID, THIRD, Optional.empty())))));
        InstitutionNode institution = vm.years().get(0).institutions().get(0).institution();
        List<AccountNode> accounts = vm.years().get(0).institutions().get(0).accounts();
        AccountNode aliased = accounts.stream().filter(node -> node.accountId().equals(FIRST_ID)).findFirst()
                .orElseThrow();
        AccountNode plain = accounts.stream().filter(node -> node.accountId().equals(THIRD_ID)).findFirst()
                .orElseThrow();

        RowContent year = vm.rows().get(new YearNode(2026));
        assertThat(year.primary()).isEqualTo("2026");
        assertThat(year.secondary()).isEqualTo(messages.get("nav.accountsCount", "2"));
        assertThat(year.trailingText()).isEqualTo("2");
        assertThat(year.avatarText()).isNull();

        String entityLabel = labels.institution("bancolombia");
        RowContent entity = vm.rows().get(institution);
        assertThat(entity.primary()).isEqualTo(entityLabel);
        assertThat(entity.avatarText()).isEqualTo(entityLabel.substring(0, 1).toUpperCase());
        assertThat(entity.avatarTone()).isEqualTo(Tone.INFO);
        assertThat(entity.trailingText()).isEqualTo("2");

        RowContent withAlias = vm.rows().get(aliased);
        assertThat(withAlias.primary()).isEqualTo("Holiday fund");
        assertThat(withAlias.secondary())
                .isEqualTo(messages.get("nav.accountKind", labels.accountKind(AccountKind.SAVINGS), "4444"));
        assertThat(withAlias.avatarText()).isEqualTo(labels.accountKindShort(AccountKind.SAVINGS));
        assertThat(withAlias.avatarTone()).isEqualTo(Tone.NEUTRAL);

        RowContent withoutAlias = vm.rows().get(plain);
        assertThat(withoutAlias.primary())
                .isEqualTo(messages.get("nav.accountKind", labels.accountKind(AccountKind.CREDIT_CARD), "6666"));
        assertThat(withoutAlias.secondary()).isNull();
    }

    @Test
    void yearWithOneAccountUsesTheSingularText() {
        NavigationVm vm = mapper.map(List.of(new YearEntry(2025,
                List.of(summary(FIRST_ID, FIRST, Optional.empty())))));

        assertThat(vm.rows().get(new YearNode(2025)).secondary())
                .isEqualTo(messages.get("nav.accountsCount.one", "1"));
    }

    private AccountNode singleAccount(AccountSummary summary) {
        NavigationVm vm = mapper.map(List.of(new YearEntry(2025, List.of(summary))));
        return vm.years().get(0).accounts().get(0);
    }

    private static AccountSummary summary(UUID id, Account account, Optional<String> alias) {
        return new AccountSummary(id, account, alias);
    }
}
