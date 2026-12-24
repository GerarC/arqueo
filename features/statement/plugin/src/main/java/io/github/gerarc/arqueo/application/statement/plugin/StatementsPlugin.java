package io.github.gerarc.arqueo.application.statement.plugin;

import io.github.gerarc.arqueo.application.statement.usecase.ListStatementFormatsUseCase;
import io.github.gerarc.arqueo.domain.statement.api.ListStatementFormatsServicePort;
import io.github.gerarc.arqueo.application.statement.service.StatementParserRegistry;
import io.github.gerarc.arqueo.application.statement.service.impl.DefaultStatementParserRegistry;
import io.github.gerarc.arqueo.application.statement.usecase.FindStatementOverviewsUseCase;
import io.github.gerarc.arqueo.application.statement.usecase.FindStatementParserUseCase;
import io.github.gerarc.arqueo.application.statement.usecase.GetParserRevisionUseCase;
import io.github.gerarc.arqueo.application.statement.usecase.GetStatementsUseCase;
import io.github.gerarc.arqueo.application.statement.usecase.ParseStatementUseCase;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.domain.statement.api.FindStatementOverviewsServicePort;
import io.github.gerarc.arqueo.domain.statement.api.FindStatementParserServicePort;
import io.github.gerarc.arqueo.domain.statement.api.GetParserRevisionServicePort;
import io.github.gerarc.arqueo.domain.statement.api.GetStatementsServicePort;
import io.github.gerarc.arqueo.domain.statement.api.ParseStatementServicePort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParserSource;

/** System plugin "statements": builds the use cases of the feature and offers them as services. */
public final class StatementsPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("statements", "1", "Statements");
    }

    @Override
    public void configure(Registry registry) {
        registry.bind(StatementParserRegistry.class)
                .from(StatementParserSource.class, source -> new DefaultStatementParserRegistry(source::parsers));
        registry.provide(FindStatementOverviewsServicePort.class)
                .with(FindStatementOverviewsUseCase.class);
        registry.provide(GetStatementsServicePort.class)
                .with(GetStatementsUseCase.class);
        registry.provide(FindStatementParserServicePort.class)
                .with(FindStatementParserUseCase.class);
        registry.provide(ParseStatementServicePort.class)
                .with(ParseStatementUseCase.class);
        registry.provide(ListStatementFormatsServicePort.class)
                .with(ListStatementFormatsUseCase.class);
        registry.provide(GetParserRevisionServicePort.class)
                .with(GetParserRevisionUseCase.class);
    }
}
