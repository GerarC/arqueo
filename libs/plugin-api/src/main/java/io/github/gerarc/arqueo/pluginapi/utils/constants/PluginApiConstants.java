package io.github.gerarc.arqueo.pluginapi.utils.constants;

/** The contract between the application and its plugins. */
public final class PluginApiConstants {

    private PluginApiConstants() {
    }

    /**
     * Version of the plugin contract. It goes up whenever a change could break a plugin built for the previous one.
     */
    public static final String API_VERSION = "1";

    /** Manifest attribute with the version of the contract the plugin was built for. */
    public static final String ATTRIBUTE_API = "Arqueo-Plugin-Api";

    /** Manifest attribute with the name of the entry class (it implements {@code ArqueoPlugin}). */
    public static final String ATTRIBUTE_CLASS = "Arqueo-Plugin-Class";

    /** Manifest attribute with the display name of the plugin. */
    public static final String ATTRIBUTE_NAME = "Arqueo-Plugin-Name";

    /** Manifest attribute with the version of the plugin. */
    public static final String ATTRIBUTE_VERSION = "Arqueo-Plugin-Version";

    /** Manifest attribute with the permissions the plugin needs, separated by commas. */
    public static final String ATTRIBUTE_PERMISSIONS = "Arqueo-Plugin-Permissions";

    /** Kind of a contribution that adds a statement parser. */
    public static final String KIND_PARSER = "parser";

    /** Kind of a contribution that adds an action with an optional keyboard shortcut. */
    public static final String KIND_ACTION = "action";

    /** Kind of a contribution that adds a colour theme. */
    public static final String KIND_THEME = "theme";

    /** Kind of a contribution that adds a view to the desktop main area. */
    public static final String KIND_VIEW = "view";

    /** The colours every theme gives, as {@code #rrggbb}. */
    public static final java.util.List<String> THEME_REQUIRED_COLOURS = java.util.List.of("background", "surface",
            "overlay", "highlightLow", "highlightMed", "highlightHigh", "muted", "subtle", "text", "accent", "success",
            "warning", "danger");

    /** Up to six chart colours, {@code chart1} to {@code chart6}; without any the chart uses the role colours. */
    public static final java.util.List<String> THEME_CHART_COLOURS = java.util.List.of("chart1", "chart2", "chart3",
            "chart4", "chart5", "chart6");

    /** The format of a theme colour. */
    public static final java.util.regex.Pattern THEME_COLOUR = java.util.regex.Pattern.compile("#[0-9a-fA-F]{6}");
}
