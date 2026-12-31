package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.utils.constants.CashFlowConstants.CASH_FLOW_TYPES;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.CategoryNames;
import io.github.gerarc.arqueo.uikit.component.atom.TextButton;
import io.github.gerarc.arqueo.uikit.util.node.Nodes;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.DashboardFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.MovementExtras;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.RangeKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.molecule.Chip;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;

import java.time.LocalDate;

/**
 * The strip under the top bar that lists what is narrowing the views (a range other than the default, a search text and
 * the selected account or institution), each as a chip that removes it, plus a button that removes them all. It is
 * empty (and not shown) when nothing narrows the views.
 */
public final class ActiveFiltersController {

    private final Messages messages;
    private final DisplayFormats formats;
    private final EnumLabels labels;
    private final CategoryNames categories;
    private final DashboardFilter filter;
    private final Runnable clearScope;
    private final FlowPane root = new FlowPane(8, 6);
    private final javafx.beans.property.SimpleIntegerProperty count = new javafx.beans.property.SimpleIntegerProperty();
    private String scopeText;

    /**
     * @param clearScope what removing the account or institution chip does (the selection lives in the tree)
     */
    public ActiveFiltersController(Messages messages, DisplayFormats formats, EnumLabels labels,
            CategoryNames categories, DashboardFilter filter, Runnable clearScope) {
        this.categories = categories;
        this.messages = messages;
        this.labels = labels;
        this.formats = formats;
        this.filter = filter;
        this.clearScope = clearScope;
        root.getStyleClass().add("arqueo-active-filters");
        filter.addChangeListener(this::refresh);
        refresh();
    }

    public FlowPane root() {
        return root;
    }

    /** Tells which account or institution limits the views, in words; null when none does. */
    public void setScope(String text) {
        this.scopeText = text;
        refresh();
    }

    private void refresh() {
        root.getChildren().clear();
        boolean any = false;
        if (scopeText != null) {
            root.getChildren().add(chip(scopeText, clearScope));
            any = true;
        }
        if (filter.rangeKindProperty().get() != RangeKind.YEAR_TO_DATE) {
            root.getChildren().add(chip(rangeText(), () -> filter.select(RangeKind.YEAR_TO_DATE)));
            any = true;
        }
        String text = filter.textProperty().get();
        if (text != null && !text.isBlank()) {
            root.getChildren().add(chip(messages.get("filters.chip.text", text), () -> filter.textProperty().set("")));
            any = true;
        }
        MovementExtras extras = filter.movementExtras();
        if (!extras.types().isEmpty()) {
            // The long list behind an income or spending figure reads better as what it leaves out.
            String names = extras.types().stream().map(labels::transactionType).sorted()
                    .collect(java.util.stream.Collectors.joining(", "));
            String label = extras.types().equals(CASH_FLOW_TYPES) ? messages.get("filters.chip.cashFlow")
                    : messages.get("filters.chip.type", names);
            root.getChildren().add(chip(label,
                    () -> filter.typesProperty().set(java.util.Set.of())));
            any = true;
        }
        if (extras.category().isPresent()) {
            root.getChildren().add(chip(messages.get("filters.chip.category",
                    categories.text(extras.category().get().categoryId())), () -> filter.categoryProperty().set(null)));
            any = true;
        }
        if (extras.minAmount().isPresent()) {
            root.getChildren().add(chip(messages.get("filters.chip.min", plain(extras.minAmount().get())),
                    () -> filter.minAmountProperty().set(null)));
            any = true;
        }
        if (extras.maxAmount().isPresent()) {
            root.getChildren().add(chip(messages.get("filters.chip.max", plain(extras.maxAmount().get())),
                    () -> filter.maxAmountProperty().set(null)));
            any = true;
        }
        if (extras.excludeInternal()) {
            root.getChildren().add(chip(messages.get("filters.chip.excludeInternal"),
                    () -> filter.excludeInternalProperty().set(false)));
            any = true;
        }
        if (extras.anomaliesOnly()) {
            root.getChildren().add(chip(messages.get("filters.chip.anomalies"),
                    () -> filter.anomaliesOnlyProperty().set(false)));
            any = true;
        }
        if (any) {
            TextButton clearAll = new TextButton(messages.get("filters.chip.clearAll"), this::clearAll);
            root.getChildren().addFirst(new Label(messages.get("filters.chip.active")));
            root.getChildren().add(clearAll);
        }
        Nodes.show(root, any);
        count.set((int) root.getChildren().stream().filter(Chip.class::isInstance).count());
    }

    /** How many filters narrow the views now (the badge of the collapsed filters panel shows it). */
    public javafx.beans.property.ReadOnlyIntegerProperty countProperty() {
        return count;
    }

    private static String plain(java.math.BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private Chip chip(String text, Runnable remove) {
        return new Chip(text, messages.get("filters.chip.remove"), remove);
    }

    private String rangeText() {
        return switch (filter.rangeKindProperty().get()) {
            case LAST_30_DAYS -> messages.get("filters.chip.range.last30");
            case THIS_MONTH -> messages.get("filters.chip.range.month");
            case ALL -> messages.get("filters.chip.range.all");
            case YEAR_TO_DATE -> messages.get("filters.chip.range.ytd");
            case CUSTOM -> messages.get("filters.chip.range.custom", date(filter.fromProperty().get()),
                    date(filter.toProperty().get()));
        };
    }

    private String date(LocalDate date) {
        return date == null ? "..." : formats.date(date);
    }

    /** Removes every filter: back to the current year, no search text and no account limit. */
    public void clearAll() {
        filter.select(RangeKind.YEAR_TO_DATE);
        filter.textProperty().set("");
        filter.setMovementExtras(MovementExtras.none());
        if (scopeText != null) {
            clearScope.run();
        }
    }
}
