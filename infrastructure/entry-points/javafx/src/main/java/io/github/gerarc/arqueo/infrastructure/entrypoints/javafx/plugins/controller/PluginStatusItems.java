package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.controller;

import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.status.model.BoundStatusItem;
import io.github.gerarc.arqueo.pluginapi.domain.status.model.StatusTone;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.application.Platform;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.Map;

/**
 * The status items plugins contributed, as badges. Each query runs off the UI thread with the scopes of its plugin; a
 * failed query shows the label alone, so one plugin cannot break the window.
 */
public final class PluginStatusItems {

    private static final System.Logger LOG = System.getLogger(PluginStatusItems.class.getName());

    private final HBox box = new HBox(6);

    public HBox root() {
        return box;
    }

    public void show(List<BoundStatusItem> items) {
        box.getChildren().clear();
        for (BoundStatusItem bound : items) {
            Badge badge = new Badge(bound.item().label(), tone(bound.item().tone()));
            box.getChildren().add(badge);
            if (bound.data() != null && bound.item().query().isPresent()) {
                Thread.ofVirtual().start(() -> {
                    String text = bound.item().label();
                    try {
                        DataRows rows = bound.data().apply(bound.item().query().get());
                        Map<String, Object> first = rows.rows().isEmpty() ? Map.of() : rows.rows().get(0);
                        Object value = first.get(bound.item().valueField());
                        if (value != null) {
                            text = bound.item().label() + " " + value;
                        }
                    } catch (RuntimeException e) {
                        LOG.log(System.Logger.Level.WARNING, "A plugin status item failed: " + bound.id(), e);
                    }
                    String shown = text;
                    Platform.runLater(() -> badge.setText(shown));
                });
            }
        }
    }

    private static Tone tone(StatusTone tone) {
        return switch (tone) {
            case NEUTRAL -> Tone.NEUTRAL;
            case GOOD -> Tone.SUCCESS;
            case WARNING -> Tone.WARNING;
            case DANGER -> Tone.DANGER;
        };
    }
}
