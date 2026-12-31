package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.plugin;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter.SqliteDataArchiveAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter.PendingRestore;
import io.github.gerarc.arqueo.domain.data.spi.DataArchivePort;
import io.github.gerarc.arqueo.domain.account.spi.AccountCommandPort;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.audit.spi.AuditQueryPort;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateCommandPort;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.DefaultClassificationCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.domain.data.spi.DatabaseBackupPort;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordQueryPort;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentQueryPort;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingCommandPort;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingQueryPort;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.planning.spi.BudgetCommandPort;
import io.github.gerarc.arqueo.domain.planning.spi.BudgetQueryPort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.model.StorageLocation;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.domain.shared.spi.PluginSchemaPort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryCommandPort;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryQueryPort;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchCommandPort;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter.AccountCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter.AccountQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.adapter.AnalyticsQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.adapter.AuditQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.adapter.IncomeCertificateCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.adapter.IncomeCertificateQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.CategoryCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.CategoryQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.ClassificationRuleCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.ClassificationRuleQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.DefaultClassificationCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.MovementClassificationCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.MovementClassificationQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter.ChangeLogCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter.ChangeLogQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter.DatabaseBackupAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter.PluginRecordAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.adapter.KeybindingCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.adapter.KeybindingQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.adapter.MovementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.adapter.BudgetCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.adapter.BudgetQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema.adapter.PluginSchemaAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter.StatementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.adapter.TaxEntryCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.adapter.TaxEntryQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.adapter.TransferMatchCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.adapter.TransferMatchQueryAdapter;

/**
 * System plugin "persistence": opens (and migrates) the SQLite database found at the host's {@link StorageLocation} and
 * provides every storage port of the features as a service. The features never see an adapter type.
 */
public final class SqlitePersistencePlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("persistence", "1", "Persistence (SQLite)");
    }

    @Override
    public void configure(Registry registry) {
        registry.bind(SqliteDatabase.class)
                .from(StorageLocation.class, storage -> {
                    PendingRestore.apply(storage.databaseFile(), storage.backups());
                    return SqliteDatabase.open(storage.databaseFile());
                });
        registry.provide(AccountCommandPort.class)
                .with(AccountCommandAdapter.class);
        registry.provide(AccountQueryPort.class)
                .with(AccountQueryAdapter.class);
        registry.provide(AnalyticsQueryPort.class)
                .with(AnalyticsQueryAdapter.class);
        registry.provide(AuditQueryPort.class)
                .with(AuditQueryAdapter.class);
        registry.provide(IncomeCertificateCommandPort.class)
                .with(IncomeCertificateCommandAdapter.class);
        registry.provide(IncomeCertificateQueryPort.class)
                .with(IncomeCertificateQueryAdapter.class);
        registry.provide(CategoryCommandPort.class)
                .with(CategoryCommandAdapter.class);
        registry.provide(CategoryQueryPort.class)
                .with(CategoryQueryAdapter.class);
        registry.provide(ClassificationRuleCommandPort.class)
                .with(ClassificationRuleCommandAdapter.class);
        registry.provide(ClassificationRuleQueryPort.class)
                .with(ClassificationRuleQueryAdapter.class);
        registry.provide(DefaultClassificationCommandPort.class)
                .with(DefaultClassificationCommandAdapter.class);
        registry.provide(MovementClassificationCommandPort.class)
                .with(MovementClassificationCommandAdapter.class);
        registry.provide(MovementClassificationQueryPort.class)
                .with(MovementClassificationQueryAdapter.class);
        registry.provide(ChangeLogCommandPort.class)
                .with(ChangeLogCommandAdapter.class);
        registry.provide(ChangeLogQueryPort.class)
                .with(ChangeLogQueryAdapter.class);
        registry.provide(DocumentCommandPort.class)
                .with(DocumentCommandAdapter.class);
        registry.provide(DocumentQueryPort.class)
                .with(DocumentQueryAdapter.class);
        registry.provide(KeybindingCommandPort.class)
                .with(KeybindingCommandAdapter.class);
        registry.provide(KeybindingQueryPort.class)
                .with(KeybindingQueryAdapter.class);
        registry.provide(MovementQueryPort.class)
                .with(MovementQueryAdapter.class);
        registry.provide(BudgetCommandPort.class)
                .with(BudgetCommandAdapter.class);
        registry.provide(BudgetQueryPort.class)
                .with(BudgetQueryAdapter.class);
        registry.provide(StatementQueryPort.class)
                .with(StatementQueryAdapter.class);
        registry.provide(TaxEntryCommandPort.class)
                .with(TaxEntryCommandAdapter.class);
        registry.provide(TaxEntryQueryPort.class)
                .with(TaxEntryQueryAdapter.class);
        registry.provide(TransferMatchCommandPort.class)
                .with(TransferMatchCommandAdapter.class);
        registry.provide(TransferMatchQueryPort.class)
                .with(TransferMatchQueryAdapter.class);
        registry.provide(DatabaseBackupPort.class)
                .from(SqliteDatabase.class, StorageLocation.class, (database, storage) -> new DatabaseBackupAdapter(database, storage.backups()));
        registry.provide(DataArchivePort.class)
                .with(SqliteDataArchiveAdapter.class);
        // Optional: a plugin that needs tables of its own asks for its private database; the others never do.
        registry.provide(PluginSchemaPort.class)
                .from(SqliteDatabase.class, StorageLocation.class, (database, storage) ->
                        new PluginSchemaAdapter(database, storage.folder().resolve("schemas"), storage.backups()));
        registry.bind(PluginRecordAdapter.class)
                .with(PluginRecordAdapter.class);
        registry.provide(PluginRecordCommandPort.class)
                .from(PluginRecordAdapter.class, adapter -> adapter);
        registry.provide(PluginRecordQueryPort.class)
                .from(PluginRecordAdapter.class, adapter -> adapter);
    }
}
