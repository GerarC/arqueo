package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XS;

/**
 * A key figure: a small muted label above a large value. The value can be split into a whole part and a smaller,
 * lighter fraction (cents), and an optional node such as a {@link DeltaChip} sits at the end of the label line.
 * All texts are already formatted and translated by the caller.
 */
public final class Figure extends VBox {

    private final Label label = new Label();
    private final Label whole = new Label();
    private final Label fraction = new Label();
    private final HBox valueLine = new HBox(XS);
    private final HBox labelLine = new HBox(S);
    private Node trailing;

    public Figure(String labelText, String wholeText, String fractionText) {
        super(XS);
        getStyleClass().add("uk-figure");
        label.getStyleClass().addAll("uk-muted", "uk-text-label");
        whole.getStyleClass().add("uk-figure-value");
        fraction.getStyleClass().add("uk-figure-fraction");
        valueLine.setAlignment(Pos.BASELINE_LEFT);
        valueLine.getChildren().add(whole);
        label.setText(labelText);
        whole.setText(wholeText);
        setFraction(fractionText);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        labelLine.setAlignment(Pos.CENTER_LEFT);
        labelLine.getChildren().addAll(label, spacer);
        getChildren().addAll(labelLine, valueLine);
    }

    public Figure(String labelText, String valueText) {
        this(labelText, valueText, null);
    }

    /** A smaller figure for tiles that sit side by side: the whole part and its fraction are one step smaller. */
    public Figure compact() {
        getStyleClass().add("uk-figure-compact");
        return this;
    }

    public StringProperty labelProperty() {
        return label.textProperty();
    }

    public StringProperty wholeProperty() {
        return whole.textProperty();
    }

    /** Sets the fraction shown after the whole part; null or empty hides it. */
    public void setFraction(String text) {
        boolean present = text != null && !text.isEmpty();
        fraction.setText(present ? text : "");
        valueLine.getChildren().remove(fraction);
        if (present) {
            valueLine.getChildren().add(1, fraction);
        }
    }

    /** Puts a node (typically a change chip) at the end of the label line; null removes the previous one. */
    public void setTrailing(Node node) {
        if (trailing != null) {
            labelLine.getChildren().remove(trailing);
        }
        trailing = node;
        if (node != null) {
            labelLine.getChildren().add(node);
        }
    }
}
