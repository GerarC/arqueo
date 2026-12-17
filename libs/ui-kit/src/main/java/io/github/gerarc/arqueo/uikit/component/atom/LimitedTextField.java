package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

/** A text field that stops taking characters at a given length (a name, a pattern). */
public final class LimitedTextField extends TextField {

    public LimitedTextField(int maxLength, String initial) {
        super(initial == null ? "" : initial);
        setTextFormatter(new TextFormatter<String>(
                change -> change.getControlNewText().length() <= maxLength ? change : null));
    }
}
