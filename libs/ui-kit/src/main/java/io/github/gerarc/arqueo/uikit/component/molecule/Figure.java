package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import javafx.beans.binding.Bindings;
import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.FigureConstants.COMPACT_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.FigureConstants.FRACTION_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.FigureConstants.LABEL_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.FigureConstants.OPENABLE_MARK;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.FigureConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.FigureConstants.VALUE_CLASS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XS;

/**
 * A key figure: a small muted label above a large value. The value can be split into a whole part and a smaller,
 * lighter fraction (cents), and an optional node such as a delta chip sits at the end of the label line.
 * All texts are already formatted and translated by the caller. A screen reader reads the label, the whole part and
 * the fraction as one text.
 */
public final class Figure extends VBox {

    private final Label label = new MutedLabel("");
    private final Label whole = new Label();
    private final Label fraction = new Label();
    private final HBox labelLine = new HBox(S);
    private Node trailing;

    public Figure(String labelText, String wholeText, String fractionText) {
        super(XS);
        getStyleClass().add(STYLE_CLASS);
        label.getStyleClass().add(LABEL_CLASS);
        whole.getStyleClass().add(VALUE_CLASS);
        fraction.getStyleClass().add(FRACTION_CLASS);
        // A figure is never cut: the tile grows or the label above it shrinks first.
        whole.setMinWidth(USE_PREF_SIZE);
        fraction.setMinWidth(USE_PREF_SIZE);
        // The fraction is always in the line and takes no room while it is empty.
        fraction.visibleProperty().bind(fraction.textProperty().isNotEmpty());
        fraction.managedProperty().bind(fraction.visibleProperty());
        HBox valueLine = new HBox(XS, whole, fraction);
        valueLine.setAlignment(Pos.BASELINE_LEFT);
        label.setText(labelText);
        whole.setText(wholeText);
        setFraction(fractionText);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        labelLine.setAlignment(Pos.CENTER_LEFT);
        labelLine.getChildren().addAll(label, spacer);
        getChildren().addAll(labelLine, valueLine);
        accessibleTextProperty().bind(Bindings.createStringBinding(
                () -> (label.getText() + " " + whole.getText() + fraction.getText()).strip(),
                label.textProperty(), whole.textProperty(), fraction.textProperty()));
    }

    public Figure(String labelText, String valueText) {
        this(labelText, valueText, null);
    }

    /** A smaller figure for tiles that sit side by side: the whole part and its fraction are one step smaller. */
    public Figure compact() {
        getStyleClass().add(COMPACT_CLASS);
        return this;
    }

    public StringProperty labelProperty() {
        return label.textProperty();
    }

    public StringProperty wholeProperty() {
        return whole.textProperty();
    }

    public StringProperty fractionProperty() {
        return fraction.textProperty();
    }

    /** An arrow after the label: the figure leads somewhere, which a finger cannot find out by hovering. */
    public void markOpenable() {
        label.setText(label.getText() + OPENABLE_MARK);
    }

    /** Sets the fraction shown after the whole part; null or empty hides it. */
    public void setFraction(String text) {
        fraction.setText(text == null ? "" : text);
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
