package io.github.gerarc.arqueo.uikit.component.organism;

import java.util.concurrent.atomic.AtomicInteger;
import javafx.scene.layout.GridPane;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;
import io.github.gerarc.arqueo.uikit.component.molecule.SplitPanels;
import io.github.gerarc.arqueo.uikit.component.molecule.Figure;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.component.organism.model.DonutSlice;
import io.github.gerarc.arqueo.uikit.component.atom.AmountField;
import io.github.gerarc.arqueo.uikit.component.atom.DigitsField;
import io.github.gerarc.arqueo.uikit.component.organism.utils.HeatLevels;
import io.github.gerarc.arqueo.uikit.component.template.AppShell;
import io.github.gerarc.arqueo.uikit.component.organism.model.Bar;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.LineChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Point;
import io.github.gerarc.arqueo.uikit.component.organism.model.Cell;
import io.github.gerarc.arqueo.uikit.component.organism.model.Command;
import io.github.gerarc.arqueo.uikit.component.organism.model.EditableListTexts;
import io.github.gerarc.arqueo.uikit.component.organism.utils.CommandRanking;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.scene.shape.Arc;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The behaviour of the organisms that used to break or be left out: ranking, buttons, waits, framing, states. */
class OrganismsTest {

    @BeforeAll
    static void startToolkit() throws InterruptedException {
        CountDownLatch started = new CountDownLatch(1);
        try {
            Platform.startup(started::countDown);
        } catch (IllegalStateException alreadyRunning) {
            started.countDown();
        }
        started.await();
    }

    /** Runs the body on the FX thread and rethrows what it threw, so assertions fail the test. */
    private static void onFx(Runnable body) throws Exception {
        AtomicReference<Throwable> thrown = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                body.run();
            } catch (Throwable e) {
                thrown.set(e);
            } finally {
                done.countDown();
            }
        });
        assertThat(done.await(5, TimeUnit.SECONDS)).isTrue();
        if (thrown.get() instanceof Error error) {
            throw error;
        }
        if (thrown.get() != null) {
            throw new AssertionError(thrown.get());
        }
    }

    private static Command command(String group, String title) {
        return new Command(group, title, () -> { });
    }

    @Test
    void thePaletteRanksWordStartsFirstAndAcceptsLettersInOrderAndMissingAccents() {
        List<Command> all = List.of(command("Go", "Show configuration"), command("Go", "Open the summary"),
                command("File", "Configurar importación"));

        assertThat(CommandRanking.rank(all, "").stream().map(Command::title))
                .containsExactly("Show configuration", "Open the summary", "Configurar importación");
        // "sum" starts a word of one command and is inside no other.
        assertThat(CommandRanking.rank(all, "sum").stream().map(Command::title)).containsExactly("Open the summary");
        // The letters of "cfg" appear in order in both configuration commands, none in the summary.
        assertThat(CommandRanking.rank(all, "cfg").stream().map(Command::title))
                .containsExactly("Show configuration", "Configurar importación");
        assertThat(CommandRanking.rank(all, "importacion")).hasSize(1);
        // Every word must match.
        assertThat(CommandRanking.rank(all, "go summary")).hasSize(1);
        assertThat(CommandRanking.rank(all, "zzz")).isEmpty();
    }

    @Test
    void anEditableListKeepsTheButtonOrderAndDisablesMovesAtTheEnds() {
        EditableList<String> list = new EditableList<String>(text -> text,
                new EditableListTexts("Add", "Edit", "Delete", "Up", "Down", "Empty"))
                .onMove((row, step) -> { })
                .onDelete(row -> { })
                .onAdd(() -> { });
        Pane bar = (Pane) list.getChildren().get(1);
        assertThat(bar.getChildren()).extracting(node -> ((Button) node).getText())
                .containsExactly("Add", "Delete", "Up", "Down");

        list.setItems(List.of("a", "b", "c"));
        Button up = (Button) bar.getChildren().get(2);
        Button down = (Button) bar.getChildren().get(3);
        assertThat(up.isDisabled()).isTrue();
        assertThat(down.isDisabled()).isTrue();

        ((javafx.scene.control.ListView<?>) list.getChildren().getFirst()).getSelectionModel().select(0);
        assertThat(up.isDisabled()).isTrue();
        assertThat(down.isDisabled()).isFalse();
        ((javafx.scene.control.ListView<?>) list.getChildren().getFirst()).getSelectionModel().select(2);
        assertThat(up.isDisabled()).isFalse();
        assertThat(down.isDisabled()).isTrue();

        // After the rows are set again (a row moved), the selected row is still the selected one.
        list.setItems(List.of("a", "c", "b"));
        assertThat(list.selected().get()).isEqualTo("c");
    }

    @Test
    void aWorkerThreadDoesNotWaitForeverWhenTheDialogFailsWithAnError() throws Exception {
        AtomicReference<Throwable> thrown = new AtomicReference<>();
        Thread worker = new Thread(() -> {
            try {
                FxCall.onFxThread(() -> {
                    throw new AssertionError("broken dialog");
                });
            } catch (Throwable e) {
                thrown.set(e);
            }
        });
        worker.start();
        worker.join(TimeUnit.SECONDS.toMillis(5));
        assertThat(worker.isAlive()).isFalse();
        assertThat(thrown.get()).isInstanceOf(IllegalStateException.class).hasRootCauseInstanceOf(AssertionError.class);
    }

    @Test
    void framingADialogTwiceDoesNotDuplicateItsFrame() throws Exception {
        AtomicReference<Integer> frames = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Title");
            dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
            DialogFrame.undecorate(dialog);
            Node header = dialog.getDialogPane().getHeader();
            DialogFrame.undecorate(dialog);
            assertThat(dialog.getDialogPane().getHeader()).isSameAs(header);
            frames.set((int) dialog.getDialogPane().getStyleClass().stream().filter("uk-dialog"::equals).count());
            done.countDown();
        });
        assertThat(done.await(5, TimeUnit.SECONDS)).isTrue();
        assertThat(frames.get()).isEqualTo(1);
    }

    @Test
    void aStatefulPaneShowsTheFirstLoadAtOnceButDelaysTheNextOne() {
        StatefulPane pane = new StatefulPane(new Label("content"));
        Node loading = pane.getChildren().get(1);

        pane.showLoading();
        assertThat(loading.isVisible()).isTrue();

        pane.showContent();
        assertThat(loading.isVisible()).isFalse();
        // A new load after a result waits a moment: the content stays until then, so a quick load flashes nothing.
        pane.showLoading();
        assertThat(loading.isVisible()).isFalse();
        pane.showError("failed", () -> { });
        assertThat(loading.isVisible()).isFalse();
    }

    @Test
    void aHeatMapDrawsEveryDayPlusTheLegendAndIsOneKeyboardStop() {
        CalendarHeatMap map = new CalendarHeatMap(2025, Map.of(LocalDate.of(2025, 3, 1), new Cell(3, "busy")),
                month -> month.name(), DayOfWeek::name, date -> "none");
        // 365 days, plus the five squares of the legend.
        assertThat(map.lookupAll(".uk-heat-cell")).hasSize(365 + 5);
        assertThat(map.isFocusTraversable()).isTrue();
    }

    @Test
    void aDonutKeepsEverySliceVisibleEvenWhenOneIsTiny() throws Exception {
        onFx(() -> {
            List<DonutSlice> slices = List.of(
                    new DonutSlice("Big", "99.9 %", "Big", 999, List.of("uk-series-0")),
                    new DonutSlice("Tiny", "0.1 %", "Tiny", 1, List.of("uk-series-1")));
            DonutChart donut = new DonutChart();
    
            donut.setSlices(slices, "1,000", "Total");
    
            List<Arc> arcs = donut.lookupAll(".uk-donut-arc").stream().map(Arc.class::cast).toList();
            assertThat(arcs).hasSize(2);
            assertThat(arcs).allSatisfy(arc -> assertThat(Math.abs(arc.getLength())).isGreaterThan(2));
            assertThat(arcs.stream().mapToDouble(arc -> Math.abs(arc.getLength())).sum()).isBetween(355.0, 365.0);
        });
    }

    @Test
    void aLineWithAToneTakesItsColourAndShowOnlyStartsTheRestHidden() throws Exception {
        onFx(() -> {
            LineChartView chart = new LineChartView("x", "y", Object::toString, (series, date, value) -> series);
            List<LineChartViewSeries> lines = new java.util.ArrayList<>();
            for (int index = 0; index < 4; index++) {
                lines.add(new LineChartViewSeries("L" + index, List.of(new Point(LocalDate.of(2025, 1, 1), 1),
                        new Point(LocalDate.of(2025, 2, 1), 2 + index)), index == 0 ? Tone.SUCCESS : null));
            }
            chart.setSeries(lines);
    
            chart.showOnly(2);
    
            assertThat(chart.chart().getData()).hasSize(2);
            assertThat(chart.lookupAll(".uk-swatch").iterator().next().getStyleClass()).contains("uk-series-success");
        });
    }

    @Test
    void aMarkerSeriesIsDrawnOverTheBarsAndALoneSeriesNeedsNoLegend() throws Exception {
        onFx(() -> {
            BarChartView chart = new BarChartView("x", "y", (series, category, value) -> series);
            chart.setSeries(List.of(new BarChartViewSeries("Spent", List.of(new Bar("A", 1), new Bar("B", 3)))));
    
            assertThat(chart.getChildren().get(0).isVisible()).isFalse();
    
            chart.setMarkerSeries(new BarChartViewSeries("Net", List.of(new Bar("A", 1), new Bar("B", 2))));
    
            assertThat(chart.getChildren().get(0).isVisible()).isTrue();
        });
    }

    @Test
    void anAmountFieldRefusesLettersAndExtraDecimalsAndAHeatLevelIsAQuartile() throws Exception {
        onFx(() -> {
            AmountField money = new AmountField(null, 2);
            money.setText("12.5");
            money.setText("12a");
            assertThat(money.getText()).isEqualTo("12.5");
            money.setText("12.555");
            assertThat(money.getText()).isEqualTo("12.5");
            assertThat(money.amount()).contains(new java.math.BigDecimal("12.5"));
            money.setText("");
            assertThat(money.amount()).isEmpty();
            DigitsField day = new DigitsField(2, "");
            day.setText("123");
            assertThat(day.getText()).isEmpty();
        });
        List<java.math.BigDecimal> sorted = java.util.stream.Stream.of("10", "11", "12", "13", "14", "15", "16", "1000")
                .map(java.math.BigDecimal::new).toList();
        assertThat(HeatLevels.quantile(new java.math.BigDecimal("1000"), sorted, 4)).isEqualTo(4);
        assertThat(HeatLevels.quantile(new java.math.BigDecimal("13"), sorted, 4)).isEqualTo(2);
        assertThat(HeatLevels.quantile(new java.math.BigDecimal("10"), sorted, 4)).isEqualTo(1);
    }

    @Test
    void theShellPutsATallSidePanelInAScrollPaneSoItCannotCoverTheBars() throws Exception {
        onFx(() -> {
            VBox tall = new VBox(new Label("filters"));
            tall.setPrefWidth(300);
            AppShell shell = new AppShell(new Label("top"), new VBox(), null, new Label("centre"), tall, null,
                    new Label("bottom"));

            new javafx.scene.Scene(shell, 900, 600);
            shell.applyCss();
            shell.layout();

            assertThat(tall.getParent()).isInstanceOf(javafx.scene.Parent.class);
            assertThat(shell.lookupAll(".scroll-pane")).isNotEmpty();
        });
    }

    @Test
    void columnsFitMostRowsNotTheLongestAndALeftAloneColumnKeepsTheUsersWidth() throws Exception {
        onFx(() -> {
            javafx.scene.control.TableView<String> table = new javafx.scene.control.TableView<>();
            javafx.scene.control.TableColumn<String, String> text = new javafx.scene.control.TableColumn<>("Text");
            javafx.scene.control.TableColumn<String, String> figure = new javafx.scene.control.TableColumn<>("Figure");
            table.getColumns().add(text);
            table.getColumns().add(figure);
            List<String> rows = new java.util.ArrayList<>();
            for (int i = 0; i < 40; i++) {
                rows.add("shop " + i);
            }
            rows.add("an extremely long description that only one single row of the whole list has, much longer than"
                    + " all the others put together so it must not decide the width");
            table.setItems(javafx.collections.FXCollections.observableList(rows));
            new javafx.scene.Scene(table, 900, 300);
            table.applyCss();
            table.layout();
            java.util.Map<javafx.scene.control.TableColumn<String, ?>, io.github.gerarc.arqueo.uikit.component.organism.model.ColumnSample<String>> samples =
                    new java.util.HashMap<>();
            samples.put(text, new io.github.gerarc.arqueo.uikit.component.organism.model.ColumnSample<>(row -> row, false, false, false));
            samples.put(figure, new io.github.gerarc.arqueo.uikit.component.organism.model.ColumnSample<>(row -> "1,234,567.00", true, true, false));

            io.github.gerarc.arqueo.uikit.component.organism.utils.ColumnSizer.fit(table, samples);

            // The outlier wraps instead of widening the column; the figure column keeps its whole number.
            assertThat(text.getProperties().get("uk.wrap")).isEqualTo(true);
            assertThat(figure.getPrefWidth()).isGreaterThan(80);
            assertThat(text.getPrefWidth() + figure.getPrefWidth()).isLessThanOrEqualTo(900);

            text.setPrefWidth(123);
            io.github.gerarc.arqueo.uikit.component.organism.utils.ColumnSizer.fit(table, samples);
            assertThat(text.getPrefWidth()).isEqualTo(123);
            io.github.gerarc.arqueo.uikit.component.organism.utils.ColumnSizer.reset(table);
            io.github.gerarc.arqueo.uikit.component.organism.utils.ColumnSizer.fit(table, samples);
            assertThat(text.getPrefWidth()).isNotEqualTo(123);
        });
    }

    @Test
    void aNarrowTableDropsOnlyTheColumnsMarkedForIt() throws Exception {
        onFx(() -> {
            DataTable<String> table = new DataTable<String>()
                    .column("Date", text -> text)
                    .column("Account", text -> text, ColumnOption.PHONE_HIDDEN)
                    .nodeColumn("Source", Label::new, null, ColumnOption.SECONDARY);
            table.tableView().resize(360, 200);
            assertThat(table.tableView().getColumns()).extracting(column -> column.isVisible())
                    .containsExactly(true, false, false);
            table.tableView().resize(1000, 200);
            assertThat(table.tableView().getColumns()).extracting(column -> column.isVisible())
                    .containsExactly(true, true, true);
        });
    }

    @Test
    void aSidePanelGoesAboveItsListWhenThereIsNoRoomForBoth() throws Exception {
        onFx(() -> {
            Pane form = new Pane();
            Pane list = new Pane();
            SplitPanels panels = new SplitPanels(8, 600, form, list);
            panels.resize(360, 400);
            assertThat(GridPane.getRowIndex(list)).isEqualTo(1);
            panels.resize(900, 400);
            assertThat(GridPane.getColumnIndex(list)).isEqualTo(1);
            assertThat(GridPane.getRowIndex(list)).isZero();
        });
    }

    @Test
    void aCardThatOpensSomethingAnswersTheKeyboardAndSaysSo() throws Exception {
        onFx(() -> {
            AtomicInteger opened = new AtomicInteger();
            Card card = new Card(null, new Figure("Income", "10")).opens(opened::incrementAndGet, "Open");
            card.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ENTER, false, false, false, false));
            assertThat(opened).hasValue(1);
            assertThat(card.isFocusTraversable()).isTrue();
        });
    }
}
