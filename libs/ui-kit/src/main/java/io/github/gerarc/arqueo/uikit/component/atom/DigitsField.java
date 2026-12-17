package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

import java.util.OptionalInt;

/** A text field that takes digits only, up to a given count (a day of the month, a year). */
public final class DigitsField extends TextField {

    public DigitsField(int maxDigits, String initial) {
        super(initial == null ? "" : initial);
        setTextFormatter(new TextFormatter<String>(
                change -> change.getControlNewText().matches("\\d{0," + maxDigits + "}") ? change : null));
    }

    /** The number typed, or empty while the field is blank. */
    public OptionalInt value() {
        String text = getText() == null ? "" : getText().strip();
        return text.isEmpty() ? OptionalInt.empty() : OptionalInt.of(Integer.parseInt(text));
    }
}
