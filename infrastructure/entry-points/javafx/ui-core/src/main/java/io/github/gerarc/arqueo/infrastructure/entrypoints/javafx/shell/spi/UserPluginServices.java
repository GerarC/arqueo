package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi;

import io.github.gerarc.arqueo.domain.data.api.ConfirmPendingWriteServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListChangesServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListPendingWritesServicePort;
import io.github.gerarc.arqueo.domain.data.api.UndoActorChangesServicePort;
import io.github.gerarc.arqueo.domain.importing.api.ImportFileServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.ListKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.ResetKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.SetKeybindingServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.ListPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.NotifyViewOpenedServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.RescanPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.SetPluginApprovalServicePort;
import io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** What the user-plugin runtime and the keyboard shortcuts of the program offer to the UI plugins that show them. */
public interface UserPluginServices {

    void addPluginListener(Runnable listener);

    io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.BulkWritePreference bulkWritePreference();

    ConfirmPendingWriteServicePort confirmPendingWrite();

    io.github.gerarc.arqueo.domain.importing.api.ImportFileServicePort importFile();

    ListChangesServicePort listChanges();

    ListKeybindingsServicePort listKeybindings();

    ListPendingWritesServicePort listPendingWrites();

    ListPluginsServicePort listPlugins();

    io.github.gerarc.arqueo.domain.plugin.api.NotifyViewOpenedServicePort notifyViewOpened();

    void onPendingWritesChange(Runnable listener);

    void onPluginNotice(java.util.function.Consumer<io.github.gerarc.arqueo.domain.plugin.model.PluginNotice> sink);

    java.util.Currency panelCurrency();

    java.util.function.Function<io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery, io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows> panelData();

    Map<String, Runnable> pluginActionHandlers();

    Optional<Path> pluginDirectory();

    List<io.github.gerarc.arqueo.pluginapi.domain.settings.model.BoundSettings> pluginSettingsSections();

    List<ViewContribution> pluginViews();

    List<io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget> pluginWidgets();

    RescanPluginsServicePort rescanPlugins();

    ResetKeybindingsServicePort resetKeybindings();

    SetKeybindingServicePort setKeybinding();

    SetPluginApprovalServicePort setPluginApproval();

    UndoActorChangesServicePort undoActorChanges();

    List<io.github.gerarc.arqueo.pluginapi.domain.status.model.BoundStatusItem> pluginStatusItems();

    List<io.github.gerarc.arqueo.pluginapi.domain.export.model.ExporterContribution> pluginExporters();

    List<io.github.gerarc.arqueo.domain.importing.model.ImporterInfo> pluginImporters();
}
