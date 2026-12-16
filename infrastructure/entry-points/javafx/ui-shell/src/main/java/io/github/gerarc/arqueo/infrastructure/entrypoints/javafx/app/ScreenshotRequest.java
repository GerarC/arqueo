package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.ViewMode;
import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Developer tooling: asks the application to save a PNG of its window and exit, to check the look without a person
 * at the screen. It is read from environment variables so the command-line options stay unchanged:
 * {@code ARQUEO_SCREENSHOT} (the file; its presence turns the feature on), {@code ARQUEO_VIEW} (a {@link ViewMode}
 * name, default the accounts view) and {@code ARQUEO_THEME} (a theme id, default the saved one).
 *
 * @param file  where to write the PNG
 * @param view  the view to show first
 * @param theme the theme to use, if any
 */
record ScreenshotRequest(Path file, ViewMode view, Optional<ThemeVariant> theme) {

    static Optional<ScreenshotRequest> fromEnvironment() {
        String file = System.getenv("ARQUEO_SCREENSHOT");
        if (file == null || file.isBlank()) {
            return Optional.empty();
        }
        String view = System.getenv("ARQUEO_VIEW");
        String theme = System.getenv("ARQUEO_THEME");
        return Optional.of(new ScreenshotRequest(Path.of(file),
                view == null || view.isBlank() ? ViewMode.ACCOUNTS : ViewMode.valueOf(view.toUpperCase()),
                theme == null || theme.isBlank() ? Optional.empty() : Optional.of(ThemeVariant.fromId(theme))));
    }
}
