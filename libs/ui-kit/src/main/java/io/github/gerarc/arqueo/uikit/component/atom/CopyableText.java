package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.CopyableTextConstants.SPACING;

/** A text followed by a copy button; the tooltip text of the button is supplied (translated) by the caller. */
public final class CopyableText extends HBox {

    private final Label label = new Label();
    private final StringProperty copyValue = new SimpleStringProperty(this, "copyValue");

    public CopyableText(String text, String copyTooltip) {
        this(text, null, copyTooltip);
    }

    /** The button copies {@code copyValue} instead of the shown text (null: copy the shown text). */
    public CopyableText(String text, String copyValue, String copyTooltip) {
        super(SPACING);
        setAlignment(Pos.CENTER_LEFT);
        label.setText(text);
        this.copyValue.set(copyValue);
        getChildren().addAll(label, new CopyIconButton(copyTooltip,
                () -> this.copyValue.get() == null ? label.getText() : this.copyValue.get()));
    }

    public StringProperty textProperty() {
        return label.textProperty();
    }

    public String getText() {
        return label.getText();
    }

    /** Shows another text; the button then copies it again, whatever it copied before. */
    public void setText(String text) {
        label.setText(text);
        copyValue.set(null);
    }

    /** Shows a text and makes the button copy another value (null: copy the shown text). */
    public void setText(String text, String valueToCopy) {
        label.setText(text);
        copyValue.set(valueToCopy);
    }

    /** What the button copies instead of the shown text; null means the shown text. */
    public StringProperty copyValueProperty() {
        return copyValue;
    }
}
