package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition;

import io.github.gerarc.arqueo.application.account.usecase.LinkPreviousAccountUseCase;
import io.github.gerarc.arqueo.application.account.usecase.UpdateAccountAliasUseCase;
import io.github.gerarc.arqueo.application.analytics.usecase.GetBehaviourReportUseCase;
import io.github.gerarc.arqueo.application.analytics.usecase.GetRecurringReportUseCase;
import io.github.gerarc.arqueo.application.analytics.usecase.GetSummaryReportUseCase;
import io.github.gerarc.arqueo.application.audit.usecase.GetAuditReportUseCase;
import io.github.gerarc.arqueo.application.certificate.usecase.GetPayrollCrossChecksUseCase;
import io.github.gerarc.arqueo.application.certificate.usecase.ImportIncomeCertificateUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.*;
import io.github.gerarc.arqueo.application.classification.usecase.ApplyClassificationRulesUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.ClassifyMovementUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.CreateCategoryUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.CreateClassificationRuleUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.DeleteClassificationRuleUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.GetClassificationSummaryUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.ListCategoriesUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.ListClassificationRulesUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.ListUnclassifiedMovementsUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.ReorderClassificationRulesUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.SeedDefaultClassificationUseCase;
import io.github.gerarc.arqueo.application.classification.usecase.UpdateClassificationRuleUseCase;
import io.github.gerarc.arqueo.application.coverage.usecase.GetCoverageReportUseCase;
import io.github.gerarc.arqueo.application.coverage.usecase.GetYearOverviewUseCase;
import io.github.gerarc.arqueo.application.coverage.usecase.ListYearsUseCase;
import io.github.gerarc.arqueo.application.export.usecase.ExportTableUseCase;
import io.github.gerarc.arqueo.application.importing.usecase.ImportStatementsUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.GetBalanceHistoryUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.GetMovementDetailUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.ListAllMovementsUseCase;
import io.github.gerarc.arqueo.application.data.usecase.ListChangesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.DeleteEntityUseCase;
import io.github.gerarc.arqueo.application.data.usecase.SaveEntitiesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.ConfirmPendingWriteUseCase;
import io.github.gerarc.arqueo.application.data.usecase.ListPendingWritesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.SaveEntityUseCase;
import io.github.gerarc.arqueo.application.data.utils.PendingWrites;
import io.github.gerarc.arqueo.application.tax.usecase.EvaluateFilingObligationUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetEquityReportUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetTaxIncomeReportUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetTaxParametersUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetTaxReportUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetTaxSimulationUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.LoadSuggestedTaxBracketsUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.SetTaxBracketsUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.SetTaxParameterUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.SetTrmUseCase;
import io.github.gerarc.arqueo.application.taxentry.usecase.AddTaxEntryUseCase;
import io.github.gerarc.arqueo.application.taxentry.usecase.ListTaxEntriesUseCase;
import io.github.gerarc.arqueo.application.taxentry.usecase.RemoveTaxEntryUseCase;
import io.github.gerarc.arqueo.application.taxentry.usecase.UpdateTaxEntryUseCase;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ClassifyMovementServicePort;
import io.github.gerarc.arqueo.domain.classification.api.CreateCategoryServicePort;
import io.github.gerarc.arqueo.domain.classification.api.CreateClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.api.DeleteClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.api.GetClassificationSummaryServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ListClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ListUnclassifiedMovementsServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ReorderClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.SeedDefaultClassificationServicePort;
import io.github.gerarc.arqueo.domain.classification.api.UpdateClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.data.api.ConfirmPendingWriteServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListPendingWritesServicePort;
import io.github.gerarc.arqueo.application.account.utils.AccountAliasWriter;
import io.github.gerarc.arqueo.application.classification.utils.CategoryWriter;
import io.github.gerarc.arqueo.application.classification.utils.RuleWriter;
import io.github.gerarc.arqueo.domain.data.api.DeleteEntityServicePort;
import io.github.gerarc.arqueo.domain.data.api.SaveEntitiesServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxParametersServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.LoadSuggestedTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxParameterServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTrmServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.AddTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.RemoveTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.UpdateTaxEntryServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller.DeleteDataController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller.SaveAllDataController;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.DeleteDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.SaveAllDataServicePort;
import io.github.gerarc.arqueo.application.data.usecase.UndoActorChangesUseCase;
import io.github.gerarc.arqueo.domain.data.spi.EntityWriter;
import io.github.gerarc.arqueo.application.movement.utils.MovementWriter;
import io.github.gerarc.arqueo.domain.data.api.ListChangesServicePort;
import io.github.gerarc.arqueo.domain.data.api.SaveEntityServicePort;
import io.github.gerarc.arqueo.domain.data.api.UndoActorChangesServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller.SaveDataController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.utils.CallLimiter;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.SaveDataServicePort;
import io.github.gerarc.arqueo.application.data.usecase.DescribeEntitiesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.QueryEntitiesUseCase;
import io.github.gerarc.arqueo.application.coverage.utils.AccountEntitySource;
import io.github.gerarc.arqueo.application.classification.utils.CategoryEntitySource;
import io.github.gerarc.arqueo.application.classification.utils.RuleEntitySource;
import io.github.gerarc.arqueo.application.transfer.utils.TransferEntitySource;
import io.github.gerarc.arqueo.application.coverage.utils.StatementEntitySource;
import io.github.gerarc.arqueo.domain.data.spi.EntitySource;
import io.github.gerarc.arqueo.application.movement.utils.MovementEntitySource;
import io.github.gerarc.arqueo.domain.data.api.DescribeEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.api.QueryEntitiesServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller.QueryDataController;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort;
import io.github.gerarc.arqueo.application.movement.usecase.QueryMovementsUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.DeleteBudgetUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.GetFlowDiagramUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.GetPeriodComparisonUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.ListBudgetProgressUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.SaveBudgetUseCase;
import io.github.gerarc.arqueo.application.profile.usecase.GetFinancialProfileUseCase;
import io.github.gerarc.arqueo.application.importing.utils.StatementParserRegistry;
import io.github.gerarc.arqueo.application.tax.usecase.*;
import io.github.gerarc.arqueo.application.transfer.usecase.DetectInternalTransfersUseCase;
import io.github.gerarc.arqueo.application.transfer.usecase.ListInternalTransfersUseCase;
import io.github.gerarc.arqueo.application.transfer.usecase.RemoveInternalTransferUseCase;
import io.github.gerarc.arqueo.domain.account.api.LinkPreviousAccountServicePort;
import io.github.gerarc.arqueo.domain.account.api.UpdateAccountAliasServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetBehaviourReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetRecurringReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetSummaryReportServicePort;
import io.github.gerarc.arqueo.domain.audit.api.GetAuditReportServicePort;
import io.github.gerarc.arqueo.domain.certificate.api.ImportIncomeCertificateServicePort;
import io.github.gerarc.arqueo.domain.classification.api.*;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort;
import io.github.gerarc.arqueo.domain.movement.api.GetBalanceHistoryServicePort;
import io.github.gerarc.arqueo.domain.movement.api.GetMovementDetailServicePort;
import io.github.gerarc.arqueo.domain.movement.api.ListAllMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.domain.planning.api.DeleteBudgetServicePort;
import io.github.gerarc.arqueo.domain.planning.api.GetFlowDiagramServicePort;
import io.github.gerarc.arqueo.domain.planning.api.GetPeriodComparisonServicePort;
import io.github.gerarc.arqueo.domain.planning.api.ListBudgetProgressServicePort;
import io.github.gerarc.arqueo.domain.planning.api.SaveBudgetServicePort;
import io.github.gerarc.arqueo.domain.profile.api.GetFinancialProfileServicePort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.tax.api.*;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.api.ListInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.api.RemoveInternalTransferServicePort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.adapter.CsvTableExportAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.adapter.XlsxTableExportAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter.PdfBoxTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.adapter.PdfFileSourceAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.*;
import io.github.gerarc.arqueo.application.keybinding.usecase.ListKeybindingsUseCase;
import io.github.gerarc.arqueo.application.keybinding.usecase.ResetKeybindingsUseCase;
import io.github.gerarc.arqueo.application.keybinding.usecase.SetKeybindingUseCase;
import io.github.gerarc.arqueo.application.keybinding.utils.KeybindingRegistry;
import io.github.gerarc.arqueo.domain.keybinding.api.ListKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.ResetKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.SetKeybindingServicePort;
import io.github.gerarc.arqueo.application.plugin.usecase.ListPluginsUseCase;
import io.github.gerarc.arqueo.application.plugin.usecase.RescanPluginsUseCase;
import io.github.gerarc.arqueo.application.plugin.usecase.SetPluginApprovalUseCase;
import io.github.gerarc.arqueo.domain.plugin.api.ListPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.RescanPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.SetPluginApprovalServicePort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParserCatalog;
import io.github.gerarc.arqueo.domain.account.spi.AccountCommandPort;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.audit.spi.AuditQueryPort;
import io.github.gerarc.arqueo.domain.planning.spi.BudgetCommandPort;
import io.github.gerarc.arqueo.domain.planning.spi.BudgetQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.ClassificationRuleQueryPort;
import io.github.gerarc.arqueo.domain.data.spi.DatabaseBackupPort;
import io.github.gerarc.arqueo.domain.classification.spi.DefaultClassificationCommandPort;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentQueryPort;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateCommandPort;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateQueryPort;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingCommandPort;
import io.github.gerarc.arqueo.domain.keybinding.spi.KeybindingQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationCommandPort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryCommandPort;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryQueryPort;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchCommandPort;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.StorageLocation;
import io.github.gerarc.arqueo.kernel.plugin.PluginKernel;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.adapter.PluginApprovalCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.adapter.PluginHostAdapter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.plugin.utils.PluginGateway;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.adapter.EventBusAdapter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.ActionContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.EventContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.ExporterContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.ImporterContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.ParserContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.ThemeContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.ViewContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.WidgetContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution;
import io.github.gerarc.arqueo.pluginapi.domain.theme.model.ThemeContribution;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.BuiltInActions;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.parser.AcciValUnifiedParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaCardParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaLegacyCardParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaFundParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaSavingsParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.parser.Form220Parser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.taxparameters.parameters.adapter.FileTaxParametersAdapter;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Locale;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.SCOPE_DATA_PREFIX;

/**
 * Builds the object graph of the application once. This is the only place that knows the adapters and
 * wires them to the use cases, by manual constructor injection.
 */
public final class ArqueoComposition {

    private final ImportStatementsServicePort importStatements;
    private final GetCoverageReportServicePort coverage;
    private final ListYearsServicePort listYears;
    private final GetYearOverviewServicePort yearOverview;
    private final QueryMovementsServicePort queryMovements;
    private final GetBalanceHistoryServicePort balanceHistory;
    private final UpdateAccountAliasServicePort updateAccountAlias;
    private final LinkPreviousAccountServicePort linkPreviousAccount;
    private final DetectInternalTransfersServicePort detectInternalTransfers;
    private final ListInternalTransfersServicePort listInternalTransfers;
    private final RemoveInternalTransferServicePort removeInternalTransfer;
    private final GetSummaryReportServicePort summaryReport;
    private final GetAuditReportServicePort auditReport;
    private final GetBehaviourReportServicePort behaviourReport;
    private final GetFinancialProfileServicePort financialProfile;
    private final GetPeriodComparisonServicePort periodComparison;
    private final GetFlowDiagramServicePort flowDiagram;
    private final ListBudgetProgressServicePort budgetProgress;
    private final SaveBudgetServicePort saveBudget;
    private final DeleteBudgetServicePort deleteBudget;
    private final GetRecurringReportServicePort recurringReport;
    private final GetMovementDetailServicePort movementDetail;
    private final ListAllMovementsServicePort listAllMovements;
    private final ExportTableServicePort exportTable;
    private final io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort events;
    private final io.github.gerarc.arqueo.domain.plugin.api.NotifyViewOpenedServicePort notifyViewOpened;
    private final PendingWrites pendingWrites;
    private final io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.BulkWritePreference bulkWritePreference;
    private final ListPendingWritesServicePort listPendingWrites;
    private final ConfirmPendingWriteServicePort confirmPendingWrite;
    private final GetTaxReportServicePort taxReport;
    private final GetTaxParametersServicePort taxParameters;
    private final SetTaxParameterServicePort setTaxParameter;
    private final AddTaxEntryServicePort addTaxEntry;
    private final UpdateTaxEntryServicePort updateTaxEntry;
    private final SetTaxBracketsServicePort setTaxBrackets;
    private final SetTrmServicePort setTrm;
    private final ImportIncomeCertificateServicePort importIncomeCertificate;
    private final LoadSuggestedTaxBracketsServicePort loadSuggestedBrackets;
    private final RemoveTaxEntryServicePort removeTaxEntry;
    private final Path taxDirectory;
    private final Optional<Path> pluginDirectory;
    private final ListPluginsServicePort listPlugins;
    private final SetPluginApprovalServicePort setPluginApproval;
    private final RescanPluginsServicePort rescanPlugins;
    private final KeybindingRegistry keybindingRegistry = new KeybindingRegistry();
    private final PluginHostAdapter pluginHost;
    /** The kernel the bundled (system) plugins run on. */
    private final PluginKernel systemKernel;
    /** One handler per kind of contribution; each takes that kind to the system that owns it. */
    private final List<ContributionHandler> contributionHandlers;
    private final ActionContributionHandler pluginActions;
    private final UndoActorChangesServicePort undoActorChanges;
    private final ListChangesServicePort listChanges;
    private final ViewContributionHandler pluginViews;
    private final WidgetContributionHandler pluginWidgets;
    private final java.util.function.Function<io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery,
            io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows> panelData;
    private final java.util.function.Supplier<java.util.Set<java.util.Currency>> panelCurrencies;
    private final io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.SettingsContributionHandler pluginSettings;
    private final io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.StatusContributionHandler pluginStatus;
    private final ExporterContributionHandler pluginExporters = new ExporterContributionHandler();
    private final ImporterContributionHandler pluginImporters = new ImporterContributionHandler();
    private final io.github.gerarc.arqueo.domain.importing.api.ImportFileServicePort importFile;
    private final ThemeContributionHandler pluginThemes;
    private final List<Runnable> pluginListeners = new java.util.concurrent.CopyOnWriteArrayList<>();
    private final ListKeybindingsServicePort listKeybindings;
    private final SetKeybindingServicePort setKeybinding;
    private final ResetKeybindingsServicePort resetKeybindings;
    private final ApplyClassificationRulesServicePort applyClassificationRules;
    private final System.Logger log = System.getLogger(ArqueoComposition.class.getName());
    private final ClassifyMovementServicePort classifyMovement;
    private final CreateCategoryServicePort createCategory;
    private final CreateClassificationRuleServicePort createClassificationRule;
    private final DeleteClassificationRuleServicePort deleteClassificationRule;
    private final GetClassificationSummaryServicePort getClassificationSummary;
    private final ListCategoriesServicePort listCategories;
    private final ListClassificationRulesServicePort listClassificationRules;
    private final ListUnclassifiedMovementsServicePort listUnclassifiedMovements;
    private final ReorderClassificationRulesServicePort reorderClassificationRules;
    private final SeedDefaultClassificationServicePort seedDefaultClassification;
    private final UpdateClassificationRuleServicePort updateClassificationRule;

    /**
     * Opens (and migrates) the database and wires the use cases.
     *
     * @param databaseFile SQLite file; created with its parent folders when absent
     * @param passwords    where PDF passwords come from
     */
    public ArqueoComposition(Path databaseFile, PdfPasswordProvider passwords) {
        this(databaseFile, passwords, false);
    }

    /**
     * Like the constructor without the flag; when {@code externalPlugins} is true the approved parser plugins found
     * in the {@code plugins} folder next to the database are loaded too.
     */
    public ArqueoComposition(Path databaseFile, PdfPasswordProvider passwords, boolean externalPlugins) {
        this(databaseFile, passwords, externalPlugins, Optional.empty());
    }

    /** @param devPlugin a plugin folder under development: it is the only plugin loaded, approved for this run */
    public ArqueoComposition(Path databaseFile, PdfPasswordProvider passwords, boolean externalPlugins,
            Optional<io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.DevPluginFolder> devPlugin) {
        // The bundled plugins run on a kernel started first; the storage ports come from the persistence plugin.
        this.systemKernel = SystemKernel.start(new StorageLocation(databaseFile));
        DocumentCommandPort documentCommands = systemKernel.service(DocumentCommandPort.class);
        DocumentQueryPort documentQueries = systemKernel.service(DocumentQueryPort.class);
        StatementQueryPort statementQueries = systemKernel.service(StatementQueryPort.class);
        MovementQueryPort movementQueries = systemKernel.service(MovementQueryPort.class);
        AccountCommandPort accountCommands = systemKernel.service(AccountCommandPort.class);
        AccountQueryPort accountQueries = systemKernel.service(AccountQueryPort.class);
        TransferMatchCommandPort transferCommands = systemKernel.service(TransferMatchCommandPort.class);
        TransferMatchQueryPort transferQueries = systemKernel.service(TransferMatchQueryPort.class);

        CategoryQueryPort categoryQueries = systemKernel.service(CategoryQueryPort.class);
        CategoryCommandPort categoryCommands = systemKernel.service(CategoryCommandPort.class);
        ClassificationRuleQueryPort ruleQueries = systemKernel.service(ClassificationRuleQueryPort.class);
        ClassificationRuleCommandPort ruleCommands = systemKernel.service(ClassificationRuleCommandPort.class);
        MovementClassificationQueryPort classificationQueries = systemKernel.service(MovementClassificationQueryPort.class);
        MovementClassificationCommandPort classificationCommands = systemKernel.service(MovementClassificationCommandPort.class);

        EventBusAdapter eventBus = new EventBusAdapter();
        // Every event goes through the budget watch, which passes it to the plugins and adds BudgetExceeded after the
        // ones that can change what was spent.
        ListBudgetProgressServicePort watchedBudgets =
                new ListBudgetProgressUseCase(systemKernel.service(BudgetQueryPort.class), systemKernel.service(AnalyticsQueryPort.class));
        // The currencies of the accounts that have documents: what the budget and summary datasets are split by.
        java.util.function.Supplier<java.util.Set<java.util.Currency>> currencies =
                () -> new GetCoverageReportUseCase(statementQueries, documentQueries).getCoverageReport()
                        .accounts().stream()
                        .map(io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage::currency)
                        .collect(java.util.stream.Collectors.toSet());
        io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort publisher =
                new io.github.gerarc.arqueo.application.planning.utils.BudgetExceededWatch(eventBus, watchedBudgets,
                        currencies, ClockPort.system(),
                        java.util.concurrent.Executors.newSingleThreadExecutor(runnable -> {
                            Thread thread = new Thread(runnable, "arqueo-budget-watch");
                            thread.setDaemon(true);
                            return thread;
                        }));
        this.events = publisher;
        this.applyClassificationRules = new ApplyClassificationRulesUseCase(ruleQueries, classificationQueries,
                classificationCommands, ClockPort.system(), publisher);
        this.classifyMovement = new ClassifyMovementUseCase(classificationCommands, classificationQueries,
                categoryQueries, applyClassificationRules, ClockPort.system());
        this.createCategory = new CreateCategoryUseCase(categoryCommands, ClockPort.system());
        this.createClassificationRule = new CreateClassificationRuleUseCase(ruleCommands, ruleQueries,
                categoryQueries, applyClassificationRules, ClockPort.system());
        this.updateClassificationRule = new UpdateClassificationRuleUseCase(ruleCommands, ruleQueries,
                categoryQueries, applyClassificationRules, ClockPort.system());
        this.deleteClassificationRule = new DeleteClassificationRuleUseCase(ruleCommands, ruleQueries,
                applyClassificationRules, ClockPort.system());
        this.reorderClassificationRules = new ReorderClassificationRulesUseCase(ruleCommands, ruleQueries,
                applyClassificationRules, ClockPort.system());
        this.listClassificationRules = new ListClassificationRulesUseCase(ruleQueries);
        this.listCategories = new ListCategoriesUseCase(categoryQueries);
        this.listUnclassifiedMovements = new ListUnclassifiedMovementsUseCase(classificationQueries);
        this.getClassificationSummary = new GetClassificationSummaryUseCase(classificationQueries);
        this.seedDefaultClassification = new SeedDefaultClassificationUseCase(categoryQueries,
                systemKernel.service(DefaultClassificationCommandPort.class), applyClassificationRules, ClockPort.system());
        // The predefined categories and rules are inserted once, the first time this database is opened.
        seedDefaultClassification.seedDefaultClassification();
        this.detectInternalTransfers =
                new DetectInternalTransfersUseCase(transferCommands, transferQueries, ClockPort.system());
        this.pluginDirectory = devPlugin.isPresent() ? devPlugin.map(
                        io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.DevPluginFolder::pluginsDirectory)
                : externalPlugins
                ? Optional.of(databaseFile.toAbsolutePath().getParent().resolve("plugins")) : Optional.empty();
        // The read-only ports plugins may ask for; they only depend on query adapters, so they exist before the plugins load.
        this.listYears = new ListYearsUseCase(statementQueries, accountQueries);
        this.yearOverview = new GetYearOverviewUseCase(statementQueries, documentQueries, accountQueries);
        this.queryMovements = new QueryMovementsUseCase(movementQueries);
        AnalyticsQueryPort analyticsQueries = systemKernel.service(AnalyticsQueryPort.class);
        this.summaryReport = new GetSummaryReportUseCase(analyticsQueries);
        this.pluginHost = new PluginHostAdapter(pluginDirectory);
        // What a plugin can reach is the contract's read ports, served by the plugin gateway from the use cases.
        new PluginGateway(queryMovements, listYears, yearOverview, summaryReport).ports().forEach(pluginHost::offer);
        // The data catalog: one instance per plugin, built from the scopes it declared and checked on every call.
        List<EntitySource> catalog = List.of(new MovementEntitySource(new ListAllMovementsUseCase(movementQueries)),
                new CategoryEntitySource(listCategories),
                new AccountEntitySource(new GetCoverageReportUseCase(statementQueries, documentQueries)),
                new StatementEntitySource(new GetCoverageReportUseCase(statementQueries, documentQueries)),
                new RuleEntitySource(listClassificationRules),
                new io.github.gerarc.arqueo.application.planning.utils.BudgetEntitySource(watchedBudgets, currencies,
                        ClockPort.system()),
                new io.github.gerarc.arqueo.application.coverage.utils.DocumentEntitySource(
                        new GetCoverageReportUseCase(statementQueries, documentQueries)),
                new io.github.gerarc.arqueo.application.analytics.utils.SummaryEntitySource(summaryReport, currencies),
                new io.github.gerarc.arqueo.application.coverage.utils.CoverageEntitySource(
                        new GetCoverageReportUseCase(statementQueries, documentQueries)),
                new TransferEntitySource(new ListInternalTransfersUseCase(transferQueries)),
                new io.github.gerarc.arqueo.application.taxentry.utils.TaxEntryEntitySource(listYears,
                        new ListTaxEntriesUseCase(systemKernel.service(TaxEntryQueryPort.class))));
        DescribeEntitiesServicePort describeEntities = new DescribeEntitiesUseCase(catalog);
        QueryEntitiesServicePort queryEntities = new QueryEntitiesUseCase(catalog);
        this.panelData = new QueryDataController(describeEntities, queryEntities,
                io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.SCOPES)::query;
        this.panelCurrencies = currencies;
        // One limit of 600 queries a minute per plugin, however many ports it asks for.
        java.util.Map<String, CallLimiter> queryLimiters = new java.util.concurrent.ConcurrentHashMap<>();
        pluginHost.offerScoped(QueryDataServicePort.class, SCOPE_DATA_PREFIX,
                (id, scopes) -> new QueryDataController(describeEntities, queryEntities, scopes,
                        queryLimiters.computeIfAbsent(id, key -> new CallLimiter(600))));
        // Writes go through the use cases that own the rules, are logged per plugin and can be undone per plugin.
        ChangeLogCommandPort changeLogCommands = systemKernel.service(ChangeLogCommandPort.class);
        ChangeLogQueryPort changeLogQueries = systemKernel.service(ChangeLogQueryPort.class);
        UpdateAccountAliasServicePort aliasWriter = new UpdateAccountAliasUseCase(accountCommands, accountQueries,
                ClockPort.system());
        List<EntityWriter> writers = List.of(new MovementWriter(classifyMovement, classificationQueries),
                new CategoryWriter(createCategory, listCategories),
                new RuleWriter(createClassificationRule, updateClassificationRule, deleteClassificationRule,
                        listClassificationRules),
                new AccountAliasWriter(aliasWriter, accountQueries));
        DatabaseBackupPort backups = systemKernel.service(DatabaseBackupPort.class);
        SaveEntityServicePort saveEntity = new SaveEntityUseCase(writers, changeLogCommands, ClockPort.system(), publisher,
                changeLogQueries, backups);
        DeleteEntityServicePort deleteEntity = new DeleteEntityUseCase(writers, changeLogCommands, ClockPort.system(),
                publisher, changeLogQueries, backups);
        // A batch bigger than the user's threshold waits for the user in Settings.
        PendingWrites held = new PendingWrites();
        this.pendingWrites = held;
        this.bulkWritePreference = new io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.BulkWritePreference();
        SaveEntitiesUseCase saveEntitiesUseCase = new SaveEntitiesUseCase(writers, changeLogCommands,
                ClockPort.system(), publisher, changeLogQueries, backups, bulkWritePreference::threshold, held);
        SaveEntitiesServicePort saveEntities = saveEntitiesUseCase;
        this.listPendingWrites = new ListPendingWritesUseCase(held);
        this.confirmPendingWrite = new ConfirmPendingWriteUseCase(held, saveEntitiesUseCase);
        this.notifyViewOpened = new io.github.gerarc.arqueo.application.plugin.usecase.NotifyViewOpenedUseCase(publisher);
        this.undoActorChanges = new UndoActorChangesUseCase(writers, changeLogQueries, changeLogCommands,
                ClockPort.system());
        this.listChanges = new ListChangesUseCase(changeLogQueries);
        pluginHost.offerScoped(SaveDataServicePort.class, SCOPE_DATA_PREFIX,
                (id, scopes) -> new SaveDataController(saveEntity, id, scopes));
        pluginHost.offerScoped(DeleteDataServicePort.class, SCOPE_DATA_PREFIX,
                (id, scopes) -> new DeleteDataController(deleteEntity, id, scopes));
        pluginHost.offerScoped(SaveAllDataServicePort.class, SCOPE_DATA_PREFIX,
                (id, scopes) -> new SaveAllDataController(saveEntities, id, scopes));
        // The data a plugin keeps for itself, in its own collections of the database.
        io.github.gerarc.arqueo.domain.data.spi.PluginRecordCommandPort pluginRecordCommands =
                systemKernel.service(io.github.gerarc.arqueo.domain.data.spi.PluginRecordCommandPort.class);
        io.github.gerarc.arqueo.domain.data.spi.PluginRecordQueryPort pluginRecordQueries =
                systemKernel.service(io.github.gerarc.arqueo.domain.data.spi.PluginRecordQueryPort.class);
        var putRecord = new io.github.gerarc.arqueo.application.data.usecase.PutPluginRecordUseCase(pluginRecordCommands,
                pluginRecordQueries, ClockPort.system());
        var listRecords = new io.github.gerarc.arqueo.application.data.usecase.ListPluginRecordsUseCase(pluginRecordQueries);
        var deleteRecord = new io.github.gerarc.arqueo.application.data.usecase.DeletePluginRecordUseCase(pluginRecordCommands,
                ClockPort.system());
        pluginHost.offerScoped(io.github.gerarc.arqueo.pluginapi.domain.store.api.PluginStoreServicePort.class,
                io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.SCOPE_STORE_PREFIX,
                (id, scopes) -> new io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.store.controller
                        .PluginStoreController(putRecord, listRecords, deleteRecord, id, scopes));
        BuiltInActions.all().forEach(keybindingRegistry::register);
        // Each kind of contribution has its own handler; a new kind is one more handler in this list.
        ParserContributionHandler pluginParsers = new ParserContributionHandler(() -> bundledParsers(systemKernel));
        this.pluginActions = new ActionContributionHandler(keybindingRegistry);
        this.pluginViews = new ViewContributionHandler(keybindingRegistry);
        this.pluginWidgets = new WidgetContributionHandler();
        this.pluginThemes = new ThemeContributionHandler();
        this.pluginSettings = new io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.SettingsContributionHandler();
        this.pluginStatus = new io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.StatusContributionHandler();
        this.contributionHandlers = List.of(pluginParsers, pluginActions, pluginViews, pluginWidgets, pluginSettings,
                pluginStatus, pluginThemes,
                pluginExporters, pluginImporters, new EventContributionHandler(eventBus));
        // Every time a plugin starts or stops, what it contributes is taken again, then the window is told.
        pluginHost.addListener(this::pluginsChanged);
        pluginHost.load(contributionHandlers.stream().collect(java.util.stream.Collectors.toMap(
                ContributionHandler::kind, ContributionHandler::reservedIds)));
        this.listPlugins = new ListPluginsUseCase(pluginHost);
        KeybindingQueryPort keybindingQueries = systemKernel.service(KeybindingQueryPort.class);
        KeybindingCommandPort keybindingCommands = systemKernel.service(KeybindingCommandPort.class);
        this.listKeybindings = new ListKeybindingsUseCase(keybindingRegistry, keybindingQueries);
        this.setKeybinding = new SetKeybindingUseCase(keybindingRegistry, keybindingQueries, keybindingCommands,
                ClockPort.system());
        this.resetKeybindings = new ResetKeybindingsUseCase(keybindingCommands, ClockPort.system());
        this.setPluginApproval = new SetPluginApprovalUseCase(pluginHost,
                new PluginApprovalCommandAdapter(pluginDirectory), pluginHost);
        RescanPluginsServicePort realRescan = new RescanPluginsUseCase(pluginHost, pluginHost);
        // In development mode "Look again" first copies the plugin folder again, so a rebuild is picked up.
        this.rescanPlugins = devPlugin.isPresent() ? () -> {
            devPlugin.get().sync();
            return realRescan.rescanPlugins();
        } : realRescan;
        this.importStatements = new ImportStatementsUseCase(
                new PdfFileSourceAdapter(),
                new PdfBoxTextExtractor(),
                passwords,
                new StatementParserRegistry(pluginParsers::parsers),
                documentCommands,
                ClockPort.system(),
                detectInternalTransfers,
                applyClassificationRules,
                publisher);
        this.importFile = new io.github.gerarc.arqueo.application.importing.usecase.ImportFileUseCase(
                pluginImporters::importers, documentCommands, ClockPort.system(), detectInternalTransfers,
                applyClassificationRules, publisher);
        this.coverage = new GetCoverageReportUseCase(statementQueries, documentQueries);
        this.balanceHistory = new GetBalanceHistoryUseCase(movementQueries, statementQueries);
        this.updateAccountAlias = new UpdateAccountAliasUseCase(accountCommands, accountQueries, ClockPort.system());
        this.linkPreviousAccount = new LinkPreviousAccountUseCase(accountCommands, accountQueries, ClockPort.system());
        this.listInternalTransfers = new ListInternalTransfersUseCase(transferQueries);
        this.removeInternalTransfer =
                new RemoveInternalTransferUseCase(transferCommands, transferQueries, ClockPort.system());
        this.behaviourReport = new GetBehaviourReportUseCase(analyticsQueries);
        this.financialProfile = new GetFinancialProfileUseCase(analyticsQueries, statementQueries);
        this.periodComparison = new GetPeriodComparisonUseCase(analyticsQueries);
        this.flowDiagram = new GetFlowDiagramUseCase(analyticsQueries);
        BudgetQueryPort budgetQueries = systemKernel.service(BudgetQueryPort.class);
        BudgetCommandPort budgetCommands = systemKernel.service(BudgetCommandPort.class);
        this.budgetProgress = new ListBudgetProgressUseCase(budgetQueries, analyticsQueries);
        this.saveBudget = new SaveBudgetUseCase(budgetCommands, categoryQueries, ClockPort.system());
        this.deleteBudget = new DeleteBudgetUseCase(budgetCommands, ClockPort.system());
        this.recurringReport = new GetRecurringReportUseCase(analyticsQueries, statementQueries);
        this.movementDetail = new GetMovementDetailUseCase(movementQueries, analyticsQueries);
        this.listAllMovements = new ListAllMovementsUseCase(movementQueries);
        CsvTableExportAdapter csv = new CsvTableExportAdapter();
        XlsxTableExportAdapter xlsx = new XlsxTableExportAdapter();
        // The file extension the user chose decides the writer; the adapters do not know each other.
        this.exportTable = new ExportTableUseCase((target, table) -> {
            var plugin = pluginExporters.forFile(target.getFileName().toString());
            if (plugin.isPresent()) {
                writeWithPlugin(plugin.get(), target, table);
            } else if (target.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
                xlsx.write(target, table);
            } else {
                csv.write(target, table);
            }
        });

        this.taxDirectory = databaseFile.toAbsolutePath().getParent().resolve("tax");
        FileTaxParametersAdapter taxFiles = new FileTaxParametersAdapter(taxDirectory);
        TaxEntryQueryPort taxEntryQueries = systemKernel.service(TaxEntryQueryPort.class);
        TaxEntryCommandPort taxEntryCommands = systemKernel.service(TaxEntryCommandPort.class);
        IncomeCertificateQueryPort certificateQueries = systemKernel.service(IncomeCertificateQueryPort.class);
        IncomeCertificateCommandPort certificateCommands = systemKernel.service(IncomeCertificateCommandPort.class);
        this.taxParameters = new GetTaxParametersUseCase(taxFiles);
        this.setTaxParameter = new SetTaxParameterUseCase(taxFiles);
        this.addTaxEntry = new AddTaxEntryUseCase(taxEntryCommands, ClockPort.system());
        this.removeTaxEntry = new RemoveTaxEntryUseCase(taxEntryCommands, ClockPort.system());
        this.updateTaxEntry = new UpdateTaxEntryUseCase(taxEntryCommands, ClockPort.system());
        this.setTaxBrackets = new SetTaxBracketsUseCase(taxFiles);
        this.setTrm = new SetTrmUseCase(taxFiles);
        this.importIncomeCertificate = new ImportIncomeCertificateUseCase(new PdfBoxTextExtractor(),
                new Form220Parser(), taxEntryQueries, taxEntryCommands, certificateCommands, ClockPort.system());
        this.loadSuggestedBrackets = new LoadSuggestedTaxBracketsUseCase(taxFiles, setTaxBrackets);
        this.taxReport = new GetTaxReportUseCase(taxParameters,
                new EvaluateFilingObligationUseCase(statementQueries, analyticsQueries, taxEntryQueries, taxFiles),
                new GetEquityReportUseCase(statementQueries, taxEntryQueries, taxFiles),
                new GetTaxIncomeReportUseCase(statementQueries, analyticsQueries, taxEntryQueries, taxFiles),
                new GetTaxSimulationUseCase(statementQueries, analyticsQueries, taxEntryQueries, taxFiles),
                new ListTaxEntriesUseCase(taxEntryQueries),
                new GetPayrollCrossChecksUseCase(certificateQueries, analyticsQueries));
        this.auditReport = new GetAuditReportUseCase(systemKernel.service(AuditQueryPort.class), statementQueries,
                movementQueries);
        log.log(System.Logger.Level.INFO, "Wiring done");
    }

    /** The parsers that come with the application. */
    public static StatementParserRegistry parserRegistry() {
        PluginKernel kernel = SystemKernel.startOnly("parsers-nu");
        return new StatementParserRegistry(() -> bundledParsers(kernel));
    }

    /** Parsers not yet moved to system plugins, then the ones the running system plugins contributed. */
    private static List<StatementParser> bundledParsers(PluginKernel kernel) {
        List<StatementParser> all = new ArrayList<>(List.of(new BancolombiaSavingsParser(), new BancolombiaCardParser(),
                new BancolombiaLegacyCardParser(), new BancolombiaFundParser(), new AcciValUnifiedParser()));
        all.addAll(kernel.service(StatementParserCatalog.class).parsers());
        return all;
    }

    public ImportStatementsServicePort importStatements() {
        return importStatements;
    }

    public GetCoverageReportServicePort coverage() {
        return coverage;
    }

    public ListYearsServicePort listYears() {
        return listYears;
    }

    public GetYearOverviewServicePort yearOverview() {
        return yearOverview;
    }

    public QueryMovementsServicePort queryMovements() {
        return queryMovements;
    }

    public GetBalanceHistoryServicePort balanceHistory() {
        return balanceHistory;
    }

    public UpdateAccountAliasServicePort updateAccountAlias() {
        return updateAccountAlias;
    }

    public LinkPreviousAccountServicePort linkPreviousAccount() {
        return linkPreviousAccount;
    }

    public DetectInternalTransfersServicePort detectInternalTransfers() {
        return detectInternalTransfers;
    }

    public ListInternalTransfersServicePort listInternalTransfers() {
        return listInternalTransfers;
    }

    public RemoveInternalTransferServicePort removeInternalTransfer() {
        return removeInternalTransfer;
    }

    public ListAllMovementsServicePort listAllMovements() {
        return listAllMovements;
    }

    /** Tells plugins the application started. */
    public void announceStarted() {
        events.publish(new io.github.gerarc.arqueo.domain.shared.model.AppLifecycleEvent(false));
    }

    /** Tells plugins the application is about to close; they are stopped right after. */
    public void announceClosing() {
        events.publish(new io.github.gerarc.arqueo.domain.shared.model.AppLifecycleEvent(true));
        systemKernel.close();
    }

    /** The file formats of the running plugins, for the save dialog. */
    public List<io.github.gerarc.arqueo.pluginapi.domain.export.model.ExporterContribution> pluginExporters() {
        return pluginExporters.exporters();
    }

    /** The file formats of the running plugins that import statements. */
    public List<io.github.gerarc.arqueo.domain.importing.model.ImporterInfo> pluginImporters() {
        return pluginImporters.importers().stream().map(importer -> new io.github.gerarc.arqueo.domain.importing.model.ImporterInfo(
                importer.id(), importer.label(), importer.extension())).toList();
    }

    public io.github.gerarc.arqueo.domain.importing.api.ImportFileServicePort importFile() {
        return importFile;
    }

    /** The plugin writes to a stream Arqueo opens; it never sees the path. A failure leaves no half-written file. */
    private static void writeWithPlugin(
            io.github.gerarc.arqueo.pluginapi.domain.export.model.ExporterContribution exporter, Path target,
            io.github.gerarc.arqueo.domain.export.model.TabularExport table) {
        try (java.io.OutputStream out = java.nio.file.Files.newOutputStream(target)) {
            exporter.writer().write(table.headers(), table.rows(), out);
        } catch (java.io.IOException | RuntimeException e) {
            throw new io.github.gerarc.arqueo.domain.export.exception.ExportException(
                    io.github.gerarc.arqueo.domain.export.utils.constants.ExportExceptionConstants.WRITE_FAILED, e);
        }
    }

    public ExportTableServicePort exportTable() {
        return exportTable;
    }

    public GetTaxReportServicePort taxReport() {
        return taxReport;
    }

    public GetTaxParametersServicePort taxParameters() {
        return taxParameters;
    }

    public SetTaxParameterServicePort setTaxParameter() {
        return setTaxParameter;
    }

    public AddTaxEntryServicePort addTaxEntry() {
        return addTaxEntry;
    }

    public RemoveTaxEntryServicePort removeTaxEntry() {
        return removeTaxEntry;
    }

    public UpdateTaxEntryServicePort updateTaxEntry() {
        return updateTaxEntry;
    }

    public SetTaxBracketsServicePort setTaxBrackets() {
        return setTaxBrackets;
    }

    public SetTrmServicePort setTrm() {
        return setTrm;
    }

    public ImportIncomeCertificateServicePort importIncomeCertificate() {
        return importIncomeCertificate;
    }

    public LoadSuggestedTaxBracketsServicePort loadSuggestedBrackets() {
        return loadSuggestedBrackets;
    }

    /** The folder external parser plugins are read from; empty when external plugins are off. */
    public Optional<Path> pluginDirectory() {
        return pluginDirectory;
    }

    public ListPluginsServicePort listPlugins() {
        return listPlugins;
    }

    /** Hands each handler the contributions of its kind, then tells the listeners (the window). */
    private synchronized void pluginsChanged() {
        List<Contribution> contributions = pluginHost.contributions();
        for (ContributionHandler handler : contributionHandlers) {
            handler.apply(contributions.stream().filter(contribution -> contribution.kind().equals(handler.kind()))
                    .toList());
        }
        pluginListeners.forEach(Runnable::run);
    }

    /** Where the notices plugins ask to show go; the sink is called on the plugin's thread. */
    public void onPluginNotice(java.util.function.Consumer<io.github.gerarc.arqueo.domain.plugin.model.PluginNotice> sink) {
        pluginHost.onNotice(sink);
    }

    /** Runs after plugins started or stopped, on the thread that changed them; the window updates from it. */
    public void addPluginListener(Runnable listener) {
        pluginListeners.add(java.util.Objects.requireNonNull(listener, "listener"));
    }

    /** Reverts the changes one plugin made through the data layer. */
    public UndoActorChangesServicePort undoActorChanges() {
        return undoActorChanges;
    }

    /** What one plugin changed through the data layer. */
    public ListChangesServicePort listChanges() {
        return listChanges;
    }

    /** The views the running plugins contribute; the window lists them after its own. */
    public List<ViewContribution> pluginViews() {
        return pluginViews.views();
    }

    /** The widgets the running plugins contribute (shown in "My panel"). */
    public List<io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget> pluginWidgets() {
        return pluginWidgets.widgets();
    }

    /** Answers the queries of the widgets of Arqueo itself. */
    public java.util.function.Function<io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery,
            io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows> panelData() {
        return panelData;
    }

    /** The currency the widgets of Arqueo itself show: the preferred one when an account has it, else the first. */
    public java.util.Currency panelCurrency() {
        java.util.Set<java.util.Currency> all = panelCurrencies.get();
        return all.stream().filter(currency -> currency.getCurrencyCode().equals(
                io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.PREFERRED_CURRENCY))
                .findFirst().orElseGet(() -> all.stream()
                        .min(java.util.Comparator.comparing(java.util.Currency::getCurrencyCode))
                        .orElse(java.util.Currency.getInstance(
                                io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.PREFERRED_CURRENCY)));
    }

    /** The settings sections the running plugins contribute. */
    public List<io.github.gerarc.arqueo.pluginapi.domain.settings.model.BoundSettings> pluginSettingsSections() {
        return pluginSettings.sections();
    }

    /** The status items the running plugins contribute. */
    public List<io.github.gerarc.arqueo.pluginapi.domain.status.model.BoundStatusItem> pluginStatusItems() {
        return pluginStatus.items();
    }

    /** The themes the running plugins contribute; the window registers them with the theme manager. */
    public List<ThemeContribution> pluginThemes() {
        return pluginThemes.themes();
    }

    /** What the plugin actions do now, by action id (a live view: it follows plugins that start or stop). */
    public Map<String, Runnable> pluginActionHandlers() {
        return pluginActions.handlers();
    }

    public RescanPluginsServicePort rescanPlugins() {
        return rescanPlugins;
    }

    /** The actions the window offers a shortcut for; the window fills it when it starts. */
    public KeybindingRegistry keybindingRegistry() {
        return keybindingRegistry;
    }

    public ListKeybindingsServicePort listKeybindings() {
        return listKeybindings;
    }

    public SetKeybindingServicePort setKeybinding() {
        return setKeybinding;
    }

    public ResetKeybindingsServicePort resetKeybindings() {
        return resetKeybindings;
    }

    public SetPluginApprovalServicePort setPluginApproval() {
        return setPluginApproval;
    }

    /** The folder with the per-year tax parameter files, for the user to edit what the window cannot. */
    public Path taxDirectory() {
        return taxDirectory;
    }

    public GetMovementDetailServicePort movementDetail() {
        return movementDetail;
    }

    public GetRecurringReportServicePort recurringReport() {
        return recurringReport;
    }

    public GetBehaviourReportServicePort behaviourReport() {
        return behaviourReport;
    }

    public GetFinancialProfileServicePort financialProfile() {
        return financialProfile;
    }

    public GetPeriodComparisonServicePort periodComparison() {
        return periodComparison;
    }

    public GetFlowDiagramServicePort flowDiagram() {
        return flowDiagram;
    }

    public ListBudgetProgressServicePort budgetProgress() {
        return budgetProgress;
    }

    public ListPendingWritesServicePort listPendingWrites() {
        return listPendingWrites;
    }

    public ConfirmPendingWriteServicePort confirmPendingWrite() {
        return confirmPendingWrite;
    }

    public io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.BulkWritePreference bulkWritePreference() {
        return bulkWritePreference;
    }

    /** Registers what runs when a batch of plugin writes starts or stops waiting for the user (on any thread). */
    public void onPendingWritesChange(Runnable listener) {
        pendingWrites.onChange(listener);
    }

    public io.github.gerarc.arqueo.domain.plugin.api.NotifyViewOpenedServicePort notifyViewOpened() {
        return notifyViewOpened;
    }

    public SaveBudgetServicePort saveBudget() {
        return saveBudget;
    }

    public DeleteBudgetServicePort deleteBudget() {
        return deleteBudget;
    }

    public GetAuditReportServicePort auditReport() {
        return auditReport;
    }

    public GetSummaryReportServicePort summaryReport() {
        return summaryReport;
    }

    public ApplyClassificationRulesServicePort applyClassificationRules() {
        return applyClassificationRules;
    }

    public ClassifyMovementServicePort classifyMovement() {
        return classifyMovement;
    }

    public CreateCategoryServicePort createCategory() {
        return createCategory;
    }

    public CreateClassificationRuleServicePort createClassificationRule() {
        return createClassificationRule;
    }

    public DeleteClassificationRuleServicePort deleteClassificationRule() {
        return deleteClassificationRule;
    }

    public GetClassificationSummaryServicePort getClassificationSummary() {
        return getClassificationSummary;
    }

    public ListCategoriesServicePort listCategories() {
        return listCategories;
    }

    public ListClassificationRulesServicePort listClassificationRules() {
        return listClassificationRules;
    }

    public ListUnclassifiedMovementsServicePort listUnclassifiedMovements() {
        return listUnclassifiedMovements;
    }

    public ReorderClassificationRulesServicePort reorderClassificationRules() {
        return reorderClassificationRules;
    }

    public SeedDefaultClassificationServicePort seedDefaultClassification() {
        return seedDefaultClassification;
    }

    public UpdateClassificationRuleServicePort updateClassificationRule() {
        return updateClassificationRule;
    }
}
