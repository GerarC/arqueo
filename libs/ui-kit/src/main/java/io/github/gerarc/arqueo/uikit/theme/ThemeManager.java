package io.github.gerarc.arqueo.uikit.theme;

import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.scene.Scene;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.ThemeManagerConstants.TOKENS;

/** Keeps the registered scenes and switches the colour theme live. Use from the JavaFX thread. */
public final class ThemeManager {
    private static final ThemeManager INSTANCE = new ThemeManager();

    private final List<WeakReference<Scene>> scenes = new ArrayList<>();
    private final List<Consumer<ThemeVariant>> listeners = new ArrayList<>();
    private final List<ThemeVariant> themes = new ArrayList<>(
            List.of(ThemeVariant.ROSE_PINE, ThemeVariant.ROSE_PINE_MOON, ThemeVariant.ROSE_PINE_DAWN));
    private ThemeVariant current = ThemeVariant.ROSE_PINE;

    private ThemeManager() {
    }

    /** The application-wide manager. */
    public static ThemeManager instance() {
        return INSTANCE;
    }

    public ThemeVariant current() {
        return current;
    }

    /** Every theme that can be selected: the built-in ones first, then the registered ones in order. */
    public List<ThemeVariant> available() {
        return List.copyOf(themes);
    }

    /** The theme with that id, if there is one. */
    public Optional<ThemeVariant> find(String id) {
        return themes.stream().filter(theme -> theme.id().equals(id)).findFirst();
    }

    /**
     * Adds a theme built from a palette. Its stylesheet is written to a temporary file that is removed when the
     * application ends.
     *
     * @throws IllegalArgumentException when a theme with that id exists
     */
    public ThemeVariant registerTheme(String id, String label, boolean dark, ThemePalette palette) {
        return registerTheme(id, label, dark, palette, Optional.empty());
    }

    /**
     * Adds a theme built from a palette plus extra stylesheet text that is appended after the generated colours, so it
     * can restyle any component.
     *
     * @throws IllegalArgumentException when a theme with that id exists
     */
    // S5443: the JDK creates temporary files and folders readable by their owner only.
    @SuppressWarnings("java:S5443")
    public ThemeVariant registerTheme(String id, String label, boolean dark, ThemePalette palette,
            Optional<String> extraCss) {
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(extraCss, "extraCss");
        Objects.requireNonNull(palette, "palette");
        if (find(id).isPresent()) {
            throw new IllegalArgumentException("Two themes share the id " + id);
        }
        try {
            Path file = Files.createTempFile("arqueo-theme-", ".css");
            file.toFile().deleteOnExit();
            Files.writeString(file, ThemeStylesheet.generate(palette, dark) + extraCss.map(css -> "\n" + css).orElse(""),
                    StandardCharsets.UTF_8);
            String url = file.toUri().toString();
            ThemeVariant theme = new ThemeVariant(id, dark, Optional.of(label), () -> url);
            themes.add(theme);
            return theme;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Removes a theme that was added with {@link #registerTheme}; the built-in ones stay. When it is the current theme,
     * every scene goes back to the default theme.
     */
    public void unregisterTheme(String id) {
        Optional<ThemeVariant> theme = find(id);
        // Only an added theme carries its own label; the built-in ones are translated by the application.
        if (theme.isEmpty() || theme.get().label().isEmpty()) {
            return;
        }
        if (current.equals(theme.get())) {
            select(ThemeVariant.ROSE_PINE);
        }
        themes.remove(theme.get());
    }

    /** Adds the kit stylesheets of the current theme to the scene and keeps it updated on later changes. */
    public void register(Scene scene) {
        Objects.requireNonNull(scene, "scene");
        Fonts.load();
        scenes.removeIf(reference -> reference.get() == null);
        if (scenes.stream().noneMatch(reference -> reference.get() == scene)) {
            scenes.add(new WeakReference<>(scene));
        }
        applyUserAgent();
        install(scene, null, current);
    }

    /** Switches every registered scene to the variant and tells the listeners. */
    public void select(ThemeVariant variant) {
        Objects.requireNonNull(variant, "variant");
        Fonts.load();
        ThemeVariant previous = current;
        current = variant;
        applyUserAgent();
        scenes.removeIf(reference -> reference.get() == null);
        for (WeakReference<Scene> reference : List.copyOf(scenes)) {
            Scene scene = reference.get();
            if (scene != null) {
                install(scene, previous, variant);
            }
        }
        if (!previous.equals(variant)) {
            List.copyOf(listeners).forEach(listener -> listener.accept(variant));
        }
    }

    /** Registers a listener called after the theme changed. */
    public void addListener(Consumer<ThemeVariant> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    /** Sets the AtlantaFX base (dark or light) as the user agent stylesheet of the whole application. */
    void applyUserAgent() {
        Fonts.load();
        String base = current.dark()
                ? new PrimerDark().getUserAgentStylesheet()
                : new PrimerLight().getUserAgentStylesheet();
        if (!base.equals(Application.getUserAgentStylesheet())) {
            Application.setUserAgentStylesheet(base);
        }
    }

    private static void install(Scene scene, ThemeVariant previous, ThemeVariant variant) {
        List<String> sheets = scene.getStylesheets();
        if (previous != null) {
            sheets.remove(previous.stylesheetUrl());
        }
        for (ThemeVariant other : INSTANCE.themes) {
            if (!other.equals(variant)) {
                sheets.remove(other.stylesheetUrl());
            }
        }
        String tokens = url(TOKENS);
        if (!sheets.contains(tokens)) {
            sheets.add(tokens);
        }
        String sheet = variant.stylesheetUrl();
        if (!sheets.contains(sheet)) {
            sheets.add(sheets.indexOf(tokens) + 1, sheet);
        }
    }

    private static String url(String resource) {
        return Objects.requireNonNull(ThemeManager.class.getResource(resource), resource).toExternalForm();
    }
}
