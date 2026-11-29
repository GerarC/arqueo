package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * The filters of the top bar that the views obey: currency, date range and search text. It is plain state: the views
 * (and the bar that edits it) listen to it. A listener added with {@link #addChangeListener(Runnable)} runs once per
 * user change, even when a change moves several properties (choosing a range sets its kind and both dates).
 */
public final class DashboardFilter {

    /** The shortcut a range comes from; {@link #CUSTOM} when the dates were typed or picked. */
    public enum RangeKind { LAST_30_DAYS, THIS_MONTH, YEAR_TO_DATE, ALL, CUSTOM }

    /** Stand-in for an open start in {@link #toDateRange()} (the domain range has no open ends). */
    public static final LocalDate EARLIEST = LocalDate.of(1900, 1, 1);
    /** Stand-in for an open end in {@link #toDateRange()}. */
    public static final LocalDate LATEST = LocalDate.of(9999, 12, 31);

    private static final String COP = "COP";

    private final Clock clock;
    private final ObjectProperty<Currency> currency = new SimpleObjectProperty<>(this, "currency");
    private final ObjectProperty<RangeKind> rangeKind = new SimpleObjectProperty<>(this, "rangeKind");
    private final ObjectProperty<LocalDate> from = new SimpleObjectProperty<>(this, "from");
    private final ObjectProperty<LocalDate> to = new SimpleObjectProperty<>(this, "to");
    private final StringProperty text = new SimpleStringProperty(this, "text", "");
    private final ObjectProperty<Set<TransactionType>> types = new SimpleObjectProperty<>(this, "types", Set.of());
    private final ObjectProperty<BigDecimal> minAmount = new SimpleObjectProperty<>(this, "minAmount");
    private final ObjectProperty<BigDecimal> maxAmount = new SimpleObjectProperty<>(this, "maxAmount");
    private final BooleanProperty excludeInternal = new SimpleBooleanProperty(this, "excludeInternal", false);
    private final BooleanProperty anomaliesOnly = new SimpleBooleanProperty(this, "anomaliesOnly", false);
    private final List<Runnable> listeners = new ArrayList<>();
    private List<Currency> available = List.of();
    private boolean batching;
    private boolean dirty;

    /** Starts on the current year up to today, with no text and no currency. */
    public DashboardFilter(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
        apply(RangeKind.YEAR_TO_DATE);
        currency.addListener((observable, previous, current) -> changed());
        rangeKind.addListener((observable, previous, current) -> changed());
        from.addListener((observable, previous, current) -> changed());
        to.addListener((observable, previous, current) -> changed());
        text.addListener((observable, previous, current) -> changed());
        types.addListener((observable, previous, current) -> changed());
        minAmount.addListener((observable, previous, current) -> changed());
        maxAmount.addListener((observable, previous, current) -> changed());
        excludeInternal.addListener((observable, previous, current) -> changed());
        anomaliesOnly.addListener((observable, previous, current) -> changed());
    }

    /** The types the movements tables keep; an empty set keeps every type. */
    public ObjectProperty<Set<TransactionType>> typesProperty() {
        return types;
    }

    public ObjectProperty<BigDecimal> minAmountProperty() {
        return minAmount;
    }

    public ObjectProperty<BigDecimal> maxAmountProperty() {
        return maxAmount;
    }

    public BooleanProperty excludeInternalProperty() {
        return excludeInternal;
    }

    public BooleanProperty anomaliesOnlyProperty() {
        return anomaliesOnly;
    }

    /** The filters of the movements tables as one value. */
    public MovementExtras movementExtras() {
        return new MovementExtras(types.get(), Optional.ofNullable(minAmount.get()),
                Optional.ofNullable(maxAmount.get()), excludeInternal.get(), anomaliesOnly.get());
    }

    /** Sets the filters of the movements tables in one change (the views are told once). */
    public void setMovementExtras(MovementExtras extras) {
        batch(() -> {
            types.set(extras.types());
            minAmount.set(extras.minAmount().orElse(null));
            maxAmount.set(extras.maxAmount().orElse(null));
            excludeInternal.set(extras.excludeInternal());
            anomaliesOnly.set(extras.anomaliesOnly());
        });
    }

    public ObjectProperty<Currency> currencyProperty() {
        return currency;
    }

    public ObjectProperty<RangeKind> rangeKindProperty() {
        return rangeKind;
    }

    public ObjectProperty<LocalDate> fromProperty() {
        return from;
    }

    public ObjectProperty<LocalDate> toProperty() {
        return to;
    }

    public StringProperty textProperty() {
        return text;
    }

    /** The currencies the data has; shown in the bar. */
    public List<Currency> availableCurrencies() {
        return available;
    }

    /** Chooses a shortcut range and computes its dates from the clock; CUSTOM keeps the dates as they are. */
    public void select(RangeKind kind) {
        Objects.requireNonNull(kind, "kind");
        batch(() -> apply(kind));
    }

    /** Switches to CUSTOM with these dates; null means an open end. */
    public void setCustom(LocalDate customFrom, LocalDate customTo) {
        batch(() -> {
            rangeKind.set(RangeKind.CUSTOM);
            from.set(customFrom);
            to.set(customTo);
        });
    }

    /**
     * Tells which currencies exist. The current one is kept when still available; otherwise COP when present, else the
     * first one, else none.
     */
    public void setAvailableCurrencies(List<Currency> currencies) {
        available = List.copyOf(currencies);
        Currency keep = currency.get();
        Currency next;
        if (keep != null && available.contains(keep)) {
            next = keep;
        } else {
            next = available.stream().filter(candidate -> COP.equals(candidate.getCurrencyCode())).findFirst()
                    .orElse(available.isEmpty() ? null : available.get(0));
        }
        currency.set(next);
    }

    /**
     * The range as the movement and balance queries take it. The domain range has no open ends, so an open start is
     * {@link #EARLIEST} and an open end is {@link #LATEST}; dates typed in the wrong order are swapped.
     */
    public DateRange toDateRange() {
        LocalDate start = from.get() == null ? EARLIEST : from.get();
        LocalDate end = to.get() == null ? LATEST : to.get();
        return start.isAfter(end) ? new DateRange(end, start) : new DateRange(start, end);
    }

    /** Runs the listener once after every user change. */
    public void addChangeListener(Runnable listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    private void apply(RangeKind kind) {
        LocalDate today = LocalDate.now(clock);
        rangeKind.set(kind);
        switch (kind) {
            case LAST_30_DAYS -> setDates(today.minusDays(29), today);
            case THIS_MONTH -> setDates(today.withDayOfMonth(1), today);
            case YEAR_TO_DATE -> setDates(today.withDayOfYear(1), today);
            case ALL -> setDates(null, null);
            case CUSTOM -> { }
        }
    }

    private void setDates(LocalDate start, LocalDate end) {
        from.set(start);
        to.set(end);
    }

    private void batch(Runnable change) {
        boolean outer = batching;
        batching = true;
        try {
            change.run();
        } finally {
            batching = outer;
        }
        if (!outer && dirty) {
            dirty = false;
            listeners.forEach(Runnable::run);
        }
    }

    private void changed() {
        dirty = true;
        if (!batching) {
            batch(() -> { });
        }
    }
}
