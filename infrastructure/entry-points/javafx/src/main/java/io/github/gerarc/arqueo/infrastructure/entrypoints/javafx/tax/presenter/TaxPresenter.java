package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.presenter;

import io.github.gerarc.arqueo.domain.certificate.api.ImportIncomeCertificateServicePort;
import io.github.gerarc.arqueo.domain.certificate.model.CertificateImport;
import io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort;
import io.github.gerarc.arqueo.domain.export.model.TabularExport;
import io.github.gerarc.arqueo.domain.tax.api.*;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.LoadSuggestedTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxParameterServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTrmServicePort;
import io.github.gerarc.arqueo.domain.tax.model.*;
import io.github.gerarc.arqueo.domain.tax.model.SetTaxBracketsCommand;
import io.github.gerarc.arqueo.domain.tax.model.SetTaxParameterCommand;
import io.github.gerarc.arqueo.domain.tax.model.SetTrmCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxReportQuery;
import io.github.gerarc.arqueo.domain.taxentry.api.AddTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.RemoveTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.UpdateTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.model.AddTaxEntryCommand;
import io.github.gerarc.arqueo.domain.taxentry.model.UpdateTaxEntryCommand;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Runs the tax use cases off the UI thread and reports the outcome to the window. */
public final class TaxPresenter {

    private final System.Logger log = System.getLogger(TaxPresenter.class.getName());
    private final GetTaxReportServicePort report;
    private final SetTaxParameterServicePort setParameter;
    private final SetTaxBracketsServicePort setBrackets;
    private final LoadSuggestedTaxBracketsServicePort suggestedBrackets;
    private final SetTrmServicePort setTrm;
    private final ImportIncomeCertificateServicePort importCertificate;
    private final AddTaxEntryServicePort addEntry;
    private final UpdateTaxEntryServicePort updateEntry;
    private final RemoveTaxEntryServicePort removeEntry;
    private final ExportTableServicePort exporter;
    private final Path folder;
    private final Executor background;
    private final Executor ui;

    public TaxPresenter(GetTaxReportServicePort report, SetTaxParameterServicePort setParameter,
            SetTaxBracketsServicePort setBrackets, LoadSuggestedTaxBracketsServicePort suggestedBrackets,
            SetTrmServicePort setTrm, ImportIncomeCertificateServicePort importCertificate, AddTaxEntryServicePort addEntry,
            UpdateTaxEntryServicePort updateEntry, RemoveTaxEntryServicePort removeEntry, ExportTableServicePort exporter,
            Path folder, Executor background, Executor ui) {
        this.report = Objects.requireNonNull(report, "report");
        this.setParameter = Objects.requireNonNull(setParameter, "setParameter");
        this.setBrackets = Objects.requireNonNull(setBrackets, "setBrackets");
        this.suggestedBrackets = Objects.requireNonNull(suggestedBrackets, "suggestedBrackets");
        this.setTrm = Objects.requireNonNull(setTrm, "setTrm");
        this.importCertificate = Objects.requireNonNull(importCertificate, "importCertificate");
        this.addEntry = Objects.requireNonNull(addEntry, "addEntry");
        this.updateEntry = Objects.requireNonNull(updateEntry, "updateEntry");
        this.removeEntry = Objects.requireNonNull(removeEntry, "removeEntry");
        this.exporter = Objects.requireNonNull(exporter, "exporter");
        this.folder = Objects.requireNonNull(folder, "folder");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** The folder with the per-year parameter files. */
    public Path folder() {
        return folder;
    }

    public void load(TaxReportQuery query, Consumer<TaxReport> onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> report.getTaxReport(query), onSuccess, fail(onError));
    }

    public void setParameter(SetTaxParameterCommand command, Runnable onSuccess, Consumer<ErrorVm> onError) {
        log.log(System.Logger.Level.DEBUG, "Set tax parameter requested");
        BackgroundCalls.run(background, ui, () -> setParameter.setTaxParameter(command), ignored -> onSuccess.run(),
                fail(onError));
    }

    public void setBrackets(SetTaxBracketsCommand command, Runnable onSuccess, Consumer<ErrorVm> onError) {
        log.log(System.Logger.Level.DEBUG, "Set tax brackets requested");
        BackgroundCalls.run(background, ui, () -> setBrackets.setTaxBrackets(command), ignored -> onSuccess.run(),
                fail(onError));
    }

    public void loadSuggestedBrackets(int year, Runnable onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> suggestedBrackets.loadSuggestedTaxBrackets(year),
                ignored -> onSuccess.run(), fail(onError));
    }

    public void importCertificate(Path file, Consumer<CertificateImport> onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> importCertificate.importIncomeCertificate(file), onSuccess,
                fail(onError));
    }

    public void setTrm(SetTrmCommand command, Runnable onSuccess, Consumer<ErrorVm> onError) {
        log.log(System.Logger.Level.DEBUG, "Set TRM requested");
        BackgroundCalls.run(background, ui, () -> setTrm.setTrm(command), ignored -> onSuccess.run(), fail(onError));
    }

    public void updateEntry(UpdateTaxEntryCommand command, Runnable onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> updateEntry.updateTaxEntry(command), ignored -> onSuccess.run(),
                fail(onError));
    }

    /** Adds several entries one after the other (the certificate 220 gives five at once). */
    public void addEntries(List<AddTaxEntryCommand> commands, Runnable onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> {
            commands.forEach(addEntry::addTaxEntry);
            return commands.size();
        }, ignored -> onSuccess.run(), fail(onError));
    }

    public void addEntry(AddTaxEntryCommand command, Runnable onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> addEntry.addTaxEntry(command), ignored -> onSuccess.run(),
                fail(onError));
    }

    public void removeEntry(UUID entryId, Runnable onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> {
            removeEntry.removeTaxEntry(entryId);
            return entryId;
        }, ignored -> onSuccess.run(), fail(onError));
    }

    public void export(TabularExport table, Path target, Runnable onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> {
            exporter.exportTable(target, table);
            return target;
        }, ignored -> onSuccess.run(), fail(onError));
    }

    private static Consumer<Throwable> fail(Consumer<ErrorVm> onError) {
        return error -> onError.accept(ErrorMapper.toErrorVm(error));
    }
}
