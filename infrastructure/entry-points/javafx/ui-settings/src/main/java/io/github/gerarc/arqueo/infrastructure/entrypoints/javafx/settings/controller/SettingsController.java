package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.controller;

import java.util.List;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsSection;
import io.github.gerarc.arqueo.uikit.util.convert.OptionConverter;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.ThemeLabels;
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
     * @param sections         the cards the UI plugins add to the general tab
     * @param pages            the tabs the UI plugins add after the general one
     */
    public SettingsController(Messages messages, EnumLabels labels, SupportedLanguage current,
            Consumer<SupportedLanguage> onLanguageChosen, List<UiSettingsSection> sections, List<UiSettingsPage> pages,
            Supplier<Window> owner) {
        ComboBox<ThemeVariant> theme = new ComboBox<>();
        theme.getItems().setAll(ThemeManager.instance().available());
        theme.setConverter(new OptionConverter<>(value -> value == null ? "" : ThemeLabels.theme(messages, value)));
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
        language.setConverter(new OptionConverter<>(value -> value == null ? "" : labels.language(value)));
        language.setPrefWidth(CONTROL_WIDTH);
        language.setValue(current);
        language.valueProperty().addListener((observable, previous, chosen) -> {
            if (chosen != null && chosen != current) {
                onLanguageChosen.accept(chosen);
            }
        });

        VBox general = new VBox(GAP,
                new Card(messages.get("settings.theme.title"), theme),
                new Card(messages.get("settings.language.title"), language));
        sections.stream().sorted(java.util.Comparator.comparingInt(UiSettingsSection::order))
                .forEach(section -> general.getChildren().add(new Card(section.title(), section.content().get())));
        ToolWindow built = new ToolWindow(new ToolWindowTexts(messages.get("settings.window.title"),
                new FramedWindowTexts(messages.get("window.minimize"), messages.get("window.maximize"),
                        messages.get("window.restore"), messages.get("window.close"))), owner, WIDTH, HEIGHT)
                .tab(messages.get("settings.tab.general"), page(general));
        for (UiSettingsPage extra : pages.stream()
                .sorted(java.util.Comparator.comparingInt(UiSettingsPage::order)).toList()) {
            built = built.tab(extra.tabTitle(), page(new Card(extra.title(), extra.content().get())));
        }
        window = built;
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
        column.getStyleClass().add("uk-page-content");
        column.setPadding(new javafx.geometry.Insets(PAGE_TOP, 0, 0, 0));
        ScrollPane page = new ScrollPane(column);
        page.setFitToWidth(true);
        page.getStyleClass().add("uk-page-scroll");
        return page;
    }

    private static Label wrapped(String text) {
        Label label = new MutedLabel(text, true);
        return label;
    }
}
