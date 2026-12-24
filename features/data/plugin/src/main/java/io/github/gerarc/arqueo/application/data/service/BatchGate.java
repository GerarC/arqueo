package io.github.gerarc.arqueo.application.data.service;

import io.github.gerarc.arqueo.domain.data.model.SaveEntitiesCommand;

/** Decides whether a batch may be applied now. */
public interface BatchGate {

    /** Throws when the batch is too big, or holds it until the user confirms it. */
    void admit(SaveEntitiesCommand command);
}
