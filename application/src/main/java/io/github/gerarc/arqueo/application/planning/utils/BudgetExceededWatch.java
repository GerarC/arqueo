package io.github.gerarc.arqueo.application.planning.utils;

import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRulesAppliedEvent;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.data.model.EntityChangedEvent;
import io.github.gerarc.arqueo.domain.importing.model.ImportEnded;
import io.github.gerarc.arqueo.domain.planning.api.ListBudgetProgressServicePort;
import io.github.gerarc.arqueo.domain.planning.model.BudgetExceededEvent;
import io.github.gerarc.arqueo.domain.planning.model.BudgetProgress;
import io.github.gerarc.arqueo.domain.planning.model.BudgetStatus;
import io.github.gerarc.arqueo.domain.shared.model.AppLifecycleEvent;
import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Currency;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.UUID;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.ENTITY_MOVEMENT;

/**
 * Passes every event on and, after the ones that can change what was spent (an import ended, rules were applied, a
 * row was changed), looks at the budgets of the current month and publishes {@link BudgetExceededEvent} for each one
 * that just crossed its cap. What was over when the application started is the starting point, so it is not told again.
 * The look runs on the executor given, and a burst of events (a batch of changes) is one look, not one per event. A
 * failure while looking never reaches the publisher: budgets are not worth breaking an import.
 */
public final class BudgetExceededWatch implements EventPublisherPort {

    private final System.Logger log = System.getLogger(BudgetExceededWatch.class.getName());

    private final EventPublisherPort delegate;
    private final ListBudgetProgressServicePort progress;
    private final Supplier<Set<Currency>> currencies;
    private final ClockPort clock;
    private final Executor executor;
    private final AtomicBoolean pending = new AtomicBoolean();
    private final Set<UUID> over = new HashSet<>();
    private YearMonth watching;

    public BudgetExceededWatch(EventPublisherPort delegate, ListBudgetProgressServicePort progress,
            Supplier<Set<Currency>> currencies, ClockPort clock, Executor executor) {
        this.delegate = Objects.requireNonNull(delegate, "delegate");
        this.progress = Objects.requireNonNull(progress, "progress");
        this.currencies = Objects.requireNonNull(currencies, "currencies");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.executor = Objects.requireNonNull(executor, "executor");
    }

    @Override
    public void publish(DomainEvent event) {
        delegate.publish(event);
        boolean start = event instanceof AppLifecycleEvent lifecycle && !lifecycle.closing();
        boolean spending = event instanceof EntityChangedEvent changed && ENTITY_MOVEMENT.equals(changed.entity());
        if (start) {
            executor.execute(() -> look(true));
        } else if ((spending || event instanceof ImportEnded || event instanceof ClassificationRulesAppliedEvent)
                && pending.compareAndSet(false, true)) {
            executor.execute(() -> {
                pending.set(false);
                look(false);
            });
        }
    }

    private synchronized void look(boolean silent) {
        try {
            LocalDate today = clock.now().atZone(ZoneId.systemDefault()).toLocalDate();
            YearMonth month = YearMonth.from(today);
            if (!month.equals(watching)) {
                watching = month;
                over.clear();
            }
            for (Currency currency : currencies.get()) {
                for (BudgetProgress budget : progress.listBudgetProgress(
                        new SummaryQuery(currency, new DateRange(month.atDay(1), today))).budgets()) {
                    if (budget.status() != BudgetStatus.EXCEEDED) {
                        over.remove(budget.budget().id());
                    } else if (over.add(budget.budget().id()) && !silent) {
                        delegate.publish(new BudgetExceededEvent(budget.budget().id(), budget.budget().categoryId(),
                                month, currency.getCurrencyCode(), budget.spent().amount(),
                                budget.budget().monthlyCap().amount()));
                    }
                }
            }
        } catch (RuntimeException e) {
            log.log(System.Logger.Level.WARNING, "Could not look at the budgets", e);
        }
    }
}
