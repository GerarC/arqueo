package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.domain.classification.model.UnclassifiedMovement;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.UnclassifiedFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.UnclassifiedVm;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UnclassifiedMatcherTest {

    private static final UUID ACCOUNT = UUID.randomUUID();

    private static UnclassifiedVm row(String description, String amount, AccountKind kind, LocalDate date) {
        UnclassifiedMovement movement = new UnclassifiedMovement(UUID.randomUUID(), ACCOUNT, kind, "BANK", date,
                new Money(new BigDecimal(amount), Currency.getInstance("COP")), description);
        return new UnclassifiedVm(movement.movementId(), date, "", new BigDecimal(amount), amount, "acc", description,
                movement);
    }

    private static UnclassifiedFilter with(String text, MatchMode mode, RuleSign sign, Optional<BigDecimal> min,
            Optional<AccountKind> kind, boolean repeated) {
        return new UnclassifiedFilter(text, mode, sign, min, Optional.empty(), Optional.empty(), kind,
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), repeated);
    }

    private final List<UnclassifiedVm> rows = List.of(
            row("Pago Café Ñandú", "-20", AccountKind.SAVINGS, LocalDate.of(2026, 1, 5)),
            row("PAGO CAFE NANDU", "-30", AccountKind.CREDIT_CARD, LocalDate.of(2026, 2, 5)),
            row("Abono nómina", "500", AccountKind.SAVINGS, LocalDate.of(2026, 2, 6)));

    @Test
    void textIgnoresCaseAccentsAndPunctuationLikeARule() {
        assertThat(UnclassifiedMatcher.apply(with("cafe, ñandu", MatchMode.CONTAINS, RuleSign.ANY, Optional.empty(),
                Optional.empty(), false), rows)).hasSize(2);
        assertThat(UnclassifiedMatcher.apply(with("abono", MatchMode.PREFIX, RuleSign.ANY, Optional.empty(),
                Optional.empty(), false), rows)).hasSize(1);
    }

    @Test
    void signAmountKindAndRepeatedNarrowTheList() {
        assertThat(UnclassifiedMatcher.apply(with("", MatchMode.CONTAINS, RuleSign.OUT, Optional.of(new BigDecimal("25")),
                Optional.empty(), false), rows)).extracting(UnclassifiedVm::description).containsExactly("PAGO CAFE NANDU");
        assertThat(UnclassifiedMatcher.apply(with("", MatchMode.CONTAINS, RuleSign.ANY, Optional.empty(),
                Optional.of(AccountKind.SAVINGS), false), rows)).hasSize(2);
        assertThat(UnclassifiedMatcher.apply(with("", MatchMode.CONTAINS, RuleSign.ANY, Optional.empty(),
                Optional.empty(), true), rows)).hasSize(2);
    }

    @Test
    void anInvalidRegularExpressionMatchesNothing() {
        UnclassifiedFilter broken = with("(", MatchMode.REGEX, RuleSign.ANY, Optional.empty(), Optional.empty(), false);

        assertThat(UnclassifiedMatcher.apply(broken, rows)).isEmpty();
        assertThat(UnclassifiedMatcher.validText(broken)).isFalse();
    }
}
