package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.LoadingRow;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import java.util.Objects;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.StatefulPaneConstants.LOADING_LINES;

/**
 * Shows one of four things in the same place: a loading placeholder, an empty message, an error banner, or the real
 * content. The content node is built once by the caller and only hidden while another state shows (it keeps its
 * scroll position, selection and data), so switching state never rebuilds it. Views call one {@code show...}
 * method per outcome of a presenter instead of each handling banners and placeholders themselves.
 */
public final class StatefulPane extends StackPane {

    private final Node content;
    private final LoadingRow loading = new LoadingRow(LOADING_LINES);
    private Node message;

    public StatefulPane(Node content) {
        this.content = Objects.requireNonNull(content, "content");
        getStyleClass().add("uk-stateful-pane");
        setAlignment(Pos.TOP_LEFT);
        getChildren().addAll(content, loading);
        showContent();
    }

    public void showLoading() {
        reveal(loading);
    }

    public void showContent() {
        reveal(content);
    }

    /** Shows a message that there is nothing to display, with a hint on what to do next (hint may be null). */
    public void showEmpty(String text, String hint) {
        reveal(replaceMessage(new EmptyState(text, hint)));
    }

    public void showError(String text) {
        reveal(replaceMessage(new Banner(Tone.DANGER, text)));
    }

    private Node replaceMessage(Node next) {
        if (message != null) {
            getChildren().remove(message);
        }
        message = next;
        getChildren().add(next);
        return next;
    }

    /** Makes exactly one child visible; hidden ones also leave the layout. */
    private void reveal(Node shown) {
        for (Node child : getChildren()) {
            boolean visible = child == shown;
            child.setVisible(visible);
            child.setManaged(visible);
        }
    }
}
