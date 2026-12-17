package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Label;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.function.Function;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.AmountLabelConstants.NEGATIVE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.AmountLabelConstants.POSITIVE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.AmountLabelConstants.SIGN_CLASSES;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.AmountLabelConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.AmountLabelConstants.ZERO_CLASS;

/**
 * Shows an amount with a caller-supplied formatter and marks it with the style class {@code uk-positive},
 * {@code uk-negative} or {@code uk-zero} (a missing value counts as zero and shows no text).
 *
 * <p>Colour is only a hint: the formatter must write the sign itself (a minus, a bracket), so that the sign does not
 * depend on seeing the colour.
 */
public final class AmountLabel extends Label {

    private final ObjectProperty<BigDecimal> value = new SimpleObjectProperty<>(this, "value");
    private final ObjectProperty<Function<BigDecimal, String>> formatter =
            new SimpleObjectProperty<>(this, "formatter");

    public AmountLabel(BigDecimal value, Function<BigDecimal, String> formatter) {
        getStyleClass().add(STYLE_CLASS);
        this.formatter.set(Objects.requireNonNull(formatter, "formatter"));
        this.value.addListener((observable, previous, current) -> refresh());
        this.formatter.addListener((observable, previous, current) -> refresh());
        this.value.set(value);
        refresh();
    }

    public ObjectProperty<BigDecimal> valueProperty() {
        return value;
    }

    public BigDecimal getValue() {
        return value.get();
    }

    public void setValue(BigDecimal amount) {
        value.set(amount);
    }

    public ObjectProperty<Function<BigDecimal, String>> formatterProperty() {
        return formatter;
    }

    private void refresh() {
        BigDecimal current = value.get();
        Function<BigDecimal, String> format = formatter.get();
        setText(current == null || format == null ? "" : format.apply(current));
        int sign = current == null ? 0 : current.signum();
        getStyleClass().removeAll(SIGN_CLASSES);
        getStyleClass().add(sign > 0 ? POSITIVE_CLASS : sign < 0 ? NEGATIVE_CLASS : ZERO_CLASS);
    }
}
