package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller;

import io.github.gerarc.arqueo.uikit.component.atom.TextButton;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.DashboardFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.RangeKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.molecule.CurrencyBox;
import io.github.gerarc.arqueo.uikit.component.molecule.PanelHeader;
import io.github.gerarc.arqueo.uikit.component.molecule.FormRow;
import io.github.gerarc.arqueo.uikit.component.molecule.DateRangePicker;
import io.github.gerarc.arqueo.uikit.component.molecule.SearchField;
import io.github.gerarc.arqueo.uikit.component.molecule.SegmentedToggle;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Currency;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.utils.constants.FilterPanelControllerConstants.*;

/**
 * The right panel of the window: the global filters (currency, range, dates and search text) one under another, with a
 * button that folds the panel. It edits the {@link DashboardFilter} and shows its state; the views listen to the filter,
 * not to these controls.
 */
public final class FilterPanelController {

    private final DashboardFilter filter;
    private final CurrencyBox currency;
    private final SegmentedToggle<RangeKind> range;
    private final DateRangePicker dates;
    private final SearchField search;
    private final VBox content = new VBox(12);
    /** The panel scrolls when its filters are taller than the window, instead of spilling over the bars around it. */
    private final ScrollPane root = new ScrollPane(content);
    /** True while the controls are being set from the filter, so that they do not write back. */
    private boolean syncing;

    /**
     * @param collapse what the fold button does
     * @param clearAll what the "clear all" button does (it also has to clear the scope, which lives in the tree)
     */
    public FilterPanelController(Messages messages, DashboardFilter filter, Runnable collapse, Runnable clearAll,
            Region movementSection) {
        this.filter = filter;
        currency = new CurrencyBox(messages.get("filters.currency"));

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

        PanelHeader header = new PanelHeader(messages.get("filters.panel.title"),
                messages.get("panel.right.collapse"), collapse);

        TextButton clear = new TextButton(messages.get("filters.chip.clearAll"), clearAll);

        content.getChildren().addAll(header,
                new FormRow(messages.get("filters.currency"), currency),
                new FormRow(messages.get("filters.panel.range"), range),
                new FormRow(messages.get("filters.panel.dates"), dates),
                new FormRow(messages.get("filters.panel.search"), search),
                clear, movementSection);
        content.getStyleClass().addAll("uk-side-panel", "arqueo-filter-panel");
        root.getStyleClass().add("uk-page-scroll");
        root.setFitToWidth(true);
        root.setFitToHeight(true);
        root.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setMinHeight(0);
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
