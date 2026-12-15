package io.github.gerarc.arqueo.plugins.budgetwatch;

import io.github.gerarc.arqueo.pluginapi.domain.planning.model.BudgetExceeded;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingsContribution;
import io.github.gerarc.arqueo.pluginapi.domain.status.model.StatusItemContribution;
import io.github.gerarc.arqueo.plugintestkit.FakePluginContext;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class BudgetWatchPluginTest {

    private static BudgetExceeded event() {
        return new BudgetExceeded("b1", "c1", "2031-03", "COP", new BigDecimal("120"), new BigDecimal("100"));
    }

    @Test
    void itContributesASettingsSectionAndAStatusItemAndTellsWhenABudgetIsExceeded() {
        FakePluginContext context = new FakePluginContext().withPermissions(PluginPermission.READ_REPORTS)
                .withScopes("data:budget:read");
        new BudgetWatchPlugin().register(context);

        assertThat(context.contributions(SettingsContribution.class)).hasSize(1);
        assertThat(context.contributions(StatusItemContribution.class)).singleElement()
                .satisfies(item -> assertThat(item.query()).isPresent());

        context.deliver(event());

        assertThat(context.notices()).singleElement().satisfies(notice -> assertThat(notice)
                .startsWith("WARNING:").contains("2031-03").contains("120").contains("100"));
    }

    @Test
    void theUserCanSilenceItOrMakeItQuieterFromSettings() {
        FakePluginContext silent = new FakePluginContext().withSetting("notify", "false");
        new BudgetWatchPlugin().register(silent);
        silent.deliver(event());
        assertThat(silent.notices()).isEmpty();

        FakePluginContext quiet = new FakePluginContext().withSetting("level", "INFO");
        new BudgetWatchPlugin().register(quiet);
        quiet.deliver(event());
        assertThat(quiet.notices()).singleElement().satisfies(notice -> assertThat(notice).startsWith("INFO:"));
    }
}
