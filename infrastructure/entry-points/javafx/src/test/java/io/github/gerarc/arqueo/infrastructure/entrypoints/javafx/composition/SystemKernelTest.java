package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition;

import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParserCatalog;
import io.github.gerarc.arqueo.kernel.plugin.PluginKernel;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginState;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** The bundled plugins are found on the class path, start in order and connect through the extension points. */
class SystemKernelTest {

    @Test
    void theSystemPluginsStartAndTheNuParsersReachTheStatementsCatalog() {
        try (PluginKernel kernel = SystemKernel.start()) {
            assertThat(kernel.statuses()).isNotEmpty().allSatisfy(s -> assertThat(s.state()).isEqualTo(PluginState.RUNNING));
            assertThat(kernel.service(StatementParserCatalog.class).parsers())
                    .extracting(StatementParser::id)
                    .anyMatch(id -> id.startsWith("nu"))
                    .hasSizeGreaterThanOrEqualTo(3);
        }
    }

    @Test
    void stoppingTheStatementsPluginTakesTheParserPluginsWithIt() {
        try (PluginKernel kernel = SystemKernel.start()) {
            assertThat(kernel.stop("statements")).extracting(s -> s.id()).containsExactly("parsers-nu", "statements");
        }
    }
}
