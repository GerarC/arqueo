package io.github.gerarc.arqueo.domain.data.model;

/** What a change did to an entity. */
public enum ChangeOperation {
    CREATE, UPDATE, DELETE,
    /** Several changes made together; the before and after hold one group of fields per row. */
    BATCH
}
