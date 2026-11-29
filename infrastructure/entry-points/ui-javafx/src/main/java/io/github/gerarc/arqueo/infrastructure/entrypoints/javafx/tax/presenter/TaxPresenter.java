package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.presenter;

import io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort;
import io.github.gerarc.arqueo.domain.export.model.TabularExport;
import io.github.gerarc.arqueo.domain.tax.api.AddTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.RemoveTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxParameterServicePort;
import io.github.gerarc.arqueo.domain.tax.model.AddTaxEntryCommand;
import io.github.gerarc.arqueo.domain.tax.model.SetTaxParameterCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxReportQuery;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.nio.file.Path;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Runs the tax use cases off the UI thread and reports the outcome to the window. */
public final class TaxPresenter {

    private final GetTaxReportServicePort report;
    private final SetTaxParameterServicePort setParameter;
    private final AddTaxEntryServicePort addEntry;
    private final RemoveTaxEntryServicePort removeEntry;
    private final ExportTableServicePort exporter;
    private final Path folder;
    private final Executor background;
    private final Executor ui;

    public TaxPresenter(GetTaxReportServicePort report, SetTaxParameterServicePort setParameter,
            AddTaxEntryServicePort addEntry, RemoveTaxEntryServicePort removeEntry, ExportTableServicePort exporter,
            Path folder, Executor background, Executor ui) {
        this.report = Objects.requireNonNull(report, "report");
        this.setParameter = Objects.requireNonNull(setParameter, "setParameter");
        this.addEntry = Objects.requireNonNull(addEntry, "addEntry");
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
        BackgroundCalls.run(background, ui, () -> setParameter.setTaxParameter(command), ignored -> onSuccess.run(),
                fail(onError));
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
