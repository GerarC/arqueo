package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget;
import io.github.gerarc.arqueo.application.data.usecase.QueryEntitiesUseCase;
import io.github.gerarc.arqueo.application.data.utils.EntitySource;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller.QueryDataController;
import io.github.gerarc.arqueo.application.data.usecase.DescribeEntitiesUseCase;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.KpiSpec;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.TableSpec;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.DEFAULT_SHOWN;
import static org.assertj.core.api.Assertions.assertThat;

class PanelWidgetsTest {

    @Test
    void theWidgetsOfArqueoHaveDistinctIdsAndTheDefaultOnesAreAmongThem() {
        List<BoundWidget> widgets = PanelWidgets.builtIn(new Messages(SupportedLanguage.ENGLISH),
                Currency.getInstance("COP"), LocalDate.of(2026, 3, 15), query -> null);

        assertThat(widgets).extracting(BoundWidget::id).doesNotHaveDuplicates().containsAll(DEFAULT_SHOWN);
        assertThat(widgets).allSatisfy(widget -> assertThat(widget.widget().title()).isNotBlank());
    }

    private static EntitySource source(EntityDescriptor descriptor, List<Map<String, Object>> rows) {
        return new EntitySource() {
            @Override
            public EntityDescriptor descriptor() {
                return descriptor;
            }

            @Override
            public List<Map<String, Object>> rows() {
                return rows;
            }
        };
    }

    @Test
    void everyQueryOfTheWidgetsRunsAgainstTheCatalogAndAnswersWhatItAsks() {
        LocalDate today = LocalDate.of(2026, 3, 15);
        var summary = source(new EntityDescriptor("summary", List.of(FieldDescriptor.of("month", FieldType.DATE),
                FieldDescriptor.of("currency", FieldType.TEXT), FieldDescriptor.amount("income", "currency"),
                FieldDescriptor.amount("expense", "currency"), FieldDescriptor.amount("net", "currency"))),
                List.of(Map.of("month", LocalDate.of(2025, 1, 1), "currency", "COP", "income", BigDecimal.TEN,
                                "expense", BigDecimal.ONE, "net", BigDecimal.valueOf(9)),
                        Map.of("month", LocalDate.of(2026, 2, 1), "currency", "COP", "income", BigDecimal.TEN,
                                "expense", BigDecimal.ONE, "net", BigDecimal.valueOf(9)),
                        Map.of("month", LocalDate.of(2026, 3, 1), "currency", "COP", "income", BigDecimal.TEN,
                                "expense", BigDecimal.ONE, "net", BigDecimal.valueOf(9)),
                        Map.of("month", LocalDate.of(2026, 3, 1), "currency", "USD", "income", BigDecimal.TEN,
                                "expense", BigDecimal.ONE, "net", BigDecimal.valueOf(9))));
        var budget = source(new EntityDescriptor("budget", List.of(FieldDescriptor.of("month", FieldType.DATE),
                FieldDescriptor.of("currency", FieldType.TEXT), FieldDescriptor.of("status", FieldType.ENUM))),
                List.of(Map.of("month", LocalDate.of(2026, 3, 1), "currency", "COP", "status", "EXCEEDED"),
                        Map.of("month", LocalDate.of(2026, 3, 1), "currency", "COP", "status", "OK"),
                        Map.of("month", LocalDate.of(2026, 2, 1), "currency", "COP", "status", "EXCEEDED")));
        var document = source(new EntityDescriptor("document", List.of(FieldDescriptor.of("id", FieldType.ID),
                FieldDescriptor.of("status", FieldType.ENUM))), List.of(Map.of("id", "1", "status", "FAILED")));
        var coverage = source(new EntityDescriptor("coverage", List.of(FieldDescriptor.of("kind", FieldType.ENUM),
                FieldDescriptor.of("from", FieldType.DATE), FieldDescriptor.of("to", FieldType.DATE))),
                List.of(Map.of("kind", "SAVINGS", "from", LocalDate.of(2026, 1, 1), "to", LocalDate.of(2026, 2, 1))));
        var sources = List.of(summary, budget, document, coverage);
        java.util.function.Function<io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery,
                io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows> data = new QueryDataController(new DescribeEntitiesUseCase(sources), new QueryEntitiesUseCase(sources),
                io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.SCOPES)::query;

        List<BoundWidget> widgets = PanelWidgets.builtIn(new Messages(SupportedLanguage.ENGLISH),
                Currency.getInstance("COP"), today, data);

        Map<String, List<Map<String, Object>>> rows = widgets.stream().collect(java.util.stream.Collectors.toMap(BoundWidget::id, widget ->
                data.apply(widget.widget().spec() instanceof TableSpec table ? table.query()
                        : widget.widget().spec() instanceof KpiSpec kpi ? kpi.query()
                        : ((io.github.gerarc.arqueo.pluginapi.domain.widget.model.ChartSpec) widget.widget().spec()).query()).rows()));
        // The latest month in pesos only; the last twelve months from April of the year before; one exceeded this month.
        assertThat(rows.get("arqueo.balance")).singleElement().satisfies(row -> assertThat(row)
                .containsEntry("month", LocalDate.of(2026, 3, 1)));
        assertThat(rows.get("arqueo.flow")).extracting(row -> row.get("month"))
                .containsExactly(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 3, 1));
        assertThat(rows.get("arqueo.budgets")).singleElement().satisfies(row -> assertThat(row).containsEntry("n", 1L));
        assertThat(rows.get("arqueo.documents")).singleElement().satisfies(row -> assertThat(row).containsEntry("n", 1L));
        assertThat(rows.get("arqueo.coverage")).hasSize(1);
    }
}
