package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration.Migration;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration.Migrations;

import java.util.List;

/** Constants of {@link Migrations}. */
public final class MigrationsConstants {

    private MigrationsConstants() {
    }

    public static final List<Migration> ALL =
            List.of(
                    new Migration(1, "initial schema", "db/migration/V0001__initial_schema.sql"),
                    new Migration(2, "account alias", "db/migration/V0002__account_alias.sql"),
                    new Migration(3, "account link", "db/migration/V0003__account_link.sql"),
                    new Migration(4, "transfer match", "db/migration/V0004__transfer_match.sql"),
                    new Migration(5, "portfolio position", "db/migration/V0005__portfolio_position.sql"),
                    new Migration(6, "classification", "db/migration/V0006__classification.sql"),
                    new Migration(7, "tax entry", "db/migration/V0007__tax_entry.sql"),
                    new Migration(8, "default rule types", "db/migration/V0008__default_rule_types.sql"),
                    new Migration(9, "cash withdrawal type", "db/migration/V0009__cash_withdrawal_type.sql"),
                    new Migration(10, "income certificate", "db/migration/V0010__income_certificate.sql"),
                    new Migration(11, "rule amount and day", "db/migration/V0011__rule_amount_and_day.sql"),
                    new Migration(12, "budget", "db/migration/V0012__budget.sql"),
                    new Migration(13, "savings period start", "db/migration/V0013__savings_period_start.sql"),
                    new Migration(14, "keybinding", "db/migration/V0014__keybinding.sql"),
                    new Migration(15, "change log", "db/migration/V0015__change_log.sql"),
                    new Migration(16, "plugin record", "db/migration/V0016__plugin_record.sql"),
                    new Migration(17, "classification origin plugin",
                            "db/migration/V0017__classification_origin_plugin.sql"),
                    new Migration(18, "position cost price", "db/migration/V0018__position_cost_price.sql"),
                    new Migration(19, "common figure names", "db/migration/V0019__common_figure_names.sql"),
                    new Migration(20, "read again", "db/migration/V0020__read_again.sql"),
                    new Migration(21, "line details and terms",
                            "db/migration/V0021__line_details_and_terms.sql"),
                    new Migration(22, "rule day range", "db/migration/V0022__rule_day_range.sql"));
}
