package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiMenuEntry;
import io.github.gerarc.arqueo.domain.certificate.api.ImportIncomeCertificateServicePort;
import io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.LoadSuggestedTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxParameterServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTrmServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.AddTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.RemoveTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.UpdateTaxEntryServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.mapper.TaxMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.presenter.TaxPresenter;
import java.nio.file.Path;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;

import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.utils.constants.TaxUiModuleConstants.ACTION;

/** The tax working report window: an action other parts of the window can run. */
public final class TaxUiModule implements UiModule {
    private final UiContext ui;

    private final TaxController window;

    public TaxUiModule(GetTaxReportServicePort report, SetTaxParameterServicePort setParameter, SetTaxBracketsServicePort setBrackets, LoadSuggestedTaxBracketsServicePort suggestedBrackets, SetTrmServicePort setTrm, ImportIncomeCertificateServicePort importCertificate, AddTaxEntryServicePort addEntry, UpdateTaxEntryServicePort updateEntry, RemoveTaxEntryServicePort removeEntry, ExportTableServicePort exporter, Path folder, UiContext ui) {
        this.ui = ui;
        TaxPresenter presenter = new TaxPresenter(report, setParameter, setBrackets, suggestedBrackets, setTrm,
                importCertificate, addEntry, updateEntry, removeEntry, exporter, folder, ui.background(), ui.ui());
        this.window = new TaxController(ui.messages(), new TaxMapper(ui.messages(), ui.formats(), ui.accountLabel()),
                presenter, ui.host()::owner);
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
        return List.of(new UiMenuEntry(30, ui.messages().get("tax.action.open"), window::open));
    }

    @Override
    public void start() {
        // The window reads its data when it opens.
    }

    @Override
    public void load(UiScope scope) {
    }
}
