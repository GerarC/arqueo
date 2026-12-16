package io.github.gerarc.arqueo.domain.data.api;

import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;

import java.util.List;

/** Lists what an actor changed, newest first. */
public interface ListChangesServicePort {

    List<ChangeRecord> listChangesOf(String actor);
}
