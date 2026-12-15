package io.github.gerarc.arqueo.uikit.theme;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * A colour theme: a stable id, whether it is built over the dark AtlantaFX base, the name to show when it is not one of
 * the built-in themes (those are translated by the application), and where its stylesheet is. The built-in themes are
 * constants here; others are added with {@link ThemeManager#registerTheme}. Two themes are equal when their ids are.
 */
public final class ThemeVariant {

    public static final ThemeVariant ROSE_PINE = builtIn("rose-pine", true, "rose-pine.css");
    public static final ThemeVariant ROSE_PINE_MOON = builtIn("rose-pine-moon", true, "rose-pine-moon.css");
    public static final ThemeVariant ROSE_PINE_DAWN = builtIn("rose-pine-dawn", false, "rose-pine-dawn.css");

    private final String id;
    private final boolean dark;
    private final Optional<String> label;
    private final Supplier<String> stylesheetUrl;

    ThemeVariant(String id, boolean dark, Optional<String> label, Supplier<String> stylesheetUrl) {
        this.id = Objects.requireNonNull(id, "id");
        this.dark = dark;
        this.label = Objects.requireNonNull(label, "label");
        this.stylesheetUrl = Objects.requireNonNull(stylesheetUrl, "stylesheetUrl");
    }

    private static ThemeVariant builtIn(String id, boolean dark, String resource) {
        return new ThemeVariant(id, dark, Optional.empty(), () -> Objects
                .requireNonNull(ThemeVariant.class.getResource(resource), resource).toExternalForm());
    }

    /** Stable identifier, safe to persist. */
    public String id() {
        return id;
    }

    /** Whether the theme is built over the dark AtlantaFX base. */
    public boolean dark() {
        return dark;
    }

    /** The name to show for a theme that is not built in; empty for the built-in ones. */
    public Optional<String> label() {
        return label;
    }

    /** Where the stylesheet is, as a URL. */
    String stylesheetUrl() {
        return stylesheetUrl.get();
    }

    /** The theme with that id, or {@link #ROSE_PINE} when the id is null or unknown. */
    public static ThemeVariant fromId(String id) {
        return ThemeManager.instance().find(id).orElse(ROSE_PINE);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ThemeVariant variant && variant.id.equals(id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id;
    }
}
