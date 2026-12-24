package io.github.gerarc.arqueo.application.planning.service.impl;

import io.github.gerarc.arqueo.application.planning.service.impl.BudgetExceededWatch;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRulesAppliedEvent;
import io.github.gerarc.arqueo.domain.planning.model.Budget;
import io.github.gerarc.arqueo.domain.planning.model.BudgetExceededEvent;
import io.github.gerarc.arqueo.domain.planning.model.BudgetProgress;
import io.github.gerarc.arqueo.domain.planning.model.BudgetReport;
import io.github.gerarc.arqueo.domain.planning.model.BudgetStatus;
import io.github.gerarc.arqueo.domain.shared.model.AppLifecycleEvent;
import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

/** A budget is told once when it crosses its cap; what was already over at the start is not told. Invented data. */
class BudgetExceededWatchTest {

    private static final Currency COP = Currency.getInstance("COP");
    private final Budget budget = new Budget(UUID.randomUUID(), UUID.randomUUID(), Money.of("1000.00", "COP"));
    private final AtomicReference<BudgetStatus> status = new AtomicReference<>(BudgetStatus.EXCEEDED);
    private final List<DomainEvent> published = new ArrayList<>();

    private final BudgetExceededWatch watch = new BudgetExceededWatch(published::add,
            query -> new BudgetReport(COP, YearMonth.of(2031, 3), List.of(new BudgetProgress(budget,
                    Money.of("1500.00", "COP"), new BigDecimal("1.5000"), status.get()))),
            () -> Set.of(COP), () -> Instant.parse("2031-03-20T12:00:00Z"), Runnable::run);

    @Test
    void aBudgetOverAtStartIsNotToldButOneThatCrossesLaterIsToldOnce() {
        watch.on(new AppLifecycleEvent(false));
        watch.on(new ClassificationRulesAppliedEvent(1, 1, 0));
        assertThat(published).noneMatch(BudgetExceededEvent.class::isInstance);

        status.set(BudgetStatus.OK);
        watch.on(new ClassificationRulesAppliedEvent(1, 1, 0));
        status.set(BudgetStatus.EXCEEDED);
        watch.on(new ClassificationRulesAppliedEvent(1, 1, 0));
        watch.on(new ClassificationRulesAppliedEvent(1, 1, 0));

        assertThat(published).filteredOn(BudgetExceededEvent.class::isInstance).singleElement()
                .isInstanceOfSatisfying(BudgetExceededEvent.class, event -> {
                    assertThat(event.budgetId()).isEqualTo(budget.id());
                    assertThat(event.month()).isEqualTo(YearMonth.of(2031, 3));
                    assertThat(event.spent()).isEqualByComparingTo("1500.00");
                });
    }
}
