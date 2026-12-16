package io.github.gerarc.arqueo.plugins.budgetwatch;

import io.github.gerarc.arqueo.pluginapi.domain.data.model.AggregateKind;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.AggregateSpec;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.CompareFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.Operator;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.EventSubscription;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.NoticeLevel;
import io.github.gerarc.arqueo.pluginapi.domain.planning.model.BudgetExceeded;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingField;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingType;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingsContribution;
import io.github.gerarc.arqueo.pluginapi.domain.status.model.StatusItemContribution;
import io.github.gerarc.arqueo.pluginapi.domain.status.model.StatusTone;

import java.util.List;
import java.util.Optional;

import static io.github.gerarc.arqueo.plugins.budgetwatch.BudgetWatchConstants.SETTING_LEVEL;
import static io.github.gerarc.arqueo.plugins.budgetwatch.BudgetWatchConstants.SETTING_NOTIFY;

/**
 * Tells the user when a budget goes over its cap. It shows three things a plugin can do without any UI code:
 * <ul>
 *   <li>listen to an event ({@link BudgetExceeded}, which needs {@code READ_REPORTS}),</li>
 *   <li>describe a settings section Arqueo draws in Settings (the user chooses whether to be told, and how loudly),</li>
 *   <li>add a status item beside the health pill whose number comes from a query.</li>
 * </ul>
 */
public final class BudgetWatchPlugin implements ArqueoPlugin {

    @Override
    public void register(PluginContext context) {
        context.contribute(new SettingsContribution("budgetwatch.settings", "Budget watch", List.of(
                new SettingField(SETTING_NOTIFY, "Tell me when a budget is exceeded", SettingType.BOOLEAN, "true",
                        List.of()),
                new SettingField(SETTING_LEVEL, "How loud", SettingType.CHOICE, "WARNING", List.of("INFO", "WARNING")))));
        // The count is of this month's budgets (the entity is evaluated on the current month).
        DataQuery exceeded = new DataQuery("budget",
                Optional.of(new CompareFilter("status", Operator.EQ, "EXCEEDED")), List.of(), List.of(), List.of(
                        new AggregateSpec(AggregateKind.COUNT, Optional.empty(), "n")), List.of(), 0, 0);
        context.contribute(new StatusItemContribution("budgetwatch.status", "Budgets over:", StatusTone.WARNING,
                Optional.of(exceeded), "n"));
        context.contribute(new EventSubscription<>("budgetwatch.exceeded", BudgetExceeded.class,
                event -> told(context, event)));
    }

    /** Settings are read when the event arrives, so a change the user makes applies at once. */
    private static void told(PluginContext context, BudgetExceeded event) {
        if (!Boolean.parseBoolean(context.settings().get(SETTING_NOTIFY).orElse("true"))) {
            return;
        }
        NoticeLevel level = "INFO".equals(context.settings().get(SETTING_LEVEL).orElse("WARNING"))
                ? NoticeLevel.INFO : NoticeLevel.WARNING;
        context.notify("Budget over its cap in " + event.month() + ": spent " + event.spent().toPlainString() + " of "
                + event.cap().toPlainString() + " " + event.currency(), level);
    }
}
