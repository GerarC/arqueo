package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.application.extraction.usecase.OpenProtectedDocumentUseCase;
import io.github.gerarc.arqueo.application.statement.usecase.FindStatementParserUseCase;
import io.github.gerarc.arqueo.application.statement.usecase.ParseStatementUseCase;
import io.github.gerarc.arqueo.application.statement.usecase.GetParserRevisionUseCase;
import io.github.gerarc.arqueo.domain.importing.spi.StatementImporterSource;
import io.github.gerarc.arqueo.application.statement.service.StatementParserRegistry;
import io.github.gerarc.arqueo.application.importing.service.FailureRecorder;
import io.github.gerarc.arqueo.application.importing.service.StatementStorage;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultDocumentReader;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultFailureRecorder;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultImportNotifier;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultStatementStorage;
import io.github.gerarc.arqueo.application.importing.service.impl.SystemImportLog;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ApplyResult;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentFileSource;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;

import java.util.List;

/** Builds the use cases with the real services, as the plugin does, over the fake ports of the tests. */
final class ImportUseCases {

    private ImportUseCases() {
    }

    static ImportStatementsUseCase statements(DocumentFileSource files, PdfTextExtractor extractor,
            PdfPasswordProvider passwords, StatementParserRegistry registry, DocumentCommandPort documents,
            ClockPort clock, DetectInternalTransfersServicePort transfers) {
        return statements(files, extractor, passwords, registry, documents, clock, transfers,
                () -> new ApplyResult(0, 0, 0), EventPublisherPort.none());
    }

    static ImportStatementsUseCase statements(DocumentFileSource files, PdfTextExtractor extractor,
            PdfPasswordProvider passwords, StatementParserRegistry registry, DocumentCommandPort documents,
            ClockPort clock, DetectInternalTransfersServicePort transfers,
            ApplyClassificationRulesServicePort classification, EventPublisherPort events) {
        StatementStorage storage = new DefaultStatementStorage(documents, clock);
        FailureRecorder failures = new DefaultFailureRecorder(documents, clock);
        return new ImportStatementsUseCase(files, documents, new GetParserRevisionUseCase(registry),
                new DefaultDocumentReader(new OpenProtectedDocumentUseCase(extractor, passwords),
                        new FindStatementParserUseCase(registry), new ParseStatementUseCase(registry), failures), storage, failures,
                new DefaultImportNotifier(transfers, classification, events), new SystemImportLog());
    }

    static ImportFileUseCase file(StatementImporterSource importers, DocumentCommandPort documents,
            ClockPort clock, DetectInternalTransfersServicePort transfers,
            ApplyClassificationRulesServicePort classification, EventPublisherPort events) {
        return new ImportFileUseCase(importers, documents, new DefaultStatementStorage(documents, clock),
                new DefaultFailureRecorder(documents, clock), transfers, classification, events);
    }
}
