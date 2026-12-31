package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.geometry.Pos;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/** An on/off switch: a knob that sits at one side of a track, with the text that says the state beside it. */
public final class SwitchControl extends ToggleButton {

    public SwitchControl() {
        getStyleClass().add("uk-switch");
        Region knob = new Region();
        knob.getStyleClass().add("uk-switch-knob");
        StackPane track = new StackPane(knob);
        track.getStyleClass().add("uk-switch-track");
        StackPane.setAlignment(knob, Pos.CENTER_LEFT);
        selectedProperty().addListener((observable, previous, on) ->
                StackPane.setAlignment(knob, on ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT));
        setGraphic(track);
    }
}
