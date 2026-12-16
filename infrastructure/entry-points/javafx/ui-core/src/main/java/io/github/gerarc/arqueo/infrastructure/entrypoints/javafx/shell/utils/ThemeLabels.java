package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;

/** The text the window shows for each theme. */
public final class ThemeLabels {

    private ThemeLabels() {
    }

    public static String theme(Messages messages, ThemeVariant variant) {
        return variant.label().orElseGet(() -> messages.get(switch (variant.id()) {
            case "rose-pine-moon" -> "theme.rosePineMoon";
            case "rose-pine-dawn" -> "theme.rosePineDawn";
            default -> "theme.rosePine";
        }));
    }
}
