package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiMenuEntry;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.api.ListInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.api.RemoveInternalTransferServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.mapper.InternalTransferMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.presenter.DetectInternalTransfersPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.presenter.ListInternalTransfersPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.presenter.RemoveInternalTransferPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;

import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.utils.constants.TransfersUiModuleConstants.ACTION;

/** The internal transfers window: an action other parts of the window can run. */
public final class TransfersUiModule implements UiModule {
    private final UiContext ui;

    private final InternalTransfersController window;

    public TransfersUiModule(ListInternalTransfersServicePort list, DetectInternalTransfersServicePort detect, RemoveInternalTransferServicePort remove, UiContext ui) {
        this.ui = ui;
        this.window = new InternalTransfersController(ui.messages(),
                new ListInternalTransfersPresenter(list, ui.background(), ui.ui()),
                new DetectInternalTransfersPresenter(detect, ui.background(), ui.ui()),
                new RemoveInternalTransferPresenter(remove, ui.background(), ui.ui()),
                new InternalTransferMapper(ui.messages(), ui.formats(), ui.accountLabel()), ui.host()::owner);
        window.onMatchesChanged(ui.host()::dataChanged);
    }

    @Override
    public List<UiViewSlot> views() {
        return List.of();
    }

    @Override
    public Map<String, Runnable> actions() {
        return Map.of(ACTION, window::open);
    }

    @Override
    public List<UiMenuEntry> toolsMenu() {
        return List.of(new UiMenuEntry(10, ui.messages().get("transfers.action.open"), window::open));
    }

    @Override
    public void start() {
        window.start();
    }

    @Override
    public void load(UiScope scope) {
    }
}
