package io.github.gerarc.arqueo.domain.data.api;

import io.github.gerarc.arqueo.domain.data.model.UndoResult;

/** Reverts the changes one actor made, newest first, leaving the ones whose data was changed since. */
public interface UndoActorChangesServicePort {

    UndoResult undoChangesOf(String actor);
}
