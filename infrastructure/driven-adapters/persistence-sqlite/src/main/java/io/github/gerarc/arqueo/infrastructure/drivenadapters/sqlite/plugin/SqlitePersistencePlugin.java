package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.plugin;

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
import io.github.gerarc.arqueo.domain.storage.model.StorageLocation;
import io.github.gerarc.arqueo.domain.storage.spi.PluginSchemaPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema.adapter.PluginSchemaAdapter;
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
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter.StatementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.adapter.TaxEntryCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.adapter.TaxEntryQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.adapter.TransferMatchCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.adapter.TransferMatchQueryAdapter;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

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
    public void start(PluginContext context) {
        StorageLocation storage = context.service(StorageLocation.class);
        SqliteDatabase database = SqliteDatabase.open(storage.databaseFile());
        context.provide(AccountCommandPort.class, new AccountCommandAdapter(database));
        context.provide(AccountQueryPort.class, new AccountQueryAdapter(database));
        context.provide(AnalyticsQueryPort.class, new AnalyticsQueryAdapter(database));
        context.provide(AuditQueryPort.class, new AuditQueryAdapter(database));
        context.provide(IncomeCertificateCommandPort.class, new IncomeCertificateCommandAdapter(database));
        context.provide(IncomeCertificateQueryPort.class, new IncomeCertificateQueryAdapter(database));
        context.provide(CategoryCommandPort.class, new CategoryCommandAdapter(database));
        context.provide(CategoryQueryPort.class, new CategoryQueryAdapter(database));
        context.provide(ClassificationRuleCommandPort.class, new ClassificationRuleCommandAdapter(database));
        context.provide(ClassificationRuleQueryPort.class, new ClassificationRuleQueryAdapter(database));
        context.provide(DefaultClassificationCommandPort.class, new DefaultClassificationCommandAdapter(database));
        context.provide(MovementClassificationCommandPort.class, new MovementClassificationCommandAdapter(database));
        context.provide(MovementClassificationQueryPort.class, new MovementClassificationQueryAdapter(database));
        context.provide(ChangeLogCommandPort.class, new ChangeLogCommandAdapter(database));
        context.provide(ChangeLogQueryPort.class, new ChangeLogQueryAdapter(database));
        context.provide(DatabaseBackupPort.class, new DatabaseBackupAdapter(database, storage.backups()));
        // Optional: a plugin that needs tables of its own asks for its private database; the others never do.
        context.provide(PluginSchemaPort.class, new PluginSchemaAdapter(database,
                storage.folder().resolve("schemas"), storage.backups()));
        PluginRecordAdapter pluginRecordAdapter = new PluginRecordAdapter(database);
        context.provide(PluginRecordCommandPort.class, pluginRecordAdapter);
        context.provide(PluginRecordQueryPort.class, pluginRecordAdapter);
        context.provide(DocumentCommandPort.class, new DocumentCommandAdapter(database));
        context.provide(DocumentQueryPort.class, new DocumentQueryAdapter(database));
        context.provide(KeybindingCommandPort.class, new KeybindingCommandAdapter(database));
        context.provide(KeybindingQueryPort.class, new KeybindingQueryAdapter(database));
        context.provide(MovementQueryPort.class, new MovementQueryAdapter(database));
        context.provide(BudgetCommandPort.class, new BudgetCommandAdapter(database));
        context.provide(BudgetQueryPort.class, new BudgetQueryAdapter(database));
        context.provide(StatementQueryPort.class, new StatementQueryAdapter(database));
        context.provide(TaxEntryCommandPort.class, new TaxEntryCommandAdapter(database));
        context.provide(TaxEntryQueryPort.class, new TaxEntryQueryAdapter(database));
        context.provide(TransferMatchCommandPort.class, new TransferMatchCommandAdapter(database));
        context.provide(TransferMatchQueryPort.class, new TransferMatchQueryAdapter(database));
    }
}
