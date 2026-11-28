package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.util.clipboard.Clipboards;
import java.util.function.Supplier;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.shape.SVGPath;

/** A small icon-only button that copies a text to the clipboard. */
final class CopyIconButton extends Button {

    private static final String COPY_ICON = "M16 1H4c-1.1 0-2 .9-2 2v14h2V3h12V1zm3 4H8c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h11"
            + "c1.1 0 2-.9 2-2V7c0-1.1-.9-2-2-2zm0 16H8V7h11v14z";

    CopyIconButton(String tooltip, Supplier<String> source) {
        SVGPath icon = new SVGPath();
        icon.setContent(COPY_ICON);
        icon.setScaleX(0.6);
        icon.setScaleY(0.6);
        icon.getStyleClass().add("uk-icon");
        setGraphic(icon);
        getStyleClass().add("uk-icon-button");
        setTooltip(new Tooltip(tooltip));
        setFocusTraversable(false);
        setOnAction(event -> Clipboards.copy(source.get()));
    }
}
