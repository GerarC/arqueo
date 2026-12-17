package io.github.gerarc.arqueo.uikit.component.atom;

import io.github.gerarc.arqueo.uikit.util.clipboard.Clipboards;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import javafx.animation.PauseTransition;

import java.util.function.Supplier;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.CopyIconButtonConstants.CONFIRMATION_TIME;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.CopyIconButtonConstants.ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.CopyIconButtonConstants.STYLE_CLASS;

/**
 * A small icon-only button that copies a text to the clipboard and shows a tick for a moment to confirm it. It is an
 * {@link IconButton}, so it takes keyboard focus and has the tooltip as its accessible name.
 */
public final class CopyIconButton extends IconButton {

    private final PauseTransition confirmation = new PauseTransition(CONFIRMATION_TIME);

    CopyIconButton(String tooltip, Supplier<String> source) {
        super(Icon.COPY, tooltip, STYLE_CLASS, ICON_SIZE);
        confirmation.setOnFinished(event -> setIcon(Icon.COPY));
        setOnAction(event -> {
            Clipboards.copy(source.get());
            setIcon(Icon.CHECK);
            confirmation.playFromStart();
        });
    }
}
