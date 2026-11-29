package io.github.gerarc.arqueo.application.account.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.account.exception.AccountNotFoundException;
import io.github.gerarc.arqueo.domain.account.exception.InvalidAliasException;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.account.model.UpdateAccountAliasCommand;
import io.github.gerarc.arqueo.domain.account.spi.AccountCommandPort;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UpdateAccountAliasUseCaseTest {

    private static final Instant NOW = Instant.parse("2025-06-01T10:00:00Z");
    private static final Account SAVINGS =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");
    private static final UUID SAVINGS_ID = FactIds.account(SAVINGS);
    private static final UUID UNKNOWN_ID = FactIds.account("example-unknown", "SAVINGS", "0".repeat(64));

    private final FakeAccounts accounts = new FakeAccounts();
    private final UpdateAccountAliasUseCase useCase = new UpdateAccountAliasUseCase(accounts, accounts, () -> NOW);

    UpdateAccountAliasUseCaseTest() {
        accounts.accounts.put(SAVINGS_ID, SAVINGS);
    }

    private static UpdateAccountAliasCommand command(UUID accountId, String alias) {
        return new UpdateAccountAliasCommand(accountId, Optional.of(alias));
    }

    @Test
    void theAliasIsTrimmedAndInnerSpacesAreCollapsed() {
        AccountSummary updated = useCase.updateAccountAlias(command(SAVINGS_ID, "  Main    savings  "));

        assertThat(updated.alias()).contains("Main savings");
        assertThat(accounts.aliases).containsEntry(SAVINGS_ID, "Main savings");
    }

    @Test
    void nonBreakingSpacesAreCollapsedLikeOtherSpaces() {
        AccountSummary updated = useCase.updateAccountAlias(command(SAVINGS_ID, "Main  savings"));

        assertThat(updated.alias()).contains("Main savings");
    }

    @Test
    void aBlankAliasRemovesTheExistingOne() {
        accounts.aliases.put(SAVINGS_ID, "Old name");

        AccountSummary updated = useCase.updateAccountAlias(
                new UpdateAccountAliasCommand(SAVINGS_ID, Optional.of("   ")));

        assertThat(updated.alias()).isEmpty();
        assertThat(accounts.aliases).doesNotContainKey(SAVINGS_ID);
    }

    @Test
    void anEmptyAliasRemovesTheExistingOne() {
        accounts.aliases.put(SAVINGS_ID, "Old name");

        AccountSummary updated = useCase.updateAccountAlias(
                new UpdateAccountAliasCommand(SAVINGS_ID, Optional.empty()));

        assertThat(updated.alias()).isEmpty();
        assertThat(accounts.aliases).doesNotContainKey(SAVINGS_ID);
    }

    @Test
    void removingAnAliasThatDoesNotExistIsASilentNoOp() {
        AccountSummary updated = useCase.updateAccountAlias(
                new UpdateAccountAliasCommand(SAVINGS_ID, Optional.empty()));

        assertThat(updated.account()).isEqualTo(SAVINGS);
        assertThat(updated.alias()).isEmpty();
    }

    @Test
    void anAliasOfSixtyCodePointsIsAccepted() {
        String sixty = "a".repeat(60);

        assertThat(useCase.updateAccountAlias(command(SAVINGS_ID, sixty)).alias()).contains(sixty);
    }

    @Test
    void lengthIsCountedInCodePointsNotUtf16Units() {
        // 60 emoji: 120 UTF-16 units but only 60 code points.
        String sixtyEmoji = "😀".repeat(60);

        assertThat(useCase.updateAccountAlias(command(SAVINGS_ID, sixtyEmoji)).alias()).contains(sixtyEmoji);
    }

    @Test
    void anAliasOfSixtyOneCodePointsIsRejectedWithTheLimit() {
        assertThatThrownBy(() -> useCase.updateAccountAlias(command(SAVINGS_ID, "a".repeat(61))))
                .isInstanceOfSatisfying(InvalidAliasException.class, e -> {
                    assertThat(e.code()).isEqualTo("account.alias.tooLong");
                    assertThat(e.params()).containsEntry("max", "60");
                });
        assertThat(accounts.saved).isEmpty();
    }

    @Test
    void aTabInTheAliasIsRejected() {
        assertThatThrownBy(() -> useCase.updateAccountAlias(command(SAVINGS_ID, "Main\tsavings")))
                .isInstanceOfSatisfying(InvalidAliasException.class,
                        e -> assertThat(e.code()).isEqualTo("account.alias.invalid"));
        assertThat(accounts.saved).isEmpty();
    }

    @Test
    void aNewlineInTheAliasIsRejected() {
        assertThatThrownBy(() -> useCase.updateAccountAlias(command(SAVINGS_ID, "Main\nsavings")))
                .isInstanceOfSatisfying(InvalidAliasException.class,
                        e -> assertThat(e.code()).isEqualTo("account.alias.invalid"));
    }

    @Test
    void anUnknownAccountIsReportedAsNotFound() {
        assertThatThrownBy(() -> useCase.updateAccountAlias(command(UNKNOWN_ID, "Savings")))
                .isInstanceOfSatisfying(AccountNotFoundException.class, e -> {
                    assertThat(e.code()).isEqualTo("account.notFound");
                    assertThat(e.params()).containsEntry("accountId", UNKNOWN_ID.toString());
                });
        assertThat(accounts.saved).isEmpty();
    }

    @Test
    void anInvalidAliasOnAnUnknownAccountReportsTheAliasErrorFirst() {
        assertThatThrownBy(() -> useCase.updateAccountAlias(command(UNKNOWN_ID, "Bad\talias")))
                .isInstanceOfSatisfying(InvalidAliasException.class,
                        e -> assertThat(e.code()).isEqualTo("account.alias.invalid"));
    }

    @Test
    void theAliasIsStoredWithTheClockInstant() {
        useCase.updateAccountAlias(command(SAVINGS_ID, "Main savings"));

        assertThat(accounts.saved).containsExactly(new Saved(SAVINGS_ID, "Main savings", NOW));
    }

    @Test
    void theReturnedSummaryCarriesTheNewAlias() {
        AccountSummary updated = useCase.updateAccountAlias(command(SAVINGS_ID, "Main savings"));

        assertThat(updated).isEqualTo(new AccountSummary(SAVINGS_ID, SAVINGS, Optional.of("Main savings")));
    }

    private record Saved(UUID accountId, String alias, Instant at) {
    }

    /** In-memory account store acting as both the command and the query port. */
    private static final class FakeAccounts implements AccountCommandPort, AccountQueryPort {
        private final Map<UUID, Account> accounts = new HashMap<>();
        private final Map<UUID, String> aliases = new HashMap<>();
        private final List<Saved> saved = new ArrayList<>();
        private final Map<UUID, UUID> links = new HashMap<>();

        @Override
        public boolean accountExists(UUID accountId) {
            return accounts.containsKey(accountId);
        }

        @Override
        public void saveAlias(UUID accountId, String alias, Instant at) {
            aliases.put(accountId, alias);
            saved.add(new Saved(accountId, alias, at));
        }

        @Override
        public void removeAlias(UUID accountId, Instant at) {
            aliases.remove(accountId);
        }

        @Override
        public Map<UUID, String> findAliases() {
            return Map.copyOf(aliases);
        }

        @Override
        public void saveLink(UUID accountId, UUID previousAccountId, Instant at) {
            links.put(accountId, previousAccountId);
        }

        @Override
        public void removeLink(UUID accountId, Instant at) {
            links.remove(accountId);
        }

        @Override
        public Map<UUID, UUID> findLinks() {
            return Map.copyOf(links);
        }

        @Override
        public Optional<AccountSummary> findAccount(UUID accountId) {
            return Optional.ofNullable(accounts.get(accountId))
                    .map(account -> new AccountSummary(accountId, account, Optional.ofNullable(aliases.get(accountId))));
        }
    }
}
