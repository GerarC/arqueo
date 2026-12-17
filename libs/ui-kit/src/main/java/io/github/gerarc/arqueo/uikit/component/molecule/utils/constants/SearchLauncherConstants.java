package io.github.gerarc.arqueo.uikit.component.molecule.utils.constants;

import io.github.gerarc.arqueo.uikit.component.molecule.SearchLauncher;
import javafx.css.PseudoClass;

/** Constants of {@link SearchLauncher}. */
public final class SearchLauncherConstants {

    private SearchLauncherConstants() {
    }

    public static final double ICON_SIZE = 16;
    public static final String STYLE_CLASS = "uk-search-launcher";
    public static final String KEYCAP_CLASS = "uk-keycap";
    public static final String CAPTION_CLASS = "uk-text-caption";
    /** Set while Enter or Space is held (the mouse press is the node's own {@code :pressed}). */
    public static final PseudoClass PRESSED = PseudoClass.getPseudoClass("uk-pressed");
    public static final String SHORTCUT_SEPARATOR = ", ";
}
