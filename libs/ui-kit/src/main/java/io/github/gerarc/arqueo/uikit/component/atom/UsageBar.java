package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Pos;
import javafx.scene.AccessibleRole;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.UsageBarConstants.FILL_CLASS;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.UsageBarConstants.TRACK_CLASS;

/**
 * A thin bar that shows how much of a limit is used. The fill covers the {@code fraction} of the track (0 to 1; a
 * larger value fills the track, a negative or missing one leaves it empty) and takes the colour of its {@link Tone}.
 * Both can change afterwards, and the fill follows the width of the track, so resizing needs no extra work. The bar
 * says nothing to a screen reader by itself: pass a description such as "72% of the budget used".
 */
public final class UsageBar extends StackPane {

    private final DoubleProperty fraction = new SimpleDoubleProperty(this, "fraction");
    private final ObjectProperty<Tone> tone = new SimpleObjectProperty<>(this, "tone");

    public UsageBar(double fraction, Tone tone) {
        this(fraction, tone, null);
    }

    /** @param description what the bar shows, read by screen readers (already translated); may be null */
    public UsageBar(double fraction, Tone tone, String description) {
        getStyleClass().add(TRACK_CLASS);
        setAlignment(Pos.CENTER_LEFT);
        setAccessibleRole(AccessibleRole.PROGRESS_INDICATOR);
        if (description != null) {
            setAccessibleText(description);
        }
        Region fill = new Region();
        fill.getStyleClass().add(FILL_CLASS);
        fill.setMaxWidth(Region.USE_PREF_SIZE);
        this.tone.addListener((observable, previous, current) -> Tone.applyTo(fill, current));
        fill.prefWidthProperty().bind(Bindings.createDoubleBinding(
                () -> getWidth() * clamp(this.fraction.get()), widthProperty(), this.fraction));
        this.fraction.set(fraction);
        this.tone.set(tone);
        getChildren().add(fill);
    }

    public DoubleProperty fractionProperty() {
        return fraction;
    }

    public ObjectProperty<Tone> toneProperty() {
        return tone;
    }

    public void setFraction(double value) {
        fraction.set(value);
    }

    public void setTone(Tone value) {
        tone.set(value);
    }

    private static double clamp(double value) {
        return Double.isNaN(value) ? 0 : Math.max(0, Math.min(1, value));
    }
}
