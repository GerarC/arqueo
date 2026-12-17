package io.github.gerarc.arqueo.uikit.component.molecule.utils.constants;

import io.github.gerarc.arqueo.uikit.component.molecule.SearchField;
import javafx.util.Duration;

/** Constants of {@link SearchField}. */
public final class SearchFieldConstants {

    private SearchFieldConstants() {
    }

    public static final Duration DEFAULT_DELAY = Duration.millis(300);
    public static final String STYLE_CLASS = "uk-search-field";
    public static final String CLEAR_CLASS = "uk-field-clear";
    public static final double ICON_SIZE = 16;
    public static final double CLEAR_ICON_SIZE = 12;
    public static final int MIN_COLUMNS = 12;
    /** Characters of room for the magnifier and the clear button. */
    public static final int PROMPT_PADDING = 6;
}
