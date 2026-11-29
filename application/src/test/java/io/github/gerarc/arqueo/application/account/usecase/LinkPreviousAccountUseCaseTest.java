package io.github.gerarc.arqueo.application.account.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.account.exception.AccountNotFoundException;
import io.github.gerarc.arqueo.domain.account.exception.InvalidAccountLinkException;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.account.model.LinkPreviousAccountCommand;
import io.github.gerarc.arqueo.domain.account.spi.AccountCommandPort;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Invented data: made-up institution, account numbers and card digits. */
class LinkPreviousAccountUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-05-01T10:00:00Z");
    private static final Institution BANK = new Institution("example-bank");
    private static final Account FIRST = Account.identify(BANK, AccountKind.SAVINGS, "900011112222");
    private static final Account SECOND = Account.identify(BANK, AccountKind.SAVINGS, "900033334444");
    private static final Account THIRD = Account.identify(BANK, AccountKind.SAVINGS, "900055556666");
    private static final Account CARD = Account.identifyByLast4(BANK, AccountKind.CREDIT_CARD, "1234");
    private static final UUID FIRST_ID = FactIds.account(FIRST);
    private static final UUID SECOND_ID = FactIds.account(SECOND);
    private static final UUID THIRD_ID = FactIds.account(THIRD);
    private static final UUID CARD_ID = FactIds.account(CARD);
    private static final UUID UNKNOWN_ID = FactIds.account("example-unknown", "SAVINGS", "0".repeat(64));

    private final FakeAccounts accounts = new FakeAccounts();
    private final LinkPreviousAccountUseCase useCase =
            new LinkPreviousAccountUseCase(accounts, accounts, () -> NOW);

    LinkPreviousAccountUseCaseTest() {
        accounts.add(FIRST_ID, FIRST);
        accounts.add(SECOND_ID, SECOND);
        accounts.add(THIRD_ID, THIRD);
        accounts.add(CARD_ID, CARD);
    }

    private static LinkPreviousAccountCommand link(UUID accountId, UUID previousId) {
        return new LinkPreviousAccountCommand(accountId, Optional.of(previousId));
    }

    private static LinkPreviousAccountCommand unlink(UUID accountId) {
        return new LinkPreviousAccountCommand(accountId, Optional.empty());
    }

    @Test
    void settingALinkStoresThePreviousAccountAndReturnsItInTheSummary() {
        AccountSummary summary = useCase.linkPreviousAccount(link(SECOND_ID, FIRST_ID));

        assertThat(accounts.links).containsExactly(Map.entry(SECOND_ID, FIRST_ID));
        assertThat(summary.accountId()).isEqualTo(SECOND_ID);
        assertThat(summary.previousAccountId()).contains(FIRST_ID);
        assertThat(accounts.savedAt).containsExactly(NOW);
    }

    @Test
    void changingALinkReplacesThePreviousAccount() {
        useCase.linkPreviousAccount(link(SECOND_ID, FIRST_ID));

        AccountSummary summary = useCase.linkPreviousAccount(link(SECOND_ID, THIRD_ID));

        assertThat(accounts.links).containsExactly(Map.entry(SECOND_ID, THIRD_ID));
        assertThat(summary.previousAccountId()).contains(THIRD_ID);
    }

    @Test
    void anEmptyPreviousAccountRemovesTheLink() {
        useCase.linkPreviousAccount(link(SECOND_ID, FIRST_ID));

        AccountSummary summary = useCase.linkPreviousAccount(unlink(SECOND_ID));

        assertThat(accounts.links).isEmpty();
        assertThat(summary.previousAccountId()).isEmpty();
    }

    @Test
    void removingALinkThatDoesNotExistIsNotAnError() {
        AccountSummary summary = useCase.linkPreviousAccount(unlink(SECOND_ID));

        assertThat(accounts.links).isEmpty();
        assertThat(summary.account()).isEqualTo(SECOND);
        assertThat(summary.previousAccountId()).isEmpty();
    }

    @Test
    void reSavingTheSameLinkIsAcceptedAndKeepsOneLink() {
        useCase.linkPreviousAccount(link(SECOND_ID, FIRST_ID));

        AccountSummary summary = useCase.linkPreviousAccount(link(SECOND_ID, FIRST_ID));

        assertThat(accounts.links).containsExactly(Map.entry(SECOND_ID, FIRST_ID));
        assertThat(summary.previousAccountId()).contains(FIRST_ID);
    }

    @Test
    void anUnknownAccountIsReportedAsNotFoundAndNothingIsStored() {
        assertThatThrownBy(() -> useCase.linkPreviousAccount(link(UNKNOWN_ID, FIRST_ID)))
                .isInstanceOfSatisfying(AccountNotFoundException.class, e -> {
                    assertThat(e.code()).isEqualTo("account.notFound");
                    assertThat(e.params()).containsEntry("accountId", UNKNOWN_ID.toString());
                });
        assertThat(accounts.links).isEmpty();
    }

    @Test
    void anUnknownPreviousAccountIsReportedAsNotFoundAndNothingIsStored() {
        assertThatThrownBy(() -> useCase.linkPreviousAccount(link(SECOND_ID, UNKNOWN_ID)))
                .isInstanceOfSatisfying(AccountNotFoundException.class, e -> {
                    assertThat(e.code()).isEqualTo("account.notFound");
                    assertThat(e.params()).containsEntry("accountId", UNKNOWN_ID.toString());
                });
        assertThat(accounts.links).isEmpty();
    }

    @Test
    void anAccountCannotBeItsOwnPreviousAccount() {
        assertThatThrownBy(() -> useCase.linkPreviousAccount(link(SECOND_ID, SECOND_ID)))
                .isInstanceOfSatisfying(InvalidAccountLinkException.class,
                        e -> assertThat(e.code()).isEqualTo("account.link.self"));
        assertThat(accounts.links).isEmpty();
    }

    @Test
    void aPreviousAccountOfAnotherKindIsRefused() {
        assertThatThrownBy(() -> useCase.linkPreviousAccount(link(SECOND_ID, CARD_ID)))
                .isInstanceOfSatisfying(InvalidAccountLinkException.class,
                        e -> assertThat(e.code()).isEqualTo("account.link.kindMismatch"));
        assertThat(accounts.links).isEmpty();
    }

    @Test
    void aLinkThatWouldCloseATwoAccountLoopIsRefused() {
        useCase.linkPreviousAccount(link(FIRST_ID, SECOND_ID));

        assertThatThrownBy(() -> useCase.linkPreviousAccount(link(SECOND_ID, FIRST_ID)))
                .isInstanceOfSatisfying(InvalidAccountLinkException.class,
                        e -> assertThat(e.code()).isEqualTo("account.link.cycle"));
        assertThat(accounts.links).containsExactly(Map.entry(FIRST_ID, SECOND_ID));
    }

    @Test
    void aLinkThatWouldCloseAThreeAccountLoopIsRefused() {
        useCase.linkPreviousAccount(link(SECOND_ID, FIRST_ID));
        useCase.linkPreviousAccount(link(THIRD_ID, SECOND_ID));

        assertThatThrownBy(() -> useCase.linkPreviousAccount(link(FIRST_ID, THIRD_ID)))
                .isInstanceOfSatisfying(InvalidAccountLinkException.class,
                        e -> assertThat(e.code()).isEqualTo("account.link.cycle"));
        assertThat(accounts.links).containsOnly(Map.entry(SECOND_ID, FIRST_ID), Map.entry(THIRD_ID, SECOND_ID));
    }

    @Test
    void aLongerChainThatDoesNotLoopIsAccepted() {
        useCase.linkPreviousAccount(link(SECOND_ID, FIRST_ID));

        AccountSummary summary = useCase.linkPreviousAccount(link(THIRD_ID, SECOND_ID));

        assertThat(summary.previousAccountId()).contains(SECOND_ID);
        assertThat(accounts.links).hasSize(2);
    }

    @Test
    void aPreviousAccountAlreadyContinuedByAnotherAccountIsRefused() {
        useCase.linkPreviousAccount(link(SECOND_ID, FIRST_ID));

        assertThatThrownBy(() -> useCase.linkPreviousAccount(link(THIRD_ID, FIRST_ID)))
                .isInstanceOfSatisfying(InvalidAccountLinkException.class,
                        e -> assertThat(e.code()).isEqualTo("account.link.alreadyLinked"));
        assertThat(accounts.links).containsExactly(Map.entry(SECOND_ID, FIRST_ID));
    }

    @Test
    void theInvalidLinkCodesAreStableEnglishKeys() {
        assertThat(InvalidAccountLinkException.self().code()).isEqualTo("account.link.self");
        assertThat(InvalidAccountLinkException.kindMismatch().code()).isEqualTo("account.link.kindMismatch");
        assertThat(InvalidAccountLinkException.cycle().code()).isEqualTo("account.link.cycle");
        assertThat(InvalidAccountLinkException.alreadyLinked().code()).isEqualTo("account.link.alreadyLinked");
        assertThat(InvalidAccountLinkException.self().params()).isEmpty();
    }

    /** In-memory accounts and links acting as both the command and the query port. */
    private static final class FakeAccounts implements AccountCommandPort, AccountQueryPort {
        private final Map<UUID, Account> accounts = new HashMap<>();
        private final Map<UUID, UUID> links = new HashMap<>();
        private final List<Instant> savedAt = new ArrayList<>();

        void add(UUID accountId, Account account) {
            accounts.put(accountId, account);
        }

        @Override
        public boolean accountExists(UUID accountId) {
            return accounts.containsKey(accountId);
        }

        @Override
        public void saveAlias(UUID accountId, String alias, Instant at) {
            throw new UnsupportedOperationException("not used by the link use case");
        }

        @Override
        public void removeAlias(UUID accountId, Instant at) {
            throw new UnsupportedOperationException("not used by the link use case");
        }

        @Override
        public void saveLink(UUID accountId, UUID previousAccountId, Instant at) {
            links.put(accountId, previousAccountId);
            savedAt.add(at);
        }

        @Override
        public void removeLink(UUID accountId, Instant at) {
            links.remove(accountId);
        }

        @Override
        public Map<UUID, String> findAliases() {
            return Map.of();
        }

        @Override
        public Map<UUID, UUID> findLinks() {
            return Map.copyOf(links);
        }

        @Override
        public Optional<AccountSummary> findAccount(UUID accountId) {
            return Optional.ofNullable(accounts.get(accountId))
                    .map(account -> new AccountSummary(accountId, account, Optional.empty(),
                            Optional.ofNullable(links.get(accountId))));
        }
    }
}
