package io.github.gerarc.arqueo.example;

import io.github.gerarc.arqueo.pluginapi.domain.account.api.ListAccountYearsServicePort;
import io.github.gerarc.arqueo.example.action.ExampleActions;
import io.github.gerarc.arqueo.example.parser.ExampleStatementParser;
import io.github.gerarc.arqueo.example.theme.ExampleThemes;
import io.github.gerarc.arqueo.example.view.ExampleViews;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParserContribution;

/**
 * The entry point: one class that contributes one of everything. A real plugin usually does just one of these; they are
 * independent, so keep only what you need.
 */
public final class ExamplePlugin implements ArqueoPlugin {

    @Override
    public void register(PluginContext context) {
        context.contribute(new ParserContribution(new ExampleStatementParser()));
        context.contribute(ExampleThemes.dusk());
        context.contribute(ExampleActions.about());
        // The manifest declares READ_ACCOUNTS, so this port is handed over; without the permission it would throw.
        context.contribute(ExampleViews.overview(context.port(ListAccountYearsServicePort.class)));
    }
}
