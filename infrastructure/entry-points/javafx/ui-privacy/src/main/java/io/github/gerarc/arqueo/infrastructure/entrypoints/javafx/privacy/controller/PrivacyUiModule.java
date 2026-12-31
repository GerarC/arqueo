package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.privacy.controller;

import javafx.beans.binding.Bindings;
import io.github.gerarc.arqueo.uikit.component.atom.SwitchControl;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsSection;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiTopBarItem;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiActionIds;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.uikit.component.organism.model.Command;
import javafx.scene.Parent;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.privacy.utils.constants.PrivacyUiModuleConstants.SETTINGS_ORDER;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.privacy.utils.constants.PrivacyUiModuleConstants.TOP_BAR_ORDER;

/**
 * The privacy mode of one window: a toggle in the top bar, a shortcut, a palette command and a card in Settings. While
 * it is on, the amounts on screen are blurred.
 */
public final class PrivacyUiModule implements UiModule {

    private static final double GAP = 8;

    private final UiContext ui;
    private final PrivacyController privacy;

    public PrivacyUiModule(UiContext ui) {
        this.ui = ui;
        this.privacy = new PrivacyController(ui.messages());
    }

    @Override
    public List<UiTopBarItem> topBar() {
        return List.of(new UiTopBarItem(TOP_BAR_ORDER, privacy.button()));
    }

    @Override
    public Map<String, Runnable> actions() {
        return Map.of(UiActionIds.PRIVACY, this::toggle);
    }

    @Override
    public List<Command> commands() {
        return List.of(new Command(ui.messages().get("palette.group.action"), ui.messages().get("palette.privacy"),
                this::toggle));
    }

    @Override
    public List<UiSettingsSection> settingsSections() {
        return List.of(new UiSettingsSection(SETTINGS_ORDER, ui.messages().get("settings.privacy.title"), () -> {
            SwitchControl toggle = new SwitchControl();
            toggle.textProperty().bind(Bindings.when(privacy.enabledProperty())
                    .then(ui.messages().get("settings.privacy.on"))
                    .otherwise(ui.messages().get("settings.privacy.off")));
            toggle.selectedProperty().bindBidirectional(privacy.enabledProperty());
            return new VBox(GAP, toggle, new MutedLabel(ui.messages().get("settings.privacy.note"), true));
        }));
    }

    @Override
    public void attach(Parent windowRoot) {
        privacy.attach(windowRoot);
    }

    private void toggle() {
        privacy.enabledProperty().set(!privacy.enabledProperty().get());
    }

    @Override
    public void start() {
    }

    @Override
    public void load(UiScope scope) {
    }
}
