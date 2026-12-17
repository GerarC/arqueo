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
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.ChartKind;
import io.github.gerarc.arqueo.uikit.component.organism.BarChartView;
import io.github.gerarc.arqueo.uikit.component.organism.CalendarHeatMap;
import io.github.gerarc.arqueo.uikit.component.organism.DonutChart;
import io.github.gerarc.arqueo.uikit.component.organism.LineChartView;
import io.github.gerarc.arqueo.uikit.component.organism.model.Bar;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Cell;
import io.github.gerarc.arqueo.uikit.component.organism.model.DonutSlice;
import io.github.gerarc.arqueo.uikit.component.organism.model.LineChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Point;
import io.github.gerarc.arqueo.uikit.component.organism.utils.HeatLevels;
import io.github.gerarc.arqueo.uikit.component.organism.utils.SeriesStyle;
import java.util.Locale;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.WidgetConstants.CALENDAR_GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.WidgetConstants.HEAT_STEPS;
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

    /** A pie is a donut, a line over dates a line chart and anything else bars, all of the kit's own charts. */
    private static Node chart(ChartSpec spec, DataRows rows) {
        NumberFormat numbers = NumberFormat.getNumberInstance();
        List<Bar> bars = rows.rows().stream()
                .map(row -> new Bar(String.valueOf(row.get(spec.xField())), number(row.get(spec.yField())))).toList();
        if (spec.kind() == ChartKind.PIE) {
            double total = bars.stream().mapToDouble(Bar::value).filter(value -> value > 0).sum();
            List<DonutSlice> slices = new java.util.ArrayList<>();
            for (int index = 0; index < bars.size(); index++) {
                Bar bar = bars.get(index);
                String share = total <= 0 ? "0 %" : String.format("%.1f %%", bar.value() * 100 / total);
                slices.add(new DonutSlice(bar.category(), share,
                        bar.category() + ": " + numbers.format(bar.value()) + " (" + share + ")", bar.value(),
                        List.of(SeriesStyle.classes(null, index))));
            }
            DonutChart donut = new DonutChart();
            donut.setSlices(slices, numbers.format(total), "");
            return donut;
        }
        List<Point> points = datedPoints(rows, spec);
        if (spec.kind() == ChartKind.LINE && points != null) {
            LineChartView line = new LineChartView(spec.xField(), spec.yField(), LocalDate::toString,
                    (series, date, value) -> date + ": " + numbers.format(value));
            line.setSeries(List.of(new LineChartViewSeries(spec.yField(), points)));
            return line;
        }
        BarChartView chart = new BarChartView(spec.xField(), spec.yField(),
                (series, category, value) -> category + ": " + numbers.format(value));
        chart.setSeries(List.of(new BarChartViewSeries(spec.yField(), bars)));
        return chart;
    }

    /** The rows as dated points, or null when some x is not a date (then the line is drawn as bars). */
    private static List<Point> datedPoints(DataRows rows, ChartSpec spec) {
        List<Point> points = new java.util.ArrayList<>();
        for (Map<String, Object> row : rows.rows()) {
            Object x = row.get(spec.xField());
            try {
                points.add(new Point(x instanceof LocalDate date ? date : LocalDate.parse(String.valueOf(x)),
                        number(row.get(spec.yField()))));
            } catch (java.time.format.DateTimeParseException _) {
                return null;
            }
        }
        return points.isEmpty() ? null : points;
    }

    /** Only for drawing: charts take doubles, nothing is ever added up with them. */
    private static double number(Object value) {
        return value instanceof Number number ? number.doubleValue() : 0;
    }

    /** One heat map per year of the data, the newest first; the steps are quartiles of the days that have a value. */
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
        List<BigDecimal> sorted = perDay.values().stream().map(BigDecimal::abs).sorted().toList();
        Map<Integer, Map<LocalDate, Cell>> years = new TreeMap<>(java.util.Comparator.reverseOrder());
        perDay.forEach((day, value) -> years.computeIfAbsent(day.getYear(), year -> new java.util.HashMap<>())
                .put(day, new Cell(HeatLevels.quantile(value.abs(), sorted, HEAT_STEPS),
                        day + ": " + value.toPlainString())));
        Locale locale = Locale.getDefault();
        VBox box = new VBox(CALENDAR_GAP * 4);
        years.forEach((year, cells) -> box.getChildren().add(new CalendarHeatMap(year, cells,
                month -> month.getDisplayName(java.time.format.TextStyle.SHORT, locale),
                day -> day.getDisplayName(java.time.format.TextStyle.NARROW, locale), day -> day.toString())));
        return box;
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
