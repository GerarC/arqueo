package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.UnclassifiedFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.UnclassifiedVm;
import io.github.gerarc.arqueo.uikit.component.atom.AmountField;
import io.github.gerarc.arqueo.uikit.component.atom.DigitsField;
import io.github.gerarc.arqueo.uikit.component.atom.TextButton;
import io.github.gerarc.arqueo.uikit.component.molecule.DateRangePicker;
import io.github.gerarc.arqueo.uikit.component.molecule.FormRow;
import io.github.gerarc.arqueo.uikit.component.molecule.SearchField;
import io.github.gerarc.arqueo.uikit.util.convert.OptionConverter;
import java.util.Objects;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * The filters of the unclassified tab: the text with the same modes as a rule, the direction, the amount range, the
 * day of the month, the account, its institution and kind, the dates and "repeated descriptions only". Every control
 * changes {@link #filterProperty()}; the account, institution and kind lists follow the movements that are shown.
 */
final class UnclassifiedFilterBar {

    private final Messages messages;
    private final EnumLabels labels;
    private final ObjectProperty<UnclassifiedFilter> filter = new SimpleObjectProperty<>(UnclassifiedFilter.none());
    private final SearchField text;
    private final ComboBox<MatchMode> mode = new ComboBox<>();
    private final ComboBox<RuleSign> sign = new ComboBox<>();
    private final ComboBox<Optional<UUID>> account = new ComboBox<>();
    private final ComboBox<Optional<String>> institution = new ComboBox<>();
    private final ComboBox<Optional<AccountKind>> kind = new ComboBox<>();
    private final AmountField min = new AmountField(null);
    private final AmountField max = new AmountField(null);
    private final DigitsField day = new DigitsField(2, "");
    private final DigitsField lastDay = new DigitsField(2, "");
    private final DateRangePicker dates;
    private final CheckBox repeated;
    private final VBox root = new VBox(S);
    private final Map<UUID, String> accountNames = new LinkedHashMap<>();
    private boolean updating;

    UnclassifiedFilterBar(Messages messages, EnumLabels labels, ClassificationMapper mapper) {
        this.messages = messages;
        this.labels = labels;
        text = new SearchField(messages.get("classification.filter.text.prompt"));
        mode.getItems().setAll(MatchMode.values());
        mode.setConverter(new OptionConverter<>(value -> value == null ? "" : mapper.mode(value)));
        mode.setValue(MatchMode.CONTAINS);
        sign.getItems().setAll(RuleSign.values());
        sign.setConverter(new OptionConverter<>(value -> value == null ? "" : mapper.sign(value)));
        sign.setValue(RuleSign.ANY);
        account.setConverter(new OptionConverter<>(value -> value.isEmpty() ? any()
                : accountNames.getOrDefault(value.get(), "")));
        institution.setConverter(new OptionConverter<>(value -> value.isEmpty() ? any()
                : labels.institution(value.get())));
        kind.setConverter(new OptionConverter<>(value -> value.isEmpty() ? any()
                : labels.accountKind(value.get())));
        dates = new DateRangePicker(messages.get("classification.filter.from"),
                messages.get("classification.filter.to"), messages.get("classification.filter.clear"));
        repeated = new CheckBox(messages.get("classification.filter.repeated"));
        setOptions(List.of());

        text.setPrefWidth(240);
        FlowPane fields = new FlowPane(S, S);
        fields.setAlignment(Pos.BOTTOM_LEFT);
        fields.getChildren().addAll(
                row("classification.filter.text", text), row("classification.filter.mode", mode),
                row("classification.filter.sign", sign), row("classification.filter.account", account),
                row("classification.filter.institution", institution), row("classification.filter.kind", kind),
                row("classification.filter.min", min), row("classification.filter.max", max),
                row("classification.filter.day", day), row("classification.filter.lastDay", lastDay),
                row("classification.filter.dates", dates));
        min.setPrefWidth(110);
        max.setPrefWidth(110);
        day.setPrefWidth(60);
        lastDay.setPrefWidth(60);
        TextButton clear = new TextButton(messages.get("classification.filter.clear"), this::clear);
        HBox extra = new HBox(S, repeated, clear);
        extra.setAlignment(Pos.CENTER_LEFT);
        root.getChildren().addAll(fields, extra);
        fields.prefWrapLengthProperty().bind(root.widthProperty());

        text.debouncedTextProperty().addListener((observable, previous, current) -> fire());
        List.of(mode, sign, account, institution, kind).forEach(box -> box.valueProperty()
                .addListener((observable, previous, current) -> fire()));
        List.of(min, max, day, lastDay).forEach(field -> field.textProperty()
                .addListener((observable, previous, current) -> fire()));
        dates.fromProperty().addListener((observable, previous, current) -> fire());
        dates.toProperty().addListener((observable, previous, current) -> fire());
        repeated.selectedProperty().addListener((observable, previous, current) -> fire());
    }

    /** Looks for this text, dropping every other filter. */
    void show(String description) {
        clear();
        text.setText(description);
    }

    Node node() {
        return root;
    }

    ObjectProperty<UnclassifiedFilter> filterProperty() {
        return filter;
    }

    /** Shows only the accounts, institutions and kinds that the movements have, keeping what was chosen if still there. */
    void setOptions(List<UnclassifiedVm> rows) {
        updating = true;
        try {
            accountNames.clear();
            rows.forEach(row -> accountNames.putIfAbsent(row.movement().accountId(), row.accountLabel()));
            refill(account, accountNames.keySet().stream().map(Optional::of).toList());
            refill(institution, rows.stream().map(row -> row.movement().institution()).distinct().sorted()
                    .map(Optional::of).toList());
            refill(kind, rows.stream().map(row -> row.movement().accountKind()).distinct().sorted()
                    .map(Optional::of).toList());
        } finally {
            updating = false;
        }
        fire();
    }

    private <T> void refill(ComboBox<Optional<T>> box, List<Optional<T>> options) {
        Optional<T> chosen = Objects.requireNonNullElse(box.getValue(), Optional.<T>empty());
        box.getItems().setAll(java.util.stream.Stream.concat(java.util.stream.Stream.of(Optional.<T>empty()),
                options.stream()).toList());
        box.setValue(box.getItems().contains(chosen) ? chosen : Optional.empty());
    }

    private void clear() {
        updating = true;
        try {
            text.clearNow();
            mode.setValue(MatchMode.CONTAINS);
            sign.setValue(RuleSign.ANY);
            account.setValue(Optional.empty());
            institution.setValue(Optional.empty());
            kind.setValue(Optional.empty());
            min.setText("");
            max.setText("");
            day.setText("");
            lastDay.setText("");
            dates.clear();
            repeated.setSelected(false);
        } finally {
            updating = false;
        }
        fire();
    }

    private void fire() {
        if (updating) {
            return;
        }
        filter.set(new UnclassifiedFilter(text.debouncedTextProperty().get() == null ? ""
                : text.debouncedTextProperty().get().strip(), mode.getValue(), sign.getValue(), min.amount(),
                max.amount(), orEmpty(account), orEmpty(kind), orEmpty(institution),
                Optional.ofNullable(dates.fromProperty().get()), Optional.ofNullable(dates.toProperty().get()),
                number(day), repeated.isSelected(), number(lastDay)));
    }

    private static Optional<Integer> number(DigitsField field) {
        return field.value().isPresent() ? Optional.of(field.value().getAsInt()) : Optional.empty();
    }

    private static <T> Optional<T> orEmpty(ComboBox<Optional<T>> box) {
        return Objects.requireNonNullElse(box.getValue(), Optional.<T>empty());
    }

    private String any() {
        return messages.get("classification.filter.any");
    }

    private FormRow row(String labelKey, Node field) {
        return new FormRow(messages.get(labelKey), field);
    }
}
