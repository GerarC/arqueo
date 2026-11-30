package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.utils.constants.SettingsControllerConstants.CONTROL_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.utils.constants.SettingsControllerConstants.GAP;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.ThemePreference;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.theme.ThemeManager;
import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;
import java.util.function.Consumer;
import javafx.beans.property.BooleanProperty;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * The Settings view: the colour theme, the language of the window, the privacy mode and the list of keyboard shortcuts.
 * They used to live in the top bar. A language change rebuilds the window, so this view only reports the choice.
 */
public final class SettingsController {

    private final ScrollPane root;

    /**
     * @param current          the language of the window now
     * @param onLanguageChosen what happens when another language is chosen
     * @param privacyEnabled   the privacy mode, shared with the toggle of the top bar
     */
    public SettingsController(Messages messages, EnumLabels labels, SupportedLanguage current,
            Consumer<SupportedLanguage> onLanguageChosen, BooleanProperty privacyEnabled,
            Runnable openClassification) {
        ComboBox<ThemeVariant> theme = new ComboBox<>();
        theme.getItems().setAll(ThemeVariant.values());
        theme.setConverter(new StringConverter<>() {
            @Override
            public String toString(ThemeVariant value) {
                return value == null ? "" : messages.get(themeKey(value));
            }

            @Override
            public ThemeVariant fromString(String text) {
                return null;
            }
        });
        theme.setPrefWidth(CONTROL_WIDTH);
        theme.setValue(ThemeManager.instance().current());
        theme.valueProperty().addListener((observable, previous, chosen) -> {
            if (chosen != null) {
                ThemeManager.instance().select(chosen);
                new ThemePreference().save(chosen);
            }
        });

        ComboBox<SupportedLanguage> language = new ComboBox<>();
        language.getItems().setAll(SupportedLanguage.values());
        language.setConverter(new StringConverter<>() {
            @Override
            public String toString(SupportedLanguage value) {
                return value == null ? "" : labels.language(value);
            }

            @Override
            public SupportedLanguage fromString(String text) {
                return null;
            }
        });
        language.setPrefWidth(CONTROL_WIDTH);
        language.setValue(current);
        language.valueProperty().addListener((observable, previous, chosen) -> {
            if (chosen != null && chosen != current) {
                onLanguageChosen.accept(chosen);
            }
        });

        ToggleButton privacy = new ToggleButton(messages.get("settings.privacy.toggle"));
        privacy.selectedProperty().bindBidirectional(privacyEnabled);
        Label privacyNote = wrapped(messages.get("settings.privacy.note"));

        Label shortcuts = wrapped(messages.get("settings.shortcuts.list"));

        Button classification = new Button(messages.get("classification.action.open"));
        classification.setOnAction(event -> openClassification.run());
        Label classificationNote = wrapped(messages.get("settings.classification.note"));

        VBox column = new VBox(GAP,
                new Card(messages.get("settings.theme.title"), theme),
                new Card(messages.get("settings.language.title"), language),
                new Card(messages.get("settings.privacy.title"), new VBox(8, privacy, privacyNote)),
                new Card(messages.get("settings.classification.title"),
                        new VBox(8, classification, classificationNote)),
                new Card(messages.get("settings.shortcuts.title"), shortcuts));
        column.getStyleClass().add("arqueo-summary-content");
        root = new ScrollPane(column);
        root.setFitToWidth(true);
        root.getStyleClass().add("arqueo-summary");
    }

    public ScrollPane root() {
        return root;
    }

    private static Label wrapped(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("uk-muted");
        return label;
    }

    private static String themeKey(ThemeVariant variant) {
        return switch (variant) {
            case ROSE_PINE -> "theme.rosePine";
            case ROSE_PINE_MOON -> "theme.rosePineMoon";
            case ROSE_PINE_DAWN -> "theme.rosePineDawn";
        };
    }
}
