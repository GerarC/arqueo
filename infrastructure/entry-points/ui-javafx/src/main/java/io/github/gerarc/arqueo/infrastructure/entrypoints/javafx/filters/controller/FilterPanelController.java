package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.utils.constants.FilterPanelControllerConstants.MIN_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.utils.constants.FilterPanelControllerConstants.PICKER_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.utils.constants.FilterPanelControllerConstants.SHORTCUTS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.utils.constants.FilterPanelControllerConstants.WIDTH;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.DashboardFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.RangeKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.atom.IconButton;
import io.github.gerarc.arqueo.uikit.component.molecule.DateRangePicker;
import io.github.gerarc.arqueo.uikit.component.molecule.SearchField;
import io.github.gerarc.arqueo.uikit.component.molecule.SegmentedToggle;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import java.util.Currency;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * The right panel of the window: the global filters (currency, range, dates and search text) one under another, with a
 * button that folds the panel. It edits the {@link DashboardFilter} and shows its state; the views listen to the filter,
 * not to these controls.
 */
public final class FilterPanelController {

    private final DashboardFilter filter;
    private final ComboBox<Currency> currency = new ComboBox<>();
    private final SegmentedToggle<RangeKind> range;
    private final DateRangePicker dates;
    private final SearchField search;
    private final VBox root = new VBox(12);
    /** True while the controls are being set from the filter, so that they do not write back. */
    private boolean syncing;

    /**
     * @param collapse what the fold button does
     * @param clearAll what the "clear all" button does (it also has to clear the scope, which lives in the tree)
     */
    public FilterPanelController(Messages messages, DashboardFilter filter, Runnable collapse, Runnable clearAll,
            Region movementSection) {
        this.filter = filter;

        currency.setConverter(new StringConverter<>() {
            @Override
            public String toString(Currency value) {
                return value == null ? "" : value.getCurrencyCode();
            }

            @Override
            public Currency fromString(String text) {
                return null;
            }
        });
        currency.setTooltip(new Tooltip(messages.get("filters.currency")));
        currency.setMaxWidth(Double.MAX_VALUE);
        currency.valueProperty().addListener((observable, previous, chosen) -> {
            if (!syncing) {
                filter.currencyProperty().set(chosen);
            }
        });

        range = new SegmentedToggle<>(SHORTCUTS, kind -> messages.get(rangeKey(kind)));
        range.selectedProperty().addListener((observable, previous, chosen) -> {
            if (!syncing && chosen != null) {
                filter.select(chosen);
            }
        });

        dates = new DateRangePicker(messages.get("filters.from"), messages.get("filters.to"),
                messages.get("filters.date.clear"));
        dates.getChildren().stream().filter(javafx.scene.control.DatePicker.class::isInstance)
                .forEach(picker -> ((javafx.scene.control.DatePicker) picker).setPrefWidth(PICKER_WIDTH));
        dates.fromProperty().addListener((observable, previous, from) -> datesEdited());
        dates.toProperty().addListener((observable, previous, to) -> datesEdited());

        search = new SearchField(messages.get("filters.search.prompt"));
        search.setText(filter.textProperty().get());
        search.debouncedTextProperty().addListener((observable, previous, text) -> {
            if (!syncing) {
                filter.textProperty().set(text == null ? "" : text.strip());
            }
        });
        // The search text can also be cleared from outside (the chip of the active filters).
        filter.textProperty().addListener((observable, previous, text) -> {
            if (!java.util.Objects.equals(search.getText(), text)) {
                syncing = true;
                try {
                    search.setText(text == null ? "" : text);
                } finally {
                    syncing = false;
                }
            }
        });

        Label title = new Label(messages.get("filters.panel.title"));
        title.getStyleClass().add("uk-card-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        IconButton fold = new IconButton(Icon.PANEL_RIGHT, messages.get("panel.right.collapse"));
        fold.setOnAction(event -> collapse.run());
        HBox header = new HBox(8, title, spacer, fold);
        header.setAlignment(Pos.CENTER_LEFT);

        Button clear = new Button(messages.get("filters.chip.clearAll"));
        clear.setOnAction(event -> clearAll.run());

        root.getChildren().addAll(header,
                section(messages.get("filters.currency"), currency),
                section(messages.get("filters.panel.range"), range),
                section(messages.get("filters.panel.dates"), dates),
                section(messages.get("filters.panel.search"), search),
                clear, movementSection);
        root.getStyleClass().addAll("uk-side-panel", "arqueo-filter-panel");
        root.setPrefWidth(WIDTH);
        // Narrower than this the two date pickers would cut the dates.
        root.setMinWidth(MIN_WIDTH);

        filter.rangeKindProperty().addListener((observable, previous, kind) -> showRange());
        filter.fromProperty().addListener((observable, previous, from) -> showRange());
        filter.toProperty().addListener((observable, previous, to) -> showRange());
        filter.currencyProperty().addListener((observable, previous, chosen) -> showCurrency());
        refreshCurrencies();
        showRange();
    }

    public Region root() {
        return root;
    }

    /** Shows the currencies the filter knows now; the box is disabled when there are none. */
    public void refreshCurrencies() {
        syncing = true;
        try {
            currency.getItems().setAll(filter.availableCurrencies());
            currency.setDisable(currency.getItems().isEmpty());
        } finally {
            syncing = false;
        }
        showCurrency();
    }

    private static VBox section(String caption, javafx.scene.Node content) {
        Label label = new Label(caption);
        label.getStyleClass().add("uk-muted");
        return new VBox(4, label, content);
    }

    private void showCurrency() {
        syncing = true;
        try {
            currency.setValue(filter.currencyProperty().get());
        } finally {
            syncing = false;
        }
    }

    private void showRange() {
        syncing = true;
        try {
            dates.fromProperty().set(filter.fromProperty().get());
            dates.toProperty().set(filter.toProperty().get());
            RangeKind kind = filter.rangeKindProperty().get();
            if (kind == RangeKind.CUSTOM) {
                range.clearSelection();
            } else {
                range.setSelected(kind);
            }
        } finally {
            syncing = false;
        }
    }

    private void datesEdited() {
        if (!syncing) {
            filter.setCustom(dates.fromProperty().get(), dates.toProperty().get());
        }
    }

    private static String rangeKey(RangeKind kind) {
        return switch (kind) {
            case LAST_30_DAYS -> "filters.range.last30Days";
            case THIS_MONTH -> "filters.range.thisMonth";
            case YEAR_TO_DATE -> "filters.range.yearToDate";
            case ALL -> "filters.range.all";
            case CUSTOM -> throw new IllegalArgumentException("CUSTOM has no shortcut");
        };
    }
}
