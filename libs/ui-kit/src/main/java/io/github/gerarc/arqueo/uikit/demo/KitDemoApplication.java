package io.github.gerarc.arqueo.uikit.demo;

import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.atom.CopyableText;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.atom.IconButton;
import io.github.gerarc.arqueo.uikit.component.atom.StatusDot;
import io.github.gerarc.arqueo.uikit.component.atom.UsageBar;
import io.github.gerarc.arqueo.uikit.component.molecule.*;
import io.github.gerarc.arqueo.uikit.component.organism.*;
import io.github.gerarc.arqueo.uikit.component.organism.model.*;
import io.github.gerarc.arqueo.uikit.component.template.AppShell;
import io.github.gerarc.arqueo.uikit.theme.Theme;
import io.github.gerarc.arqueo.uikit.theme.ThemeManager;
import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.dnd.FileDrop;
import io.github.gerarc.arqueo.uikit.util.file.FilePickers;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.uikit.util.snapshot.SceneSnapshots;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import static io.github.gerarc.arqueo.uikit.demo.utils.constants.KitDemoApplicationConstants.*;

/** A window that shows every component of the kit and every variant, with invented sample data. */
public final class KitDemoApplication extends Application {

    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        Label status = new Label("Dialog results appear here. Drag any file onto this window to see the overlay.");
        status.getStyleClass().add("uk-muted");

        Map<String, String> options = getParameters().getNamed();
        ThemeManager.instance().select(ThemeVariant.fromId(options.get("theme")));
        VBox sections = new VBox(20,
                section("Foundations (phase 13)", FoundationsGallery.build()),
                section("Badges (every tone)", badges()),
                section("Amount labels (positive, negative, zero)", amounts()),
                section("Icon buttons (Tab reaches them), status dots, usage bars", controls()),
                section("Copyable text, empty state, banners", textsAndBanners()),
                section("Cards (with and without accent)", cards()),
                section("Search, segmented toggle, date range", inputs()),
                section("Molecules: menu, form rows, legend, tabs, loading, drop overlay, toasts", molecules()),
                section("Collapsible panel", new CollapsiblePanel("A panel that folds its content",
                        new Label("Hidden until the title is clicked."), true)),
                section("Data table", table()),
                section("Generic tree (plain labels and dots)", tree()),
                section("Generic tree (rich rows: avatar, two lines, count, hover action)", richTree()),
                section("Line chart (two series)", chart()),
                section("Dialogs and pickers", dialogs(status)),
                status);
        if ("foundations".equals(options.get("only"))) {
            sections.getChildren().subList(1, sections.getChildren().size()).clear();
        } else if ("molecules".equals(options.get("only"))) {
            List<Node> kept = List.copyOf(sections.getChildren().subList(5, 9));
            sections.getChildren().setAll(kept);
        } else if ("atoms".equals(options.get("only"))) {
            // The badge, amount, text and control sections: the atoms of the kit.
            sections.getChildren().subList(5, sections.getChildren().size()).clear();
            sections.getChildren().removeFirst();
        }
        sections.setStyle("-fx-padding: 16;");
        ScrollPane scroll = new ScrollPane(sections);
        scroll.setFitToWidth(true);

        Label title = new Label("Arqueo UI kit");
        title.getStyleClass().add("uk-app-title");
        HBox top = new HBox(title);
        top.getStyleClass().add("uk-toolbar");
        Label navigation = new Label("Navigation panel");
        navigation.getStyleClass().add("uk-muted");
        VBox side = new VBox(navigation);
        side.getStyleClass().add("uk-side-panel");
        Label bottom = new Label("Bottom panel");
        bottom.getStyleClass().addAll("uk-muted", "uk-bottom-panel");

        DropOverlay overlay = new DropOverlay("Drop files here");
        StackPane content = overlay.over(new AppShell(top, side, scroll, bottom));
        Scene scene = new Scene(content, 1100, 760);
        Theme.apply(scene);
        FileDrop.install(scene, overlay, paths -> status.setText("Dropped " + paths.size() + " file(s)."));
        stage.setScene(scene);
        stage.setTitle("Arqueo UI kit");
        stage.show();
        if (options.containsKey("screenshot")) {
            saveScreenshotAndExit(scene, Path.of(options.get("screenshot")));
        } else if (getParameters().getRaw().contains("--check-startup")) {
            runStartupCheck();
        }
    }

    // ---------------------------------------------------------------------------------- sections

    private static Node section(String title, Node content) {
        Label heading = new Label(title);
        heading.getStyleClass().add("uk-section-title");
        return new VBox(8, heading, content);
    }

    private static Node badges() {
        FlowPane row = new FlowPane(8, 8);
        for (Tone tone : Tone.values()) {
            row.getChildren().add(new Badge(tone.name().charAt(0) + tone.name().substring(1).toLowerCase(), tone));
        }
        return row;
    }

    private static Node amounts() {
        return new HBox(24,
                new AmountLabel(new BigDecimal("1234.50"), MONEY),
                new AmountLabel(new BigDecimal("-980.25"), MONEY),
                new AmountLabel(BigDecimal.ZERO, MONEY));
    }

    private static Node controls() {
        IconButton plain = new IconButton(Icon.SEARCH, "Search");
        IconButton active = new IconButton(Icon.ACCOUNTS, "Accounts (the view on screen)");
        active.setActive(true);
        HBox buttons = new HBox(8, plain, active, new CopyableText("reference-0042", "Copy to the clipboard"));
        buttons.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        HBox dots = new HBox(16);
        dots.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        for (Tone tone : Tone.values()) {
            dots.getChildren().add(new HBox(6, new StatusDot(tone), new Label(tone.name().toLowerCase())));
        }
        VBox bars = new VBox(8, usage("Low (25%)", 0.25, Tone.SUCCESS), usage("High (80%)", 0.8, Tone.WARNING),
                usage("Over the limit (140%)", 1.4, Tone.DANGER), usage("Not a number (empty)", Double.NaN, Tone.NEUTRAL));
        bars.setMaxWidth(320);
        return new VBox(12, buttons, dots, bars);
    }

    private static Node usage(String text, double fraction, Tone tone) {
        Label label = new Label(text);
        label.getStyleClass().add("uk-muted");
        return new VBox(4, label, new UsageBar(fraction, tone, text));
    }

    private static Node textsAndBanners() {
        VBox box = new VBox(8, new CopyableText("sample-reference-0001", "Copy to the clipboard"),
                new EmptyState("Nothing to show yet", "Sample hint under the message"));
        for (Tone tone : Tone.values()) {
            box.getChildren().add(new Banner(tone, "A " + tone.name().toLowerCase() + " banner message."));
        }
        box.getChildren().add(new Banner(Tone.INFO, "A banner with an action.", "Do it", () -> { }));
        return box;
    }

    private static Node molecules() {
        NavMenu<String> menu = new NavMenu<>(List.of("Accounts", "Summary", "Documents", "Settings"), Function.identity());
        menu.setIcon("Accounts", Icon.ACCOUNTS);
        menu.setIcon("Summary", Icon.SUMMARY);
        menu.setIcon("Documents", Icon.DOCUMENTS);
        menu.setBadge("Documents", "12");
        menu.setItemDisabled("Settings", true);
        menu.setPrefWidth(200);
        FormRow plain = new FormRow("Concept", new TextField("Salary"), "A short name for the entry");
        plain.setRequired(true);
        FormRow failing = new FormRow("Amount", new TextField("abc"), "A number");
        failing.setError("Enter a number such as 1250.00");
        SegmentedToggle<String> segments = new SegmentedToggle<>(List.of("Day", "Week", "Month"), Function.identity());
        segments.setIcon("Day", Icon.BEHAVIOUR);
        segments.setItemDisabled("Month", true);
        ChartLegend legend = new ChartLegend();
        boolean[] off = new boolean[4];
        legend.setOnEntryClick(index -> {
            off[index] = !off[index];
            legend.setHidden(index, off[index]);
        });
        legend.setEntries(List.of("Main account", "Savings", "Card", "Fund"), List.of(new String[] {"uk-series-0"},
                new String[] {"uk-series-1"}, new String[] {"uk-series-2"}, new String[] {"uk-series-3"}));
        off[1] = true;
        legend.setHidden(1, true);
        TabbedPane tabs = new TabbedPane();
        Tab movements = tabs.tab("Movements", new Label("Rows"), Icon.ACCOUNTS);
        tabs.setBadge(movements, "128");
        tabs.tab("Documents", new Label("Files"), Icon.DOCUMENTS);
        DropOverlay accepted = new DropOverlay("Drop the files to import them");
        accepted.setHint("PDF statements");
        accepted.setVisible(true);
        DropOverlay rejected = new DropOverlay("Drop the files to import them");
        rejected.setRejecting(true);
        rejected.setVisible(true);
        ToastHost toasts = new ToastHost();
        Button fire = new Button("Show toasts");
        fire.setOnAction(event -> {
            toasts.show("Saved.", Tone.SUCCESS);
            toasts.show("The file could not be read.", Tone.DANGER);
        });
        StackPane toastArea = new StackPane(new VBox(fire), toasts);
        toastArea.setMinHeight(150);
        toastArea.setAlignment(javafx.geometry.Pos.TOP_LEFT);
        Banner changing = new Banner(Tone.INFO, "Press the button to change this banner's tone.");
        Button change = new Button("Next tone");
        change.setOnAction(event -> changing.toneProperty().set(Tone.values()[
                (changing.toneProperty().get().ordinal() + 1) % Tone.values().length]));
        return new VBox(12,
                new HBox(24, menu, new VBox(8, plain, failing)),
                segments,
                new HBox(8, new Chip("Filter: salary", "Remove filter", () -> { }), new Chip("2026", "Remove filter", () -> { })),
                legend,
                tabs,
                LoadingRow.shaped(1.0, 0.4, 0.7),
                new HBox(12, framed(accepted), framed(rejected)),
                new HBox(8, changing, change),
                toastArea);
    }

    private static Node framed(DropOverlay overlay) {
        StackPane box = new StackPane(overlay);
        box.setPrefSize(280, 150);
        return box;
    }

    private static Node cards() {
        VBox box = new VBox(8, new Card("Plain card", new Label("Some content")));
        for (Tone tone : Tone.values()) {
            box.getChildren().add(new Card("Accent " + tone.name().toLowerCase(),
                    new Label("A card with a coloured left edge."), tone));
        }
        return box;
    }

    private static Node inputs() {
        SearchField search = new SearchField("Search (debounced)");
        Label echo = new Label();
        echo.getStyleClass().add("uk-muted");
        search.debouncedTextProperty().addListener((_, _, current) -> echo.setText("Search: " + current));
        SegmentedToggle<String> toggle = new SegmentedToggle<>(List.of("All", "Incoming", "Outgoing"),
                Function.identity());
        DateRangePicker range = new DateRangePicker("From", "To", "Clear dates");
        range.minProperty().set(LocalDate.of(2024, 1, 1));
        range.maxProperty().set(LocalDate.of(2026, 12, 31));
        return new VBox(8, new HBox(12, search, echo), toggle, range);
    }

    private static Node table() {
        record Row(String name, LocalDate date, BigDecimal amount) {
        }
        DataTable<Row> table = new DataTable<Row>()
                .column("Name", Row::name)
                .formattedColumn("Date", Row::date, DATE::format, ColumnOption.CENTER)
                .amountColumn("Amount", Row::amount, MONEY)
                .nodeColumn("Reference", row -> new CopyableText("ref-" + row.name().length(), "full-value-" + row.name(), "Copy"),
                        java.util.Comparator.comparing(Row::name), ColumnOption.CENTER)
                .placeholder("No rows", "Nothing matches the filter");
        table.setItems(List.of(
                new Row("Sample income", LocalDate.of(2025, 1, 15), new BigDecimal("2500.00")),
                new Row("Sample expense", LocalDate.of(2025, 1, 18), new BigDecimal("-310.40")),
                new Row("Sample neutral", LocalDate.of(2025, 2, 1), BigDecimal.ZERO)));
        table.setPrefHeight(180);
        return table;
    }

    private static Node tree() {
        GenericTree<String> tree = getStringGenericTree();
        tree.setRoots(List.of(
                new io.github.gerarc.arqueo.uikit.component.organism.model.Node<>("2026", List.of(io.github.gerarc.arqueo.uikit.component.organism.model.Node.leaf("Alpha"), io.github.gerarc.arqueo.uikit.component.organism.model.Node.leaf("Beta"))),
                new io.github.gerarc.arqueo.uikit.component.organism.model.Node<>("2025", List.of(io.github.gerarc.arqueo.uikit.component.organism.model.Node.leaf("Gamma")))));
        tree.expandAll();
        tree.setPrefHeight(160);
        return tree;
    }

    private static GenericTree<String> getStringGenericTree() {
        GenericTree<String> tree = new GenericTree<>(Function.identity(), value -> switch (value) {
            case "Alpha" -> Tone.SUCCESS;
            case "Beta" -> Tone.WARNING;
            case "Gamma" -> Tone.DANGER;
            default -> null;
        });
        tree.decorate((cell, value) -> {
            cell.setTooltip(value == null ? null : new javafx.scene.control.Tooltip("Tooltip of " + value));
            cell.setContextMenu(value == null ? null : new javafx.scene.control.ContextMenu(
                    new javafx.scene.control.MenuItem("Context menu of " + value)));
        });
        return tree;
    }

    /** Three levels (year, entity, account) with avatars, secondary text, trailing counts and a hover-only action. */
    private static Node richTree() {
        GenericTree<String> tree = new GenericTree<>(Function.identity(), null)
                .rowContent(value -> switch (value) {
                    case "2026" -> new RowContent("2026", "3 accounts", null, null, "3");
                    case "2025" -> new RowContent("2025", "1 account", null, null, "1");
                    case "Sample Bank" -> new RowContent("Sample Bank", null, "S", Tone.INFO, "2");
                    case "Other Bank" -> new RowContent("Other Bank", null, "O", Tone.INFO, "1");
                    case "Holiday fund" -> new RowContent("Holiday fund", "Savings ****1234", "SA",
                            Tone.NEUTRAL, null);
                    default -> new RowContent(value, null, "CC", Tone.NEUTRAL, null);
                })
                .rowAction(value -> {
                    if (value.length() > 5 && !value.endsWith("Bank")) {
                        Button rename = new Button("✎");
                        rename.getStyleClass().add("uk-icon-button");
                        return rename;
                    }
                    return null;
                });
        tree.setRoots(List.of(
                new io.github.gerarc.arqueo.uikit.component.organism.model.Node<>("2026", List.of(
                        new io.github.gerarc.arqueo.uikit.component.organism.model.Node<>("Sample Bank", List.of(io.github.gerarc.arqueo.uikit.component.organism.model.Node.leaf("Holiday fund"),
                                io.github.gerarc.arqueo.uikit.component.organism.model.Node.leaf("Card ****9876"))),
                        new io.github.gerarc.arqueo.uikit.component.organism.model.Node<>("Other Bank", List.of(io.github.gerarc.arqueo.uikit.component.organism.model.Node.leaf("Card ****4321"))))),
                new io.github.gerarc.arqueo.uikit.component.organism.model.Node<>("2025", List.of(
                        new io.github.gerarc.arqueo.uikit.component.organism.model.Node<>("Sample Bank", List.of(io.github.gerarc.arqueo.uikit.component.organism.model.Node.leaf("Holiday fund")))))));
        tree.expandWhere(value -> !"2025".equals(value));
        tree.setPrefHeight(300);
        tree.setMaxWidth(320);
        return tree;
    }

    private static Node chart() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        List<Point> first = new java.util.ArrayList<>();
        List<Point> second = new java.util.ArrayList<>();
        for (int month = 0; month < 12; month++) {
            first.add(new Point(start.plusMonths(month), 1000 + month * 120 + (month % 3) * 80));
            second.add(new Point(start.plusMonths(month), 600 + month * 60));
        }
        LineChartView chart = new LineChartView("Date", "Value", DATE::format,
                (series, date, value) -> series + " " + DATE.format(date) + ": " + String.format("%,.0f", value));
        chart.setSeries(List.of(new LineChartViewSeries("Sample A", first), new LineChartViewSeries("Sample B", second)));
        chart.setPrefHeight(300);
        return chart;
    }

    private Node dialogs(Label status) {
        Button secret = new Button("Secret prompt");
        secret.setOnAction(_ -> {
            var answer = SecretPromptDialog.show(stage, new SecretPromptDialogTexts(
                    "Secret", "Enter a sample secret", "Secret", "OK", "Cancel"));
            status.setText(answer.map(chars -> "Secret received (" + chars.length + " characters).")
                    .orElse("Secret prompt cancelled."));
            answer.ifPresent(chars -> java.util.Arrays.fill(chars, '\0'));
        });
        Button text = new Button("Text prompt");
        text.setOnAction(_ -> status.setText(TextPromptDialog.show(stage, new TextPromptDialogTexts(
                "Text", "Enter a short text", "Text", "OK", "Cancel"), "initial", 20)
                .map(value -> "Text received: " + value).orElse("Text prompt cancelled.")));
        Button files = new Button("Open files");
        files.setOnAction(_ -> status.setText(FilePickers.openFiles(stage, "Choose files", "Text files", "txt")
                .size() + " file(s) chosen."));
        Button folder = new Button("Choose folder");
        folder.setOnAction(_ -> status.setText(FilePickers.chooseDirectory(stage, "Choose a folder")
                .map(_ -> "Folder chosen.").orElse("Folder choice cancelled.")));
        return new HBox(8, secret, text, files, folder);
    }

    // --------------------------------------------------------------------------- --screenshot=<file>

    /** Waits a few layout pulses so styles and fonts are applied, saves the scene as a PNG and exits. */
    private void saveScreenshotAndExit(Scene scene, Path target) {
        AnimationTimer pulse = new AnimationTimer() {
            private int pulses;

            @Override
            public void handle(long now) {
                if (++pulses < SCREENSHOT_PULSES) {
                    return;
                }
                stop();
                try {
                    SceneSnapshots.save(scene, target);
                    System.out.println("Screenshot saved.");
                    System.exit(0);
                } catch (IOException | RuntimeException e) {
                    System.err.println("Screenshot failed: " + e);
                    System.exit(1);
                }
            }
        };
        pulse.start();
    }

    // ------------------------------------------------------------------- --check-startup

    private void runStartupCheck() {
        CompletableFuture<Void> firstLayout = new CompletableFuture<>();
        AnimationTimer pulse = new AnimationTimer() {
            @Override
            public void handle(long now) {
                stop();
                firstLayout.complete(null);
            }
        };
        pulse.start();
        firstLayout.orTimeout(CHECK_TIMEOUT_SECONDS, TimeUnit.SECONDS).whenComplete((ignored, error) -> {
            if (error != null) {
                System.err.println("Kit startup check failed: " + error);
                System.exit(1);
            }
            System.out.println("Kit startup check passed: window shown, first layout done.");
            System.exit(0);
        });
    }
}
