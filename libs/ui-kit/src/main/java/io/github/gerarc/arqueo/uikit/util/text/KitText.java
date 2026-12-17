package io.github.gerarc.arqueo.uikit.util.text;

/**
 * The few texts the kit itself has to show or announce (the name of a close button, the label of a progress
 * placeholder). The application replaces them with translated ones through {@link KitTexts#use}; the English
 * fallback only keeps a stand-alone kit usable.
 */
public enum KitText {
    CLOSE("Close"),
    CLEAR("Clear"),
    CLEAR_SEARCH("Clear search"),
    LOADING("Loading"),
    SHOW_ALL("Show all"),
    LEGEND_HINT("Click to hide or show it, double-click to show only this one"),
    LEGEND_HIDDEN("hidden"),
    REQUIRED("required"),
    RANGE_ORDER("The end date is before the start date"),
    RANGE_PRESETS("Quick ranges"),
    THIS_MONTH("This month"),
    LAST_MONTH("Last month"),
    THIS_YEAR("This year"),
    LAST_30_DAYS("Last 30 days"),
    LAST_YEAR("Last year"),
    OK("OK"),
    SAVE("Save"),
    CANCEL("Cancel"),
    RESULTS("Results"),
    COPY_ROW("Copy row"),
    ROWS("Rows"),
    RETRY("Retry"),
    EXPAND_ALL("Expand all"),
    COLLAPSE_ALL("Collapse all"),
    HEAT_LESS("Less"),
    HEAT_MORE("More"),
    NO_DATA("No data"),
    CHART_HINT("Use the arrow keys to read the values"),
    DROP_REJECTED("This kind of file is not accepted");

    private final String fallback;

    KitText(String fallback) {
        this.fallback = fallback;
    }

    String fallback() {
        return fallback;
    }
}
