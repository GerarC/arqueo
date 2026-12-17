package io.github.gerarc.arqueo.uikit.component.molecule.utils.constants;

import io.github.gerarc.arqueo.uikit.component.molecule.FormRow;
import javafx.css.PseudoClass;

/** Constants of {@link FormRow}. */
public final class FormRowConstants {

    private FormRowConstants() {
    }

    public static final String STYLE_CLASS = "uk-form-row";
    public static final String LABEL_CLASS = "uk-text-label";
    public static final String REQUIRED_CLASS = "uk-required-mark";
    public static final String REQUIRED_MARK = "*";
    public static final String MESSAGE_CLASS = "uk-form-message";
    /** The message line keeps its height whether it shows a hint, an error or nothing, so the form never jumps. */
    public static final double MESSAGE_HEIGHT = 16;
    public static final PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");
}
