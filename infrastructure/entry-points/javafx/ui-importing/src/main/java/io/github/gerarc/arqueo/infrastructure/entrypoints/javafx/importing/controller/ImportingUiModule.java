package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller;

import io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.mapper.ImportResultMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.presenter.ImportStatementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiTopBarItem;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;
import io.github.gerarc.arqueo.uikit.component.organism.model.Command;
import javafx.scene.Node;

import java.nio.file.Path;
import java.util.List;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiPendingItem;
import java.util.Optional;
import java.util.function.Consumer;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.utils.constants.ImportingUiModuleConstants.TOP_BAR_ORDER;

/**
 * The import area of one window: the import menu in the top bar, the results along the bottom, the commands of the
 * palette and the files dropped on the window. When an import ends it tells the window, which reads the data again.
 */
public final class ImportingUiModule implements UiModule {

    private final UiContext ui;
    private final ImportBarController bar;
    private final DataStatusController status;

    public ImportingUiModule(ImportStatementsServicePort service, GetCoverageReportServicePort coverage, UiContext ui) {
        this.ui = ui;
        this.bar = new ImportBarController(ui.messages(),
                new ImportStatementsPresenter(service, ui.writer(), ui.ui()), ui.host()::owner);
        this.status = new DataStatusController(ui, coverage, bar::chooseFiles);
    }

    /** The import area, for the developer tools that import through the window. */
    public ImportBarController bar() {
        return bar;
    }

    @Override
    public List<UiTopBarItem> topBar() {
        Node menu = bar.toolbarMenu();
        menu.getStyleClass().add("accent");
        return List.of(new UiTopBarItem(TOP_BAR_ORDER, menu));
    }

    @Override
    public Optional<Node> workspaceHeader() {
        return Optional.of(status.root());
    }

    @Override
    public List<UiPendingItem> pending() {
        return status.pending();
    }

    @Override
    public void refresh() {
        status.refresh();
    }

    @Override
    public void ready() {
        status.refresh();
    }

    @Override
    public Optional<Node> bottomBar() {
        return Optional.of(bar.root());
    }

    @Override
    public List<Command> commands() {
        String actions = ui.messages().get("palette.group.action");
        return List.of(new Command(actions, ui.messages().get("palette.import.files"), bar::chooseFiles),
                new Command(actions, ui.messages().get("palette.import.folder"), bar::chooseFolder));
    }

    @Override
    public Consumer<List<Path>> fileDrop() {
        return bar::dropped;
    }

    @Override
    public void start() {
        bar.start(new ImportResultMapper(ui.messages(), ui.formats(), ui.labels(), new CodeMessages(ui.messages())),
                ui.host()::importFinished);
    }

    @Override
    public void load(UiScope scope) {
    }
}
