package io.github.gerarc.arqueo.uikit.theme;

import javafx.scene.Node;

/** The semantic colour of a component; the actual colours are design tokens in the kit stylesheet. */
public enum Tone {
    SUCCESS("uk-tone-success"),
    WARNING("uk-tone-warning"),
    DANGER("uk-tone-danger"),
    NEUTRAL("uk-tone-neutral"),
    INFO("uk-tone-info");

    private final String styleClass;

    Tone(String styleClass) {
        this.styleClass = styleClass;
    }

    /** The CSS style class that selects this tone. */
    public String styleClass() {
        return styleClass;
    }

    /** Replaces any tone style class of the node by the one of the given tone (null removes them all). */
    public static void applyTo(Node node, Tone tone) {
        for (Tone each : values()) {
            node.getStyleClass().remove(each.styleClass);
        }
        if (tone != null) {
            node.getStyleClass().add(tone.styleClass);
        }
    }
}
