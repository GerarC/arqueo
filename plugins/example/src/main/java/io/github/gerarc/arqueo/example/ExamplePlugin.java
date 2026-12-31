package io.github.gerarc.arqueo.example;

import io.github.gerarc.arqueo.pluginapi.domain.account.api.ListAccountYearsServicePort;
import io.github.gerarc.arqueo.example.action.ExampleActions;
import io.github.gerarc.arqueo.example.parser.ExampleCardParser;
import io.github.gerarc.arqueo.example.parser.ExampleStatementParser;
import io.github.gerarc.arqueo.example.theme.ExampleThemes;
import io.github.gerarc.arqueo.example.view.ExampleViews;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParserContribution;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingField;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingType;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingsContribution;
import io.github.gerarc.arqueo.pluginapi.domain.status.model.StatusItemContribution;
import io.github.gerarc.arqueo.pluginapi.domain.status.model.StatusTone;

import java.util.List;

import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.SETTINGS_ID;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.SETTINGS_TITLE;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.SETTING_GREETING;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.SETTING_GREETING_DEFAULT;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.SETTING_GREETING_LABEL;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.STATUS_ID;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.STATUS_LABEL;

/**
 * The entry point: one class that contributes one of everything. A real plugin usually does just one of these; they are
 * independent, so keep only what you need.
 */
public final class ExamplePlugin implements ArqueoPlugin {

    @Override
    public void register(PluginContext context) {
        context.contribute(new ParserContribution(new ExampleStatementParser()));
        context.contribute(new ParserContribution(new ExampleCardParser()));
        context.contribute(ExampleThemes.dusk());
        context.contribute(ExampleActions.about());
        // The manifest declares READ_ACCOUNTS, so this port is handed over; without the permission it would throw.
        context.contribute(ExampleViews.overview(context.port(ListAccountYearsServicePort.class)));
        // A settings section is data: Arqueo draws it in Settings and keeps the values in the plugin's own settings, where
        // context.settings().get(SETTING_GREETING) reads them. A status item is a short badge beside the health pill.
        context.contribute(new SettingsContribution(SETTINGS_ID, SETTINGS_TITLE, List.of(
                new SettingField(SETTING_GREETING, SETTING_GREETING_LABEL, SettingType.TEXT, SETTING_GREETING_DEFAULT,
                        List.of()))));
        context.contribute(StatusItemContribution.of(STATUS_ID, STATUS_LABEL, StatusTone.NEUTRAL));
    }
}
