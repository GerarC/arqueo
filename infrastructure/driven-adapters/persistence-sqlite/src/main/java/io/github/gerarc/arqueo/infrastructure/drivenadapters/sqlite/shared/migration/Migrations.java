package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration;

import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.utils.constants.MigrationsConstants.ALL;

/**
 * The known migrations, in order. The list is hard-coded because classpath resources cannot be listed inside a
 * jar. Never edit a script that has been applied: add a new one.
 */
public final class Migrations {

    private Migrations() {
    }

    public static List<Migration> all() {
        return ALL;
    }
}
