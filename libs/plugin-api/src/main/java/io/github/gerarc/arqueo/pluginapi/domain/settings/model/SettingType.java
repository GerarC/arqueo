package io.github.gerarc.arqueo.pluginapi.domain.settings.model;

/** What kind of value a setting holds. */
public enum SettingType {
    /** Free text. */
    TEXT,
    /** A number (stored as text, as the user typed it). */
    NUMBER,
    /** On or off ({@code true} or {@code false}). */
    BOOLEAN,
    /** One of a fixed list of choices. */
    CHOICE
}
