package io.github.gerarc.arqueo.uikit.theme;

/** The available colour themes (ADR 0026): a stable id, whether the theme is dark and its stylesheet resource. */
public enum ThemeVariant {
    ROSE_PINE("rose-pine", true, "rose-pine.css"),
    ROSE_PINE_MOON("rose-pine-moon", true, "rose-pine-moon.css"),
    ROSE_PINE_DAWN("rose-pine-dawn", false, "rose-pine-dawn.css");

    private final String id;
    private final boolean dark;
    private final String stylesheet;

    ThemeVariant(String id, boolean dark, String stylesheet) {
        this.id = id;
        this.dark = dark;
        this.stylesheet = stylesheet;
    }

    /** Stable identifier, safe to persist. */
    public String id() {
        return id;
    }

    /** Whether the theme is built over the dark AtlantaFX base. */
    public boolean dark() {
        return dark;
    }

    /** Resource name of the stylesheet, next to {@code tokens.css}. */
    public String stylesheet() {
        return stylesheet;
    }

    /** The variant with that id, or {@link #ROSE_PINE} when the id is null or unknown. */
    public static ThemeVariant fromId(String id) {
        for (ThemeVariant variant : values()) {
            if (variant.id.equals(id)) {
                return variant;
            }
        }
        return ROSE_PINE;
    }
}
