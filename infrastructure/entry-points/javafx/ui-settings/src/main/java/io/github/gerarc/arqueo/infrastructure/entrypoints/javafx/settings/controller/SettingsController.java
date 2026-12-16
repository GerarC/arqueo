package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.ViewModeLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.ThemePreference;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.organism.ToolWindow;
import io.github.gerarc.arqueo.uikit.component.organism.model.FramedWindowTexts;
import io.github.gerarc.arqueo.uikit.component.organism.model.ToolWindowTexts;
import io.github.gerarc.arqueo.uikit.theme.ThemeManager;
import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;
import javafx.beans.property.BooleanProperty;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.util.function.Consumer;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.utils.constants.SettingsControllerConstants.CONTROL_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.utils.constants.SettingsControllerConstants.GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.utils.constants.SettingsControllerConstants.HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.utils.constants.SettingsControllerConstants.PAGE_TOP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.utils.constants.SettingsControllerConstants.WIDTH;

/**
 * The Settings window, one of the tool windows: a tab for the look and behaviour of the application (colour theme,
 * language, privacy, classification), one for plugins and one for keyboard shortcuts. A language change rebuilds the
 * main window, so this class only reports the choice.
 */
public final class SettingsController {

    private final ToolWindow window;

    /**
     * @param current          the language of the window now
     * @param onLanguageChosen what happens when another language is chosen
     * @param privacyEnabled   the privacy mode, shared with the toggle of the top bar
 * @param panelEnabled     whether "My panel" is on now
 * @param onPanelChosen    what happens when the user turns it on or off
     * @param plugins          the content of the Plugins tab
     * @param keybindings      the content of the Shortcuts tab
     */
    public SettingsController(Messages messages, EnumLabels labels, SupportedLanguage current,
            Consumer<SupportedLanguage> onLanguageChosen, BooleanProperty privacyEnabled, boolean panelEnabled,
            Consumer<Boolean> onPanelChosen, Runnable openClassification, Node plugins, Node keybindings, Supplier<Window> owner) {
        ComboBox<ThemeVariant> theme = new ComboBox<>();
        theme.getItems().setAll(ThemeManager.instance().available());
        theme.setConverter(new StringConverter<>() {
            @Override
            public String toString(ThemeVariant value) {
                return value == null ? "" : ViewModeLabels.theme(messages, value);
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

        Button classification = new Button(messages.get("classification.action.open"));
        classification.setOnAction(event -> openClassification.run());
        Label classificationNote = wrapped(messages.get("settings.classification.note"));

        javafx.scene.control.CheckBox panel = new javafx.scene.control.CheckBox(messages.get("settings.panel.toggle"));
        panel.setSelected(panelEnabled);
        panel.selectedProperty().addListener((observable, before, now) -> onPanelChosen.accept(now));
        Label panelNote = wrapped(messages.get("settings.panel.note"));

        VBox general = new VBox(GAP,
                new Card(messages.get("settings.theme.title"), theme),
                new Card(messages.get("settings.language.title"), language),
                new Card(messages.get("settings.privacy.title"), new VBox(8, privacy, privacyNote)),
                new Card(messages.get("settings.panel.title"), new VBox(8, panel, panelNote)),
                new Card(messages.get("settings.classification.title"),
                        new VBox(8, classification, classificationNote)));
        window = new ToolWindow(new ToolWindowTexts(messages.get("settings.window.title"),
                new FramedWindowTexts(messages.get("window.minimize"), messages.get("window.maximize"),
                        messages.get("window.restore"), messages.get("window.close"))), owner, WIDTH, HEIGHT)
                .tab(messages.get("settings.tab.general"), page(general))
                .tab(messages.get("settings.tab.plugins"), page(new Card(messages.get("settings.plugins.title"), plugins)))
                .tab(messages.get("settings.tab.shortcuts"),
                        page(new Card(messages.get("settings.shortcuts.title"), keybindings)));
    }

    /** Opens the window, or brings it to the front. */
    public void open() {
        window.open();
    }

    /** The window, for developer screenshots. */
    public ToolWindow window() {
        return window;
    }

    private static ScrollPane page(Node content) {
        VBox column = new VBox(GAP, content);
        column.getStyleClass().add("arqueo-summary-content");
        column.setPadding(new javafx.geometry.Insets(PAGE_TOP, 0, 0, 0));
        ScrollPane page = new ScrollPane(column);
        page.setFitToWidth(true);
        page.getStyleClass().add("arqueo-summary");
        return page;
    }

    private static Label wrapped(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("uk-muted");
        return label;
    }
}
