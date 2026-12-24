package io.github.gerarc.arqueo.application.importing.plugin;

import io.github.gerarc.arqueo.application.importing.service.FailureRecorder;
import io.github.gerarc.arqueo.application.importing.service.StatementStorage;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultDocumentReader;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultFailureRecorder;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultImportNotifier;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultStatementStorage;
import io.github.gerarc.arqueo.application.importing.service.impl.SystemImportLog;
import io.github.gerarc.arqueo.application.importing.usecase.ImportFileUseCase;
import io.github.gerarc.arqueo.application.importing.usecase.ImportStatementsUseCase;
import io.github.gerarc.arqueo.application.importing.utils.StatementParserRegistry;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.domain.importing.api.ImportFileServicePort;
import io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentFileSource;
import io.github.gerarc.arqueo.domain.importing.spi.StatementImporterSource;
import io.github.gerarc.arqueo.domain.importing.spi.StatementParserSource;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** System plugin "importing": builds the use cases of the feature and offers them as services. */
public final class ImportingPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("importing", "1", "Importing").requiring("classification", "events", "pdf", "persistence", "transfer");
    }

    @Override
    public void start(PluginContext context) {
        DocumentFileSource documentFileSource = context.service(DocumentFileSource.class);
        PdfTextExtractor pdfTextExtractor = context.service(PdfTextExtractor.class);
        PdfPasswordProvider pdfPasswordProvider = context.service(PdfPasswordProvider.class);
        StatementParserSource statementParserSource = context.service(StatementParserSource.class);
        DocumentCommandPort documentCommandPort = context.service(DocumentCommandPort.class);
        ClockPort clockPort = context.service(ClockPort.class);
        DetectInternalTransfersServicePort detectInternalTransfersServicePort = context.service(DetectInternalTransfersServicePort.class);
        ApplyClassificationRulesServicePort applyClassificationRulesServicePort = context.service(ApplyClassificationRulesServicePort.class);
        EventPublisherPort eventPublisherPort = context.service(EventPublisherPort.class);
        StatementParserRegistry registry = new StatementParserRegistry(statementParserSource::parsers);
        StatementStorage storage = new DefaultStatementStorage(documentCommandPort, clockPort);
        FailureRecorder failures = new DefaultFailureRecorder(documentCommandPort, clockPort);
        ImportStatementsServicePort importStatementsServicePort = new ImportStatementsUseCase(documentFileSource,
                documentCommandPort, registry,
                new DefaultDocumentReader(pdfTextExtractor, pdfPasswordProvider, registry, failures), storage, failures,
                new DefaultImportNotifier(detectInternalTransfersServicePort, applyClassificationRulesServicePort,
                        eventPublisherPort),
                new SystemImportLog());
        context.provide(ImportStatementsServicePort.class, importStatementsServicePort);
        StatementImporterSource statementImporterSource = context.service(StatementImporterSource.class);
        ImportFileServicePort importFileServicePort = new ImportFileUseCase(statementImporterSource::importers, documentCommandPort, storage, failures, detectInternalTransfersServicePort, applyClassificationRulesServicePort, eventPublisherPort);
        context.provide(ImportFileServicePort.class, importFileServicePort);
    }
}
