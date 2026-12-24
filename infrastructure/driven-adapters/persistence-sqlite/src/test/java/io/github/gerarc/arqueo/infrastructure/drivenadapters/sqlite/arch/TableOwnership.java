package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.arch;

import java.util.Map;
import java.util.Set;

/**
 * Who owns each table of the application database and which owners an owner may point to with a foreign key. The
 * dependencies follow the plugin graph (a feature only points to features below it), so a table can be handed to its
 * plugin later without breaking a reference.
 */
final class TableOwnership {

    private TableOwnership() {
    }

    /** Table to owning feature. */
    static final Map<String, String> OWNER = Map.ofEntries(
            Map.entry("account", "account"),
            Map.entry("account_alias", "account"),
            Map.entry("account_link", "account"),
            Map.entry("document", "coverage"),
            Map.entry("document_issue", "coverage"),
            Map.entry("document_issue_param", "coverage"),
            Map.entry("statement", "statement"),
            Map.entry("statement_figure", "statement"),
            Map.entry("portfolio_position", "statement"),
            Map.entry("movement", "movement"),
            Map.entry("movement_source", "movement"),
            Map.entry("movement_detail", "movement"),
            Map.entry("statement_term", "statement"),
            Map.entry("transfer_match", "transfer"),
            Map.entry("category", "classification"),
            Map.entry("classification_rule", "classification"),
            Map.entry("movement_classification", "classification"),
            Map.entry("budget", "planning"),
            Map.entry("tax_entry", "taxentry"),
            Map.entry("income_certificate", "certificate"),
            Map.entry("keybinding", "keybinding"),
            Map.entry("change_log", "data"),
            Map.entry("plugin_record", "data"),
            Map.entry("outbox", "sync"));

    /** Owner to the other owners whose tables it may reference. */
    static final Map<String, Set<String>> MAY_REFERENCE = Map.ofEntries(
            Map.entry("account", Set.of()),
            Map.entry("coverage", Set.of()),
            Map.entry("statement", Set.of("account", "coverage")),
            Map.entry("movement", Set.of("statement", "account", "coverage")),
            Map.entry("transfer", Set.of("movement")),
            Map.entry("classification", Set.of("movement")),
            Map.entry("planning", Set.of("classification")),
            Map.entry("taxentry", Set.of()),
            Map.entry("certificate", Set.of()),
            Map.entry("keybinding", Set.of()),
            Map.entry("data", Set.of()),
            Map.entry("sync", Set.of()));
}
