package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition;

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
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.CategoryCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.CategoryQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.ClassificationRuleCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.ClassificationRuleQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.DefaultClassificationCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.MovementClassificationCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter.MovementClassificationQueryAdapter;
import io.github.gerarc.arqueo.application.account.usecase.LinkPreviousAccountUseCase;
import io.github.gerarc.arqueo.application.account.usecase.UpdateAccountAliasUseCase;
import io.github.gerarc.arqueo.application.analytics.usecase.GetBehaviourReportUseCase;
import io.github.gerarc.arqueo.application.profile.usecase.GetFinancialProfileUseCase;
import io.github.gerarc.arqueo.domain.profile.api.GetFinancialProfileServicePort;
import io.github.gerarc.arqueo.application.analytics.usecase.GetRecurringReportUseCase;
import io.github.gerarc.arqueo.application.export.usecase.ExportTableUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.GetMovementDetailUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.ListAllMovementsUseCase;
import io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort;
import io.github.gerarc.arqueo.domain.movement.api.ListAllMovementsServicePort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.adapter.CsvTableExportAdapter;
import io.github.gerarc.arqueo.domain.movement.api.GetMovementDetailServicePort;
import io.github.gerarc.arqueo.application.analytics.usecase.GetSummaryReportUseCase;
import io.github.gerarc.arqueo.domain.analytics.api.GetRecurringReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetBehaviourReportServicePort;
import io.github.gerarc.arqueo.application.audit.usecase.GetAuditReportUseCase;
import io.github.gerarc.arqueo.domain.audit.api.GetAuditReportServicePort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.adapter.AuditQueryAdapter;
import io.github.gerarc.arqueo.application.coverage.usecase.GetCoverageReportUseCase;
import io.github.gerarc.arqueo.application.coverage.usecase.GetYearOverviewUseCase;
import io.github.gerarc.arqueo.application.coverage.usecase.ListYearsUseCase;
import io.github.gerarc.arqueo.application.importing.usecase.ImportStatementsUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.GetBalanceHistoryUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.QueryMovementsUseCase;
import io.github.gerarc.arqueo.application.statement.utils.StatementParserRegistry;
import io.github.gerarc.arqueo.application.transfer.usecase.DetectInternalTransfersUseCase;
import io.github.gerarc.arqueo.application.transfer.usecase.ListInternalTransfersUseCase;
import io.github.gerarc.arqueo.application.transfer.usecase.RemoveInternalTransferUseCase;
import io.github.gerarc.arqueo.domain.account.api.LinkPreviousAccountServicePort;
import io.github.gerarc.arqueo.domain.account.api.UpdateAccountAliasServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetSummaryReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort;
import io.github.gerarc.arqueo.domain.movement.api.GetBalanceHistoryServicePort;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.api.ListInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.api.RemoveInternalTransferServicePort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter.PdfBoxTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.adapter.PdfFileSourceAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter.AccountCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter.AccountQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.adapter.AnalyticsQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.adapter.MovementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter.StatementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.adapter.TransferMatchCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.adapter.TransferMatchQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.parser.AcciValUnifiedParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaCardParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaFundParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaSavingsParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser.NuAccountParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.parser.Form220Parser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser.NuCardParser;
import io.github.gerarc.arqueo.application.certificate.usecase.GetPayrollCrossChecksUseCase;
import io.github.gerarc.arqueo.application.certificate.usecase.ImportIncomeCertificateUseCase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.adapter.IncomeCertificateCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.adapter.IncomeCertificateQueryAdapter;
import io.github.gerarc.arqueo.application.tax.usecase.AddTaxEntryUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.EvaluateFilingObligationUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetEquityReportUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetTaxIncomeReportUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetTaxParametersUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetTaxReportUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetTaxSimulationUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.ListTaxEntriesUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.LoadSuggestedTaxBracketsUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.RemoveTaxEntryUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.SetTaxBracketsUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.SetTaxParameterUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.SetTrmUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.UpdateTaxEntryUseCase;
import io.github.gerarc.arqueo.domain.certificate.api.ImportIncomeCertificateServicePort;
import io.github.gerarc.arqueo.domain.tax.api.AddTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxParametersServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.LoadSuggestedTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.api.RemoveTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxParameterServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTrmServicePort;
import io.github.gerarc.arqueo.domain.tax.api.UpdateTaxEntryServicePort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.adapter.XlsxTableExportAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.adapter.TaxEntryCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.adapter.TaxEntryQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.taxparameters.parameters.adapter.FileTaxParametersAdapter;
import java.nio.file.Path;
import java.util.List;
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
        this.importStatements = new ImportStatementsUseCase(
                new PdfFileSourceAdapter(),
                new PdfBoxTextExtractor(),
                passwords,
                parserRegistry(),
                documentCommands,
                ClockPort.system(),
                detectInternalTransfers,
                applyClassificationRules);
        this.coverage = new GetCoverageReportUseCase(statementQueries, documentQueries);
        this.listYears = new ListYearsUseCase(statementQueries, accountQueries);
        this.yearOverview = new GetYearOverviewUseCase(statementQueries, documentQueries, accountQueries);
        this.queryMovements = new QueryMovementsUseCase(movementQueries);
        this.balanceHistory = new GetBalanceHistoryUseCase(movementQueries, statementQueries);
        this.updateAccountAlias = new UpdateAccountAliasUseCase(accountCommands, accountQueries, ClockPort.system());
        this.linkPreviousAccount = new LinkPreviousAccountUseCase(accountCommands, accountQueries, ClockPort.system());
        this.listInternalTransfers = new ListInternalTransfersUseCase(transferQueries);
        this.removeInternalTransfer =
                new RemoveInternalTransferUseCase(transferCommands, transferQueries, ClockPort.system());
        AnalyticsQueryAdapter analyticsQueries = new AnalyticsQueryAdapter(database);
        this.summaryReport = new GetSummaryReportUseCase(analyticsQueries);
        this.behaviourReport = new GetBehaviourReportUseCase(analyticsQueries);
        this.financialProfile = new GetFinancialProfileUseCase(analyticsQueries, statementQueries);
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

    /** The statement strategies are listed here and nowhere else (ADR 0012). */
    public static StatementParserRegistry parserRegistry() {
        return new StatementParserRegistry(List.of(new BancolombiaSavingsParser(), new NuAccountParser(),
                new NuCardParser(), new BancolombiaCardParser(), new BancolombiaFundParser(),
                new AcciValUnifiedParser()));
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
