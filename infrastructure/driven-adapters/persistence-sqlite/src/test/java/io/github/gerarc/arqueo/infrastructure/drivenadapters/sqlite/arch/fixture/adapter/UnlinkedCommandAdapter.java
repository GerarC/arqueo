package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.arch.fixture.adapter;

/**
 * Deliberate violation: a command adapter that implements no port of a spi package. Only
 * {@code PersistenceSqliteArchitectureTest} imports this package, to prove that the rule fails for it.
 */
public final class UnlinkedCommandAdapter {

    public void saveNothing() {
        // Nothing to save: the class exists only to violate the rule.
    }
}
