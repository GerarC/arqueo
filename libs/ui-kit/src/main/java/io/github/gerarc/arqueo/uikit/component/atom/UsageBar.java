package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Pos;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * A thin bar that shows how much of a limit is used. The fill covers the given fraction of the track (0 to 1; a
 * larger value fills the track) and takes the colour of its {@link Tone}. It is built once and follows the width of
 * the track, so resizing needs no extra work.
 */
public final class UsageBar extends StackPane {

    public UsageBar(double fraction, Tone tone) {
        getStyleClass().add("uk-usage-track");
        setAlignment(Pos.CENTER_LEFT);
        Region fill = new Region();
        fill.getStyleClass().add("uk-usage-fill");
        Tone.applyTo(fill, tone);
        fill.setMaxWidth(Region.USE_PREF_SIZE);
        fill.prefWidthProperty().bind(widthProperty().multiply(Math.max(0, Math.min(1, fraction))));
        getChildren().add(fill);
    }
}
