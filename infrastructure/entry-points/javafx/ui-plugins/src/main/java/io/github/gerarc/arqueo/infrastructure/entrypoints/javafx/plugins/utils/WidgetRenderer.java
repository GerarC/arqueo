package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils;

import io.github.gerarc.arqueo.uikit.component.atom.SectionTitle;
import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.CalendarSpec;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.ChartSpec;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.KpiSpec;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.TableSpec;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.ValueFormat;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetSize;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetSpec;
import io.github.gerarc.arqueo.uikit.component.molecule.Figure;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.WidgetConstants.CALENDAR_CELL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.WidgetConstants.CALENDAR_GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.WidgetConstants.CALENDAR_MIN_OPACITY;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.WidgetConstants.CALENDAR_STYLE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.WidgetConstants.LARGE_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.WidgetConstants.MEDIUM_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.WidgetConstants.NOTICE_STYLE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.WidgetConstants.SMALL_HEIGHT;

/**
 * Draws a widget a plugin described as data. The query runs off the UI thread with the scopes of the plugin that
 * contributed it; the content replaces the placeholder when the rows arrive. A failed query shows its error code, not
 * a stack trace, so one plugin cannot break the window.
 */
public final class WidgetRenderer {

    private static final System.Logger LOG = System.getLogger(WidgetRenderer.class.getName());

    private WidgetRenderer() {
    }

    public static Node render(BoundWidget bound) {
        StackPane content = new StackPane();
        content.setMinHeight(height(bound.widget().size()));
        Label title = new SectionTitle(bound.widget().title());
        VBox card = new VBox(8, title, content);
        card.getStyleClass().add("uk-card");
        Thread.ofVirtual().start(() -> {
            Node shown;
            try {
                DataRows rows = bound.data().apply(queryOf(bound.widget().spec()));
                Platform.runLater(() -> content.getChildren().setAll(safeDraw(bound.widget().spec(), rows)));
                return;
            } catch (DataQueryFailedException e) {
                shown = notice(e.code());
            } catch (PluginPermissionException e) {
                shown = notice("plugin.permission");
            } catch (RuntimeException | LinkageError e) {
                LOG.log(System.Logger.Level.WARNING, "The widget " + bound.id() + " failed", e);
                shown = notice("plugin.error");
            }
            Node result = shown;
            Platform.runLater(() -> content.getChildren().setAll(result));
        });
        return card;
    }

    private static io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery queryOf(WidgetSpec spec) {
        return switch (spec) {
            case KpiSpec kpi -> kpi.query();
            case TableSpec table -> table.query();
            case ChartSpec chart -> chart.query();
            case CalendarSpec calendar -> calendar.query();
        };
    }

    private static Node safeDraw(WidgetSpec spec, DataRows rows) {
        try {
            return draw(spec, rows);
        } catch (RuntimeException e) {
            LOG.log(System.Logger.Level.WARNING, "A widget could not be drawn", e);
            return notice("plugin.error");
        }
    }

    private static Node draw(WidgetSpec spec, DataRows rows) {
        return switch (spec) {
            case KpiSpec kpi -> kpi(kpi, rows);
            case TableSpec table -> table(table, rows);
            case ChartSpec chart -> chart(chart, rows);
            case CalendarSpec calendar -> calendar(calendar, rows);
        };
    }

    private static Node kpi(KpiSpec spec, DataRows rows) {
        Object value = rows.rows().isEmpty() ? null : rows.rows().get(0).get(spec.valueField());
        return new Figure(spec.label(), text(value, spec.format()), "");
    }

    private static String text(Object value, ValueFormat format) {
        if (value == null) {
            return "–";
        }
        if (value instanceof Number number && format != ValueFormat.TEXT) {
            NumberFormat numbers = format == ValueFormat.PERCENT ? NumberFormat.getPercentInstance()
                    : NumberFormat.getNumberInstance();
            numbers.setMaximumFractionDigits(2);
            return value instanceof BigDecimal decimal ? numbers.format(decimal) : numbers.format(number);
        }
        return String.valueOf(value);
    }

    private static Node table(TableSpec spec, DataRows rows) {
        TableView<Map<String, Object>> table = new TableView<>();
        List<String> columns = spec.columns().isEmpty() && !rows.rows().isEmpty()
                ? List.copyOf(rows.rows().get(0).keySet()) : spec.columns();
        for (String name : columns) {
            TableColumn<Map<String, Object>, String> column = new TableColumn<>(name);
            column.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                    text(cell.getValue().get(name), ValueFormat.TEXT)));
            table.getColumns().add(column);
        }
        table.getItems().setAll(rows.rows());
        return table;
    }

    private static Node chart(ChartSpec spec, DataRows rows) {
        if (spec.kind() == io.github.gerarc.arqueo.pluginapi.domain.widget.model.ChartKind.PIE) {
            PieChart pie = new PieChart();
            rows.rows().forEach(row -> pie.getData().add(new PieChart.Data(
                    String.valueOf(row.get(spec.xField())), number(row.get(spec.yField())))));
            return pie;
        }
        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        XYChart<String, Number> chart = spec.kind() == io.github.gerarc.arqueo.pluginapi.domain.widget.model.ChartKind.LINE
                ? new LineChart<>(x, y) : new BarChart<>(x, y);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        rows.rows().forEach(row -> series.getData().add(new XYChart.Data<>(
                String.valueOf(row.get(spec.xField())), number(row.get(spec.yField())))));
        chart.getData().add(series);
        chart.setLegendVisible(false);
        return chart;
    }

    /** Only for drawing: charts take doubles, nothing is ever added up with them. */
    private static double number(Object value) {
        return value instanceof Number number ? number.doubleValue() : 0;
    }

    private static Node calendar(CalendarSpec spec, DataRows rows) {
        // Amounts of different currencies are never added: a calendar needs a query that keeps one currency.
        if (rows.rows().stream().map(row -> row.get("currency")).filter(java.util.Objects::nonNull).distinct().count() > 1) {
            return notice("data.mixedCurrencies");
        }
        Map<LocalDate, BigDecimal> perDay = new TreeMap<>();
        for (Map<String, Object> row : rows.rows()) {
            if (row.get(spec.dateField()) instanceof LocalDate day && row.get(spec.valueField()) instanceof Number n) {
                perDay.merge(day, n instanceof BigDecimal d ? d : BigDecimal.valueOf(n.doubleValue()), BigDecimal::add);
            }
        }
        if (perDay.isEmpty()) {
            return notice("");
        }
        BigDecimal max = perDay.values().stream().map(BigDecimal::abs).max(BigDecimal::compareTo).orElse(BigDecimal.ONE);
        LocalDate first = ((TreeMap<LocalDate, BigDecimal>) perDay).firstKey();
        LocalDate last = ((TreeMap<LocalDate, BigDecimal>) perDay).lastKey();
        LocalDate start = first.minusDays(first.getDayOfWeek().getValue() - 1L);
        GridPane grid = new GridPane();
        grid.setHgap(CALENDAR_GAP);
        grid.setVgap(CALENDAR_GAP);
        for (LocalDate day = first; !day.isAfter(last); day = day.plusDays(1)) {
            Region square = new Region();
            square.setMinSize(CALENDAR_CELL, CALENDAR_CELL);
            square.getStyleClass().add(CALENDAR_STYLE);
            BigDecimal value = perDay.get(day);
            double intensity = value == null ? 0 : CALENDAR_MIN_OPACITY + (1 - CALENDAR_MIN_OPACITY)
                    * value.abs().divide(max, 4, java.math.RoundingMode.HALF_UP).doubleValue();
            square.setOpacity(value == null ? CALENDAR_MIN_OPACITY / 2 : intensity);
            Tooltip.install(square, new Tooltip(day + (value == null ? "" : ": " + value.toPlainString())));
            grid.add(square, (int) (ChronoUnit.DAYS.between(start, day) / 7), day.getDayOfWeek().getValue() - 1);
        }
        return grid;
    }

    private static Node notice(String code) {
        Label label = new Label(code);
        label.getStyleClass().add(NOTICE_STYLE);
        return label;
    }

    private static double height(WidgetSize size) {
        return switch (size) {
            case SMALL -> SMALL_HEIGHT;
            case MEDIUM -> MEDIUM_HEIGHT;
            case LARGE -> LARGE_HEIGHT;
        };
    }
}
