package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.arch.fixture;

import javax.sql.DataSource;

/**
 * Deliberate violation: it depends on {@code javax.sql}, which the adapter rule does not allow. Only
 * {@code PersistenceSqliteArchitectureTest} imports this package, to prove that the rule fails for it.
 */
public final class ForbiddenDependencyFixture {

    private final DataSource source;

    public ForbiddenDependencyFixture(DataSource source) {
        this.source = source;
    }

    public DataSource source() {
        return source;
    }
}
