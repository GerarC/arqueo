package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Label;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.function.Function;

/**
 * Shows an amount with a caller-supplied formatter and marks it with the style class {@code uk-positive},
 * {@code uk-negative} or {@code uk-zero} (a missing value counts as zero and shows no text).
 */
public final class AmountLabel extends Label {

    private final ObjectProperty<BigDecimal> value = new SimpleObjectProperty<>(this, "value");
    private final ObjectProperty<Function<BigDecimal, String>> formatter =
            new SimpleObjectProperty<>(this, "formatter");

    public AmountLabel(BigDecimal value, Function<BigDecimal, String> formatter) {
        getStyleClass().add("uk-amount");
        this.formatter.set(Objects.requireNonNull(formatter, "formatter"));
        this.value.addListener((observable, previous, current) -> refresh());
        this.formatter.addListener((observable, previous, current) -> refresh());
        this.value.set(value);
        refresh();
    }

    public ObjectProperty<BigDecimal> valueProperty() {
        return value;
    }

    public ObjectProperty<Function<BigDecimal, String>> formatterProperty() {
        return formatter;
    }

    private void refresh() {
        BigDecimal current = value.get();
        Function<BigDecimal, String> format = formatter.get();
        setText(current == null || format == null ? "" : format.apply(current));
        int sign = current == null ? 0 : current.signum();
        getStyleClass().removeAll("uk-positive", "uk-negative", "uk-zero");
        getStyleClass().add(sign > 0 ? "uk-positive" : sign < 0 ? "uk-negative" : "uk-zero");
    }
}
