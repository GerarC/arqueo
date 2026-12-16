package io.github.gerarc.arqueo.plugintestkit;

import io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.KpiSpec;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.ValueFormat;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetContribution;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetSize;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FakePluginContextTest {

    private static final ArqueoPlugin PLUGIN = context -> {
        DataRows rows = context.port(QueryDataServicePort.class).query(DataQuery.all("movement"));
        context.provide("count", request -> Map.of("n", String.valueOf(rows.rows().size())));
        context.contribute(new WidgetContribution("w", context.text("title", rows.rows().size()), WidgetSize.SMALL,
                new KpiSpec(DataQuery.all("movement"), "n", "N", ValueFormat.NUMBER)));
    };

    @Test
    void thePluginSeesTheAnswersTheTestGaveAndItsContributionsAreRecorded() {
        FakePluginContext context = new FakePluginContext().withScopes("data:movement:read")
                .withText("title", "Rows: {0}")
                .onQuery(query -> new DataRows(List.of(Map.of("x", 1L), Map.of("x", 2L)), false));

        context.register(PLUGIN);

        assertThat(context.contributions(WidgetContribution.class)).singleElement()
                .satisfies(widget -> assertThat(widget.title()).isEqualTo("Rows: 2"));
        assertThat(context.provided().get("count").call(Map.of())).containsEntry("n", "2");
    }

    @Test
    void aPluginWithoutADataScopeIsRefusedTheDataPort() {
        assertThatThrownBy(() -> new FakePluginContext().register(PLUGIN)).isInstanceOf(PluginPermissionException.class);
    }
}
