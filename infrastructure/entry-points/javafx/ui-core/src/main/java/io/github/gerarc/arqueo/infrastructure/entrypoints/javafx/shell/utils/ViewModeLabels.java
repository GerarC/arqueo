package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.ViewMode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.ViewMode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;

/** The text and the icon the window shows for each view mode and theme. */
public final class ViewModeLabels {

    private ViewModeLabels() {
    }

    public static String view(Messages messages, ViewMode viewMode) {
        return messages.get(switch (viewMode) {
            case ACCOUNTS -> "view.mode.accounts";
            case SUMMARY -> "view.mode.summary";
            case BEHAVIOUR -> "view.mode.behaviour";
            case RECURRING -> "view.mode.recurring";
            case PROFILE -> "view.mode.profile";
            case PLANNING -> "view.mode.planning";
            case DOCUMENTS -> "view.mode.documents";
            case RECONCILIATION -> "view.mode.reconciliation";
            case AUDIT -> "view.mode.audit";
            case PLUGIN -> "view.mode.plugin";
        });
    }

    public static String theme(Messages messages, ThemeVariant variant) {
        return variant.label().orElseGet(() -> messages.get(switch (variant.id()) {
            case "rose-pine-moon" -> "theme.rosePineMoon";
            case "rose-pine-dawn" -> "theme.rosePineDawn";
            default -> "theme.rosePine";
        }));
    }

    public static Icon icon(ViewMode viewMode) {
        return switch (viewMode) {
            case ACCOUNTS -> Icon.ACCOUNTS;
            case SUMMARY -> Icon.SUMMARY;
            case BEHAVIOUR -> Icon.BEHAVIOUR;
            case RECURRING -> Icon.RECURRING;
            case PROFILE -> Icon.PROFILE;
            case PLANNING -> Icon.PLANNING;
            case DOCUMENTS -> Icon.DOCUMENTS;
            case RECONCILIATION -> Icon.RECONCILIATION;
            case AUDIT -> Icon.AUDIT;
            case PLUGIN -> Icon.SETTINGS;
        };
    }
}
