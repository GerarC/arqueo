package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.utils;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.utils.constants.AuditViewsControllerConstants.GAP;

import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

/** One view: a scroll pane with a notice area, a loading line and the content. */
public final class Page {
    public final VBox notice = new VBox(6);
    public final Label loading = new Label();
    public final VBox content = new VBox(GAP);
    public final ScrollPane root;

    public Page() {
        loading.getStyleClass().add("uk-muted");
        VBox column = new VBox(GAP, notice, loading, content);
        column.getStyleClass().add("arqueo-summary-content");
        root = new ScrollPane(column);
        root.setFitToWidth(true);
        root.getStyleClass().add("arqueo-summary");
    }
}
