package io.github.gerarc.arqueo.example.utils.constants;

import java.util.Map;

/** Constants of the example plugin. Everything here is invented. */
public final class ExampleConstants {

    private ExampleConstants() {
    }

    public static final String PARSER_ID = "example-bank-demo";
    public static final String INSTITUTION_CODE = "example-bank";
    public static final String CURRENCY = "USD";

    /** First line of the made-up document this parser reads. */
    public static final String HEADER = "EXAMPLE BANK DEMO STATEMENT";
    public static final String LABEL_ACCOUNT = "Account ";
    public static final String LABEL_PERIOD = "Period ";
    public static final String LABEL_OPENING = "Opening balance ";
    public static final String LABEL_CLOSING = "Closing balance ";

    public static final String THEME_ID = "example.dusk";
    public static final String THEME_LABEL = "Dusk (example)";
    public static final String THEME_CSS_RESOURCE = "/example-dusk.css";

    public static final String ACTION_ID = "example.about";
    public static final String ACTION_TITLE = "Example plugin: show a notice";
    public static final String ACTION_SHORTCUT = "ctrl+alt+KeyE";

    public static final String SETTINGS_ID = "example.settings";
    public static final String SETTINGS_TITLE = "Example plugin";
    public static final String SETTING_GREETING = "greeting";
    public static final String SETTING_GREETING_LABEL = "Greeting";
    public static final String SETTING_GREETING_DEFAULT = "Hello";
    public static final String STATUS_ID = "example.status";
    public static final String STATUS_LABEL = "Example plugin on";

    public static final String VIEW_ID = "example.overview";
    public static final String VIEW_TITLE = "Example overview";

    public static final Map<String, String> DUSK_COLOURS = Map.ofEntries(
            Map.entry("background", "#14121f"), Map.entry("surface", "#1b1829"), Map.entry("overlay", "#252136"),
            Map.entry("highlightLow", "#1f1c2e"), Map.entry("highlightMed", "#3a3552"),
            Map.entry("highlightHigh", "#4d4769"), Map.entry("muted", "#6b6688"), Map.entry("subtle", "#9a95b8"),
            Map.entry("text", "#e6e2f7"), Map.entry("accent", "#7aa2f7"), Map.entry("success", "#73daca"),
            Map.entry("warning", "#e0af68"), Map.entry("danger", "#f7768e"), Map.entry("chart1", "#7aa2f7"),
            Map.entry("chart2", "#73daca"), Map.entry("chart3", "#e0af68"), Map.entry("chart4", "#f7768e"));

    /** The invented bank's brand name. */
    public static final String INSTITUTION_NAME = "Example Bank";

    /** The id of the card parser. */
    public static final String CARD_PARSER_ID = "example-bank-card";

    /** The line that identifies the made-up card statement. */
    public static final String CARD_HEADER = "EXAMPLE BANK CARD STATEMENT";
}
