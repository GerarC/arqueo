package io.github.gerarc.arqueo.application.account.usecase;

import io.github.gerarc.arqueo.domain.account.api.UpdateAccountAliasServicePort;
import io.github.gerarc.arqueo.domain.account.exception.AccountNotFoundException;
import io.github.gerarc.arqueo.domain.account.exception.InvalidAliasException;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.model.UpdateAccountAliasCommand;
import io.github.gerarc.arqueo.domain.account.spi.AccountCommandPort;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static io.github.gerarc.arqueo.application.account.utils.constants.UpdateAccountAliasUseCaseConstants.MAX_ALIAS_LENGTH;

/** Sets or removes the alias of an account after normalising and validating it. */
public final class UpdateAccountAliasUseCase implements UpdateAccountAliasServicePort {

    private final System.Logger log = System.getLogger(UpdateAccountAliasUseCase.class.getName());

    private final AccountCommandPort commands;
    private final AccountQueryPort queries;
    private final ClockPort clock;

    public UpdateAccountAliasUseCase(AccountCommandPort commands, AccountQueryPort queries, ClockPort clock) {
        this.commands = Objects.requireNonNull(commands, "commands");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public AccountSummary updateAccountAlias(UpdateAccountAliasCommand command) {
        UUID accountId = command.accountId();
        Optional<String> alias = normalise(command.alias());
        if (!commands.accountExists(accountId)) {
            throw new AccountNotFoundException(accountId);
        }
        log.log(System.Logger.Level.DEBUG, "Updating alias of account {0}", accountId);
        Instant at = clock.now();
        if (alias.isPresent()) {
            commands.saveAlias(accountId, alias.get(), at);
        } else {
            commands.removeAlias(accountId, at);
        }
        return queries.findAccount(accountId).orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    private static Optional<String> normalise(Optional<String> raw) {
        String text = raw.orElse("");
        if (text.isBlank()) {
            return Optional.empty();
        }
        if (text.codePoints().anyMatch(Character::isISOControl)) {
            throw InvalidAliasException.invalid();
        }
        String collapsed = text.strip().replaceAll("\\p{Zs}+", " ");
        if (collapsed.codePointCount(0, collapsed.length()) > MAX_ALIAS_LENGTH) {
            throw InvalidAliasException.tooLong(MAX_ALIAS_LENGTH);
        }
        return Optional.of(collapsed);
    }
}
