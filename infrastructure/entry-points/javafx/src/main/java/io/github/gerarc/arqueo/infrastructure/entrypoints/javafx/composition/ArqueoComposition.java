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
import io.github.gerarc.arqueo.application.coverage.usecase.GetCoverageReportUseCase;
import io.github.gerarc.arqueo.application.coverage.usecase.GetYearOverviewUseCase;
import io.github.gerarc.arqueo.application.coverage.usecase.ListYearsUseCase;
import io.github.gerarc.arqueo.application.export.usecase.ExportTableUseCase;
import io.github.gerarc.arqueo.application.importing.usecase.ImportStatementsUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.GetBalanceHistoryUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.GetMovementDetailUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.ListAllMovementsUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.QueryMovementsUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.DeleteBudgetUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.GetFlowDiagramUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.GetPeriodComparisonUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.ListBudgetProgressUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.SaveBudgetUseCase;
import io.github.gerarc.arqueo.application.profile.usecase.GetFinancialProfileUseCase;
import io.github.gerarc.arqueo.application.statement.utils.StatementParserRegistry;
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
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter.AccountCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter.AccountQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.adapter.AnalyticsQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.adapter.AuditQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.adapter.IncomeCertificateCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.adapter.IncomeCertificateQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.*;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.adapter.BudgetCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.planning.adapter.BudgetQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.adapter.MovementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter.StatementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.adapter.TaxEntryCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.adapter.TaxEntryQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.adapter.TransferMatchCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.adapter.TransferMatchQueryAdapter;
import io.github.gerarc.arqueo.application.keybinding.usecase.ListKeybindingsUseCase;
import io.github.gerarc.arqueo.application.keybinding.usecase.ResetKeybindingsUseCase;
import io.github.gerarc.arqueo.application.keybinding.usecase.SetKeybindingUseCase;
import io.github.gerarc.arqueo.application.keybinding.utils.KeybindingRegistry;
import io.github.gerarc.arqueo.domain.keybinding.api.ListKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.ResetKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.SetKeybindingServicePort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.adapter.KeybindingCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.adapter.KeybindingQueryAdapter;
import io.github.gerarc.arqueo.application.plugin.usecase.ListPluginsUseCase;
import io.github.gerarc.arqueo.application.plugin.usecase.RescanPluginsUseCase;
import io.github.gerarc.arqueo.application.plugin.usecase.SetPluginApprovalUseCase;
import io.github.gerarc.arqueo.domain.plugin.api.ListPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.RescanPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.SetPluginApprovalServicePort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.adapter.PluginApprovalCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.adapter.PluginHostAdapter;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingAction;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.parser.adapter.PluginStatementParser;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.plugin.utils.PluginGateway;
import io.github.gerarc.arqueo.pluginapi.domain.action.model.ActionContribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.ViewMode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants;
import io.github.gerarc.arqueo.pluginapi.domain.theme.model.ThemeContribution;
import io.github.gerarc.arqueo.uikit.theme.ThemeManager;
import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParserContribution;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.BuiltInActions;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.parser.AcciValUnifiedParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaCardParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaLegacyCardParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaFundParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaSavingsParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.parser.Form220Parser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser.NuAccountParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser.NuCardParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.taxparameters.parameters.adapter.FileTaxParametersAdapter;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Locale;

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
    /** What the running plugins contribute; replaced as a whole every time a plugin starts or stops. */
    private final Map<String, Runnable> pluginActionHandlers = new java.util.concurrent.ConcurrentHashMap<>();
    private final List<String> pluginKeybindingIds = new java.util.ArrayList<>();
    private volatile List<ThemeContribution> pluginThemes = List.of();
    private volatile List<ViewContribution> pluginViews = List.of();
    private volatile List<StatementParser> pluginParsers = List.of();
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
        SqliteDatabase database = SqliteDatabase.open(databaseFile);
        DocumentCommandAdapter documentCommands = new DocumentCommandAdapter(database);
        DocumentQueryAdapter documentQueries = new DocumentQueryAdapter(database);
        StatementQueryAdapter statementQueries = new StatementQueryAdapter(database);
        MovementQueryAdapter movementQueries = new MovementQueryAdapter(database);
        AccountCommandAdapter accountCommands = new AccountCommandAdapter(database);
        AccountQueryAdapter accountQueries = new AccountQueryAdapter(database);
        TransferMatchCommandAdapter transferCommands = new TransferMatchCommandAdapter(database);
        TransferMatchQueryAdapter transferQueries = new TransferMatchQueryAdapter(database);

        CategoryQueryAdapter categoryQueries = new CategoryQueryAdapter(database);
        CategoryCommandAdapter categoryCommands = new CategoryCommandAdapter(database);
        ClassificationRuleQueryAdapter ruleQueries = new ClassificationRuleQueryAdapter(database);
        ClassificationRuleCommandAdapter ruleCommands = new ClassificationRuleCommandAdapter(database);
        MovementClassificationQueryAdapter classificationQueries = new MovementClassificationQueryAdapter(database);
        MovementClassificationCommandAdapter classificationCommands =
                new MovementClassificationCommandAdapter(database);

        this.applyClassificationRules = new ApplyClassificationRulesUseCase(ruleQueries, classificationQueries,
                classificationCommands, ClockPort.system());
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
                new DefaultClassificationCommandAdapter(database), applyClassificationRules, ClockPort.system());
        // The predefined categories and rules are inserted once, the first time this database is opened.
        seedDefaultClassification.seedDefaultClassification();
        this.detectInternalTransfers =
                new DetectInternalTransfersUseCase(transferCommands, transferQueries, ClockPort.system());
        this.pluginDirectory = externalPlugins
                ? Optional.of(databaseFile.toAbsolutePath().getParent().resolve("plugins")) : Optional.empty();
        // The read-only ports plugins may ask for; they only depend on query adapters, so they exist before the plugins load.
        this.listYears = new ListYearsUseCase(statementQueries, accountQueries);
        this.yearOverview = new GetYearOverviewUseCase(statementQueries, documentQueries, accountQueries);
        this.queryMovements = new QueryMovementsUseCase(movementQueries);
        AnalyticsQueryAdapter analyticsQueries = new AnalyticsQueryAdapter(database);
        this.summaryReport = new GetSummaryReportUseCase(analyticsQueries);
        this.pluginHost = new PluginHostAdapter(pluginDirectory);
        // What a plugin can reach is the contract's read ports, served by the plugin gateway from the use cases.
        new PluginGateway(queryMovements, listYears, yearOverview, summaryReport).ports().forEach(pluginHost::offer);
        List<StatementParser> builtInParsers = builtInParsers();
        // Each kind of contribution has its own handler; the parser one only feeds the parser registry.
        BuiltInActions.all().forEach(keybindingRegistry::register);
        // Every time a plugin starts or stops, what it contributes is taken again, then the window is told.
        pluginHost.addListener(this::pluginsChanged);
        pluginHost.load(Map.of(
                PluginApiConstants.KIND_PARSER,
                builtInParsers.stream().map(StatementParser::id).collect(java.util.stream.Collectors.toSet()),
                PluginApiConstants.KIND_ACTION,
                keybindingRegistry.actions().stream().map(KeybindingAction::id)
                        .collect(java.util.stream.Collectors.toSet()),
                PluginApiConstants.KIND_THEME,
                ThemeManager.instance().available().stream().map(ThemeVariant::id)
                        .collect(java.util.stream.Collectors.toSet()),
                PluginApiConstants.KIND_VIEW,
                ViewMode.builtIn().stream().map(mode -> mode.name().toLowerCase(java.util.Locale.ROOT))
                        .collect(java.util.stream.Collectors.toSet())));
        this.listPlugins = new ListPluginsUseCase(pluginHost);
        KeybindingQueryAdapter keybindingQueries = new KeybindingQueryAdapter(database);
        KeybindingCommandAdapter keybindingCommands = new KeybindingCommandAdapter(database);
        this.listKeybindings = new ListKeybindingsUseCase(keybindingRegistry, keybindingQueries);
        this.setKeybinding = new SetKeybindingUseCase(keybindingRegistry, keybindingQueries, keybindingCommands,
                ClockPort.system());
        this.resetKeybindings = new ResetKeybindingsUseCase(keybindingCommands, ClockPort.system());
        this.setPluginApproval = new SetPluginApprovalUseCase(pluginHost,
                new PluginApprovalCommandAdapter(pluginDirectory), pluginHost);
        this.rescanPlugins = new RescanPluginsUseCase(pluginHost, pluginHost);
        this.importStatements = new ImportStatementsUseCase(
                new PdfFileSourceAdapter(),
                new PdfBoxTextExtractor(),
                passwords,
                new StatementParserRegistry(() -> {
                    List<StatementParser> parsers = new java.util.ArrayList<>(builtInParsers);
                    parsers.addAll(pluginParsers);
                    return parsers;
                }),
                documentCommands,
                ClockPort.system(),
                detectInternalTransfers,
                applyClassificationRules);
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
        BudgetQueryAdapter budgetQueries = new BudgetQueryAdapter(database);
        BudgetCommandAdapter budgetCommands = new BudgetCommandAdapter(database);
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
            if (target.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
                xlsx.write(target, table);
            } else {
                csv.write(target, table);
            }
        });

        this.taxDirectory = databaseFile.toAbsolutePath().getParent().resolve("tax");
        FileTaxParametersAdapter taxFiles = new FileTaxParametersAdapter(taxDirectory);
        TaxEntryQueryAdapter taxEntryQueries = new TaxEntryQueryAdapter(database);
        TaxEntryCommandAdapter taxEntryCommands = new TaxEntryCommandAdapter(database);
        IncomeCertificateQueryAdapter certificateQueries = new IncomeCertificateQueryAdapter(database);
        IncomeCertificateCommandAdapter certificateCommands = new IncomeCertificateCommandAdapter(database);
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
        this.auditReport = new GetAuditReportUseCase(new AuditQueryAdapter(database), statementQueries,
                movementQueries);
        log.log(System.Logger.Level.INFO, "Wiring done");
    }

    /** The parsers that come with the application. */
    public static StatementParserRegistry parserRegistry() {
        return new StatementParserRegistry(builtInParsers());
    }

    private static List<StatementParser> builtInParsers() {
        return List.of(new BancolombiaSavingsParser(), new NuAccountParser(), NuAccountParser.legacy(),
                new NuCardParser(), new BancolombiaCardParser(), new BancolombiaLegacyCardParser(), new BancolombiaFundParser(),
                new AcciValUnifiedParser());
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

    /** Takes again what the running plugins contribute, then tells the listeners (the window). */
    private synchronized void pluginsChanged() {
        List<Contribution> contributions = pluginHost.contributions();
        pluginViews = contributions.stream().filter(ViewContribution.class::isInstance)
                .map(ViewContribution.class::cast).toList();
        pluginThemes = contributions.stream().filter(ThemeContribution.class::isInstance)
                .map(ThemeContribution.class::cast).toList();
        pluginParsers = contributions.stream().filter(ParserContribution.class::isInstance)
                .map(contribution -> (StatementParser) new PluginStatementParser(
                        ((ParserContribution) contribution).parser()))
                .toList();
        registerPluginActions(contributions);
        pluginListeners.forEach(Runnable::run);
    }

    /**
     * Registers the actions plugins contribute, after removing the ones registered before. A default shortcut another
     * action already has is dropped, so a plugin never takes a key from the application or from another plugin. Every
     * plugin view can also be opened with a shortcut the user binds; the window gives that action its handler.
     */
    private void registerPluginActions(List<Contribution> contributions) {
        pluginKeybindingIds.forEach(keybindingRegistry::unregister);
        pluginKeybindingIds.clear();
        pluginActionHandlers.clear();
        contributions.stream().filter(ActionContribution.class::isInstance)
                .map(ActionContribution.class::cast).forEach(action -> {
                    // The shortcut text was validated when the plugin loaded.
                    Optional<Shortcut> wanted = action.defaultShortcut().map(Shortcut::parse);
                    boolean taken = wanted.isPresent() && keybindingRegistry.actions().stream()
                            .anyMatch(other -> other.defaultShortcut().equals(wanted));
                    keybindingRegistry.register(new KeybindingAction(action.id(), Optional.of(action.title()),
                            taken ? Optional.empty() : wanted));
                    pluginKeybindingIds.add(action.id());
                    pluginActionHandlers.put(action.id(), action.handler());
                });
        pluginViews.forEach(view -> {
            String id = KeybindingConstants.PLUGIN_VIEW_ACTION_PREFIX + view.id();
            keybindingRegistry.register(new KeybindingAction(id, Optional.of(view.title()), Optional.empty()));
            pluginKeybindingIds.add(id);
        });
    }

    /** Runs after plugins started or stopped, on the thread that changed them; the window updates from it. */
    public void addPluginListener(Runnable listener) {
        pluginListeners.add(java.util.Objects.requireNonNull(listener, "listener"));
    }

    /** The views the running plugins contribute; the window lists them after its own. */
    public List<ViewContribution> pluginViews() {
        return pluginViews;
    }

    /** The themes the running plugins contribute; the window registers them with the theme manager. */
    public List<ThemeContribution> pluginThemes() {
        return pluginThemes;
    }

    /** What the plugin actions do now, by action id (a live view: it follows plugins that start or stop). */
    public Map<String, Runnable> pluginActionHandlers() {
        return java.util.Collections.unmodifiableMap(pluginActionHandlers);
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
