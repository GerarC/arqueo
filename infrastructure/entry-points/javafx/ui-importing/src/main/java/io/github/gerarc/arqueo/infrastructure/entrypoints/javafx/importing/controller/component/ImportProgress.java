package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** The progress bar and its "n of m files" text; hidden while no import runs. */
public final class ImportProgress extends HBox {

    private final Messages messages;
    private final ProgressBar bar = new ProgressBar(0);
    private final Label text = new Label();
    private int done;
    private int expected;

    public ImportProgress(Messages messages) {
        super(S);
        this.messages = messages;
        setAlignment(Pos.CENTER_LEFT);
        bar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(bar, Priority.ALWAYS);
        bar.setVisible(false);
        text.getStyleClass().add("uk-muted");
        getChildren().addAll(bar, text);
        HBox.setHgrow(this, Priority.ALWAYS);
    }

    public void start(int total) {
        done = 0;
        expected = total;
        bar.setVisible(true);
        bar.setProgress(total == 0 ? 1 : 0);
        text.setText(messages.get("import.progress", "0", String.valueOf(total)));
    }

    public void advance() {
        done++;
        bar.setProgress(expected == 0 ? 1 : (double) done / expected);
        text.setText(messages.get("import.progress", String.valueOf(done), String.valueOf(expected)));
    }

    public void stop() {
        bar.setVisible(false);
        text.setText("");
    }
}
