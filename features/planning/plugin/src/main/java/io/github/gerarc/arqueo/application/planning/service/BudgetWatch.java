package io.github.gerarc.arqueo.application.planning.service;

import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;

/** Tells when a budget crosses its cap. */
public interface BudgetWatch {

    /** Looks at the budgets again when the event can have changed what was spent. */
    void on(DomainEvent event);
}
