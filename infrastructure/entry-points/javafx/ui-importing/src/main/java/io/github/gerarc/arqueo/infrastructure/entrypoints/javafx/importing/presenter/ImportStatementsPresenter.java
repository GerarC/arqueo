package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.presenter;

import io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.ImportProgressListener;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.importing.model.ImportRequest;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.mapper.ImportResultMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.model.Entry;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel.ImportRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel.ImportSummaryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;

/**
 * Runs one import at a time off the UI thread and tells the view about each file as it finishes. The rows are kept
 * in memory only, for the current session, so a rebuilt window (language change) can show them again.
 */
public final class ImportStatementsPresenter {

    /** What the screen must be able to show. */
    public interface View {

        /** A request arrived while an import was running; it was ignored. */
        void showBusy();

        void importStarted(int total);

        void fileFinished(ImportRowVm row);

        void importFinished(ImportSummaryVm summary);

        void showError(ErrorVm error);
    }

    private final System.Logger log = System.getLogger(ImportStatementsPresenter.class.getName());
    private final ImportStatementsServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;
    private ImportResultMapper mapper;
    private Runnable onFinished = () -> { };
    private boolean busy;
    private Integer total;
    private final List<Entry> entries = new ArrayList<>();
    private ImportReport last;

    public ImportStatementsPresenter(ImportStatementsServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /**
     * Connects the (new) view and mapper and shows this session's progress and results again.
     *
     * @param newOnFinished runs on the UI thread after every import, to refresh what the screen shows
     */
    public void attach(View newView, ImportResultMapper newMapper, Runnable newOnFinished) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        this.onFinished = Objects.requireNonNull(newOnFinished, "onFinished");
        if (total != null) {
            view.importStarted(total);
            entries.forEach(entry -> view.fileFinished(
                    mapper.row(entry.position(), entry.fileName(), entry.source(), entry.result())));
            if (last != null) {
                view.importFinished(mapper.summary(last));
            }
        }
    }

    public boolean busy() {
        return busy;
    }

    /** Imports the files and folders (UI thread). Ignored, with {@code showBusy()}, while another import runs. */
    /** Whether the next import also reads again the files a newer parser can get more out of. */
    public void setReadAgain(boolean value) {
        readAgain = value;
    }

    public void importPaths(List<Path> paths) {
        if (paths.isEmpty()) {
            return;
        }
        if (busy) {
            view.showBusy();
            return;
        }
        log.log(System.Logger.Level.DEBUG, "Import requested");
        busy = true;
        total = null;
        last = null;
        entries.clear();
        List<Path> sources = List.copyOf(paths);
        background.execute(() -> run(sources));
    }

    private volatile boolean readAgain;

    private void run(List<Path> sources) {
        ImportProgressListener listener = new ImportProgressListener() {
            @Override
            public void started(int totalFiles) {
                ui.execute(() -> {
                    total = totalFiles;
                    view.importStarted(totalFiles);
                });
            }

            @Override
            public void fileFinished(int position, Path file, FileImportResult result) {
                Path name = file.getFileName();
                String shown = (name == null ? file : name).toString();
                ui.execute(() -> {
                    entries.add(new Entry(position, shown, file, result));
                    view.fileFinished(mapper.row(position, shown, file, result));
                });
            }
        };
        try {
            ImportReport report = service.importStatements(new ImportRequest(sources, listener, readAgain));
            ui.execute(() -> {
                busy = false;
                last = report;
                view.importFinished(mapper.summary(report));
                onFinished.run();
            });
        } catch (RuntimeException e) {
            ui.execute(() -> {
                busy = false;
                view.showError(ErrorMapper.toErrorVm(e));
                onFinished.run();
            });
        }
    }
}
