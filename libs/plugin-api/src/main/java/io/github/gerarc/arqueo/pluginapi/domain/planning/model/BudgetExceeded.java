package io.github.gerarc.arqueo.pluginapi.domain.planning.model;

import io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;

import java.math.BigDecimal;

/**
 * A monthly budget went over its cap after an import, a rule run or a change of classification. Told once when it
 * crosses the cap, not again while it stays over. Subscribing needs {@link PluginPermission#READ_REPORTS}.
 *
 * @param budgetId   the budget
 * @param categoryId the category the budget limits
 * @param month      the month, as {@code 2031-03}
 * @param currency   the ISO currency code
 * @param spent      what was spent in the month
 * @param cap        the monthly cap
 */
@RequiresPermission(PluginPermission.READ_REPORTS)
public record BudgetExceeded(String budgetId, String categoryId, String month, String currency, BigDecimal spent,
        BigDecimal cap) implements ArqueoEvent {
}
