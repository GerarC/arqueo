package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model;

/** What the centre area shows: the selection of the tree, or one of the views of the global filter. */
public enum ViewMode {
    ACCOUNTS, SUMMARY, BEHAVIOUR, RECURRING, PROFILE, PLANNING, DOCUMENTS, RECONCILIATION, AUDIT,
    /** A view a plugin contributed; which one is on screen is {@code ViewSwitcher.plugin()}. Not a menu entry of its own. */
    PLUGIN;

    /** The application's own views, in menu order (every mode but {@link #PLUGIN}). */
    public static java.util.List<ViewMode> builtIn() {
        return java.util.Arrays.stream(values()).filter(mode -> mode != PLUGIN).toList();
    }
}
