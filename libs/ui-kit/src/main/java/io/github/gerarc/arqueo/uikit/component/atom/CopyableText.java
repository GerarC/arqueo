package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/** A text followed by a copy button; the tooltip text of the button is supplied (translated) by the caller. */
public final class CopyableText extends HBox {

    private final Label label = new Label();

    public CopyableText(String text, String copyTooltip) {
        this(text, null, copyTooltip);
    }

    /** The button copies {@code copyValue} instead of the shown text (null: copy the shown text). */
    public CopyableText(String text, String copyValue, String copyTooltip) {
        super(4);
        setAlignment(Pos.CENTER_LEFT);
        label.setText(text);
        getChildren().addAll(label,
                new CopyIconButton(copyTooltip, copyValue == null ? label::getText : () -> copyValue));
    }

    public StringProperty textProperty() {
        return label.textProperty();
    }

    public String getText() {
        return label.getText();
    }

    public void setText(String text) {
        label.setText(text);
    }
}
