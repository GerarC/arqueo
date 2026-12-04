package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.util.clipboard.Clipboards;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.shape.SVGPath;

import java.util.function.Supplier;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.CopyIconButtonConstants.COPY_ICON;

/** A small icon-only button that copies a text to the clipboard. */
public final class CopyIconButton extends Button {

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
