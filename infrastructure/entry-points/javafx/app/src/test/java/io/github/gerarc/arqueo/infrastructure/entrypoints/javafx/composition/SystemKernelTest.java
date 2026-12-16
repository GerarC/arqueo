package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition;

import io.github.gerarc.arqueo.domain.shared.model.StorageLocation;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParserCatalog;
import io.github.gerarc.arqueo.application.shared.usecase.PluginKernel;
import io.github.gerarc.arqueo.domain.shared.model.PluginState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** The bundled plugins are found on the class path, start in order and connect through the extension points. */
class SystemKernelTest {

    /** The kernel with stand-ins for the objects only the running program can build. */
    private static PluginKernel startKernel() {
        return SystemKernel.start(new StorageLocation(java.nio.file.Path.of("build", "tmp", "system-kernel-test", "arqueo.db")),
                host -> {
                    host.provideHostService(io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider.class,
                            io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider.none());
                    host.provideHostService(io.github.gerarc.arqueo.application.keybinding.utils.KeybindingRegistry.class,
                            new io.github.gerarc.arqueo.application.keybinding.utils.KeybindingRegistry());
                    host.provideHostService(io.github.gerarc.arqueo.application.data.utils.PendingWrites.class,
                            new io.github.gerarc.arqueo.application.data.utils.PendingWrites());
                    host.provideHostService(io.github.gerarc.arqueo.domain.data.spi.BulkWriteThresholdPort.class, () -> 50);
                    host.provideHostService(io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort.class, (target, table) -> { });
                    host.provideHostService(io.github.gerarc.arqueo.domain.importing.spi.StatementParserSource.class, List::of);
                    host.provideHostService(io.github.gerarc.arqueo.domain.importing.spi.StatementImporterSource.class, List::of);
                });
    }

    @Test
    void theSystemPluginsStartAndTheNuParsersReachTheStatementsCatalog() {
        try (PluginKernel kernel = startKernel()) {
            assertThat(kernel.statuses()).isNotEmpty().allSatisfy(s -> assertThat(s.state()).isEqualTo(PluginState.RUNNING));
            assertThat(kernel.service(StatementParserCatalog.class).parsers())
                    .extracting(StatementParser::id)
                    .anyMatch(id -> id.startsWith("nu"))
                    .hasSizeGreaterThanOrEqualTo(3);
        }
    }

    @Test
    void stoppingTheStatementsPluginTakesTheParserPluginsWithIt() {
        try (PluginKernel kernel = startKernel()) {
            assertThat(kernel.stop("statements")).extracting(s -> s.id()).containsExactlyInAnyOrder("parsers-nu", "parsers-bancolombia", "parsers-accival", "statements");
        }
    }
}
