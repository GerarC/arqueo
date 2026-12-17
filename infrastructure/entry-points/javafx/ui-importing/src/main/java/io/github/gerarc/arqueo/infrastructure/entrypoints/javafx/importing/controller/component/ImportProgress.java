package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.molecule.ProgressRow;
import javafx.scene.layout.HBox;

/** The progress of an import ("n of m files"); its bar is hidden while no import runs. */
public final class ImportProgress extends ProgressRow {

    private final Messages messages;
    private int done;
    private int expected;

    public ImportProgress(Messages messages) {
        this.messages = messages;
        bar().setVisible(false);
        HBox.setHgrow(this, javafx.scene.layout.Priority.ALWAYS);
    }

    public void start(int total) {
        done = 0;
        expected = total;
        bar().setVisible(true);
        show(total == 0 ? 1 : 0, messages.get("import.progress", "0", String.valueOf(total)));
    }

    public void advance() {
        done++;
        show(expected == 0 ? 1 : (double) done / expected,
                messages.get("import.progress", String.valueOf(done), String.valueOf(expected)));
    }

    public void stop() {
        bar().setVisible(false);
        show(0, "");
    }
}
