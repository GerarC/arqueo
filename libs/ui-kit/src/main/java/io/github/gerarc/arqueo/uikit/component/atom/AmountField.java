package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

import java.math.BigDecimal;
import java.util.Optional;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.AmountFieldConstants.MAX_DECIMALS;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.AmountFieldConstants.MAX_INTEGER_DIGITS;

/**
 * A text field for a positive amount: digits with an optional decimal part, never a sign, a letter or a thousands
 * separator. It can be blank (no amount); the typed value is read with {@link #amount()}.
 */
public final class AmountField extends TextField {

    public AmountField(BigDecimal initial) {
        this(initial, MAX_DECIMALS);
    }

    /** A field that takes at most {@code maxDecimals} decimals (2 for money of a currency with cents). */
    public AmountField(BigDecimal initial, int maxDecimals) {
        super(initial == null ? "" : initial.toPlainString());
        String pattern = "\\d{0," + MAX_INTEGER_DIGITS + "}([.]\\d{0," + maxDecimals + "})?";
        setTextFormatter(new TextFormatter<String>(change -> change.getControlNewText().matches(pattern) ? change : null));
    }

    /** The amount typed; empty while the field is blank or holds only a point. */
    public Optional<BigDecimal> amount() {
        String text = getText() == null ? "" : getText().strip();
        try {
            return text.isEmpty() ? Optional.empty() : Optional.of(new BigDecimal(text));
        } catch (NumberFormatException _) {
            return Optional.empty();
        }
    }
}
