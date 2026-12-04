package io.github.gerarc.arqueo.uikit.theme;

import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.scene.Scene;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.ThemeManagerConstants.TOKENS;

/** Keeps the registered scenes and switches the colour theme live (ADR 0026). Use from the JavaFX thread. */
public final class ThemeManager {
    private static final ThemeManager INSTANCE = new ThemeManager();

    private final List<WeakReference<Scene>> scenes = new ArrayList<>();
    private final List<Consumer<ThemeVariant>> listeners = new ArrayList<>();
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
        if (previous != variant) {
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
            sheets.remove(url(previous.stylesheet()));
        }
        for (ThemeVariant other : ThemeVariant.values()) {
            if (other != variant) {
                sheets.remove(url(other.stylesheet()));
            }
        }
        String tokens = url(TOKENS);
        if (!sheets.contains(tokens)) {
            sheets.add(tokens);
        }
        String sheet = url(variant.stylesheet());
        if (!sheets.contains(sheet)) {
            sheets.add(sheets.indexOf(tokens) + 1, sheet);
        }
    }

    private static String url(String resource) {
        return Objects.requireNonNull(ThemeManager.class.getResource(resource), resource).toExternalForm();
    }
}
