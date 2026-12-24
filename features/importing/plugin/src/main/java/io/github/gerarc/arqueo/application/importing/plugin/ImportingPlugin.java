package io.github.gerarc.arqueo.application.importing.plugin;

import io.github.gerarc.arqueo.application.importing.service.StatementParserRegistry;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultStatementParserRegistry;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultProtectedPdfOpener;
import io.github.gerarc.arqueo.application.importing.service.ProtectedPdfOpener;
import io.github.gerarc.arqueo.application.importing.service.DocumentReader;
import io.github.gerarc.arqueo.application.importing.service.FailureRecorder;
import io.github.gerarc.arqueo.application.importing.service.ImportLog;
import io.github.gerarc.arqueo.application.importing.service.ImportNotifier;
import io.github.gerarc.arqueo.application.importing.service.StatementStorage;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultDocumentReader;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultFailureRecorder;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultImportNotifier;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultStatementStorage;
import io.github.gerarc.arqueo.application.importing.service.impl.SystemImportLog;
import io.github.gerarc.arqueo.application.importing.usecase.ImportFileUseCase;
import io.github.gerarc.arqueo.application.importing.usecase.ImportStatementsUseCase;
import io.github.gerarc.arqueo.domain.importing.api.ImportFileServicePort;
import io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort;
import io.github.gerarc.arqueo.domain.importing.spi.StatementParserSource;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** System plugin "importing": builds the use cases of the feature and offers them as services. */
public final class ImportingPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("importing", "1", "Importing");
    }

    @Override
    public void configure(Registry registry) {
        registry.bind(StatementParserRegistry.class)
                .from(StatementParserSource.class, source -> new DefaultStatementParserRegistry(source::parsers));
        registry.bind(StatementStorage.class)
                .with(DefaultStatementStorage.class);
        registry.bind(FailureRecorder.class)
                .with(DefaultFailureRecorder.class);
        registry.bind(ProtectedPdfOpener.class)
                .with(DefaultProtectedPdfOpener.class);
        registry.bind(DocumentReader.class)
                .with(DefaultDocumentReader.class);
        registry.bind(ImportNotifier.class)
                .with(DefaultImportNotifier.class);
        registry.bind(ImportLog.class)
                .with(SystemImportLog.class);
        registry.provide(ImportStatementsServicePort.class)
                .with(ImportStatementsUseCase.class);
        registry.provide(ImportFileServicePort.class)
                .with(ImportFileUseCase.class);
    }
}
