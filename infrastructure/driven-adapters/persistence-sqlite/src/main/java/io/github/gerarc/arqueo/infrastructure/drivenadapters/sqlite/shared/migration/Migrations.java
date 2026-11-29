package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration;

import java.util.List;

/**
 * The known migrations, in order. The list is hard-coded because classpath resources cannot be listed inside a
 * jar. Never edit a script that has been applied: add a new one.
 */
public final class Migrations {

    private static final List<Migration> ALL =
            List.of(
                    new Migration(1, "initial schema", "db/migration/V0001__initial_schema.sql"),
                    new Migration(2, "account alias", "db/migration/V0002__account_alias.sql"),
                    new Migration(3, "account link", "db/migration/V0003__account_link.sql"),
                    new Migration(4, "transfer match", "db/migration/V0004__transfer_match.sql"),
                    new Migration(5, "portfolio position", "db/migration/V0005__portfolio_position.sql"),
                    new Migration(6, "classification", "db/migration/V0006__classification.sql"),
                    new Migration(7, "tax entry", "db/migration/V0007__tax_entry.sql"),
                    new Migration(8, "default rule types", "db/migration/V0008__default_rule_types.sql"),
                    new Migration(9, "cash withdrawal type", "db/migration/V0009__cash_withdrawal_type.sql"));

    private Migrations() {
    }

    public static List<Migration> all() {
        return ALL;
    }
}
