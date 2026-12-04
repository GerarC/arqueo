package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.component;

import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.binding.Bindings;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

/**
 * The skeleton shared by the report views: a scroll pane with a notice area, a loading line and the content. A view
 * fills the content and calls the state methods; it never touches the three areas directly.
 */
public final class ReportPage {
    private static final double GAP = 24;
    private static final double NOTICE_GAP = 6;

    private final VBox notice = new VBox(NOTICE_GAP);
    private final Label loading = new Label();
    private final VBox content = new VBox(GAP);
    private final ScrollPane root;

    public ReportPage() {
        loading.getStyleClass().add("uk-muted");
        // Empty areas take no room, so the content starts right under the toolbar.
        loading.managedProperty().bind(loading.textProperty().isNotEmpty());
        loading.visibleProperty().bind(loading.textProperty().isNotEmpty());
        notice.managedProperty().bind(Bindings.isNotEmpty(notice.getChildren()));
        notice.visibleProperty().bind(Bindings.isNotEmpty(notice.getChildren()));
        VBox column = new VBox(GAP, notice, loading, content);
        column.getStyleClass().add("arqueo-summary-content");
        root = new ScrollPane(column);
        root.setFitToWidth(true);
        root.getStyleClass().add("arqueo-summary");
    }

    public ScrollPane root() {
        return root;
    }

    /** The area the view fills with its cards. */
    public VBox content() {
        return content;
    }

    public void showLoading(String text) {
        loading.setText(text);
    }

    /** Ends loading and clears any notice, keeping the content. */
    public void ready() {
        loading.setText("");
        notice.getChildren().clear();
    }

    /** Replaces the content with a single node (an empty state). */
    public void showPlaceholder(Node node) {
        ready();
        content.getChildren().setAll(node);
    }

    /** Clears the content and shows a danger banner. */
    public void showError(String message) {
        loading.setText("");
        content.getChildren().clear();
        notice.getChildren().setAll(new Banner(Tone.DANGER, message));
    }
}
