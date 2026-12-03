package io.github.gerarc.arqueo.application.account.usecase;

import io.github.gerarc.arqueo.domain.account.api.LinkPreviousAccountServicePort;
import io.github.gerarc.arqueo.domain.account.exception.AccountNotFoundException;
import io.github.gerarc.arqueo.domain.account.exception.InvalidAccountLinkException;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.model.LinkPreviousAccountCommand;
import io.github.gerarc.arqueo.domain.account.spi.AccountCommandPort;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Links an account to the account it continues, or removes the link, after validating it.
 */
public final class LinkPreviousAccountUseCase implements LinkPreviousAccountServicePort {

    private final System.Logger log = System.getLogger(LinkPreviousAccountUseCase.class.getName());

    private final AccountCommandPort commands;
    private final AccountQueryPort queries;
    private final ClockPort clock;

    public LinkPreviousAccountUseCase(AccountCommandPort commands, AccountQueryPort queries, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public AccountSummary linkPreviousAccount(LinkPreviousAccountCommand command) {
        UUID accountId = command.accountId();
        AccountSummary account = queries.findAccount(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        log.log(System.Logger.Level.DEBUG, "Updating previous-account link of account {0}", accountId);
        Instant at = clock.now();
        if (command.previousAccountId().isEmpty()) {
            commands.removeLink(accountId, at);
        } else command.previousAccountId().ifPresent(previousId -> {
            AccountSummary previous = queries.findAccount(previousId)
                    .orElseThrow(() -> new AccountNotFoundException(previousId));
            validate(account, previous);
            commands.saveLink(accountId, previousId, at);
        });
        return queries.findAccount(accountId).orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    private void validate(AccountSummary account, AccountSummary previous) {
        UUID accountId = account.accountId();
        UUID previousId = previous.accountId();
        if (accountId.equals(previousId)) {
            throw InvalidAccountLinkException.self();
        }
        if (account.account().kind() != previous.account().kind()) {
            throw InvalidAccountLinkException.kindMismatch();
        }
        Map<UUID, UUID> links = queries.findLinks();
        Set<UUID> seen = new HashSet<>();
        for (UUID step = previousId; step != null && seen.add(step); step = links.get(step)) {
            if (step.equals(accountId)) {
                throw InvalidAccountLinkException.cycle();
            }
        }
        boolean takenByAnother = links.entrySet().stream()
                .anyMatch(link -> link.getValue().equals(previousId) && !link.getKey().equals(accountId));
        if (takenByAnother) {
            throw InvalidAccountLinkException.alreadyLinked();
        }
    }
}
