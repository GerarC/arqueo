package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.DashboardFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.DashboardFilter.RangeKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.molecule.DateRangePicker;
import io.github.gerarc.arqueo.uikit.component.molecule.SearchField;
import io.github.gerarc.arqueo.uikit.component.molecule.SegmentedToggle;
import java.util.Currency;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.util.StringConverter;

/**
 * The filter controls of the top bar: currency, range shortcuts, from and to dates, search text. It edits the
 * {@link DashboardFilter} and shows its state; the views listen to the filter, not to these controls.
 */
public final class FilterBarController {

    private static final List<RangeKind> SHORTCUTS = List.of(RangeKind.LAST_30_DAYS, RangeKind.THIS_MONTH,
            RangeKind.YEAR_TO_DATE, RangeKind.ALL);

    private final DashboardFilter filter;
    private final ComboBox<Currency> currency = new ComboBox<>();
    private final SegmentedToggle<RangeKind> range;
    private final DateRangePicker dates;
    private final SearchField search;
    private final HBox root;
    /** True while the controls are being set from the filter, so that they do not write back. */
    private boolean syncing;

    public FilterBarController(Messages messages, DashboardFilter filter) {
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
        dates.fromProperty().addListener((observable, previous, from) -> datesEdited());
        dates.toProperty().addListener((observable, previous, to) -> datesEdited());

        search = new SearchField(messages.get("filters.search.prompt"));
        search.setText(filter.textProperty().get());
        search.debouncedTextProperty().addListener((observable, previous, text) -> {
            if (!syncing) {
                filter.textProperty().set(text == null ? "" : text.strip());
            }
        });

        root = new HBox(8, currency, range, dates, search);
        root.setAlignment(Pos.CENTER_LEFT);
        root.getStyleClass().add("arqueo-filter-bar");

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
