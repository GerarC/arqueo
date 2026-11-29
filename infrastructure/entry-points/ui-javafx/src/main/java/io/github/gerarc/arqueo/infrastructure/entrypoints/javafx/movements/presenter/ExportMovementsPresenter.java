package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter;

import io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort;
import io.github.gerarc.arqueo.domain.movement.api.ListAllMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper.MovementExportMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.QueryMovementsPresenter.ExportRequest;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;

/**
 * Exports what a movements table shows to a CSV file, off the UI thread: it asks for every movement the table filter
 * keeps (no row cap), limits them to the accounts of the institution when the table is limited to one, turns them into
 * a table of text and writes the file.
 */
public final class ExportMovementsPresenter {

    /** What the screen is told when the export ends. */
    public interface Result {

        void exported(Path file, int rows);

        void failed(ErrorVm error);
    }

    private final ListAllMovementsServicePort movements;
    private final ExportTableServicePort exporter;
    private final Executor background;
    private final Executor ui;

    public ExportMovementsPresenter(ListAllMovementsServicePort movements, ExportTableServicePort exporter,
            Executor background, Executor ui) {
        this.movements = Objects.requireNonNull(movements, "movements");
        this.exporter = Objects.requireNonNull(exporter, "exporter");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void export(ExportRequest request, Path target, MovementExportMapper mapper, Result result) {
        BackgroundCalls.run(background, ui, () -> {
            MovementList list = movements.listAllMovements(request.query());
            List<MovementView> rows = request.scope().isEmpty() ? list.rows()
                    : list.rows().stream().filter(row -> request.scope().contains(row.accountId())).toList();
            exporter.exportTable(target, mapper.map(rows));
            return rows.size();
        }, count -> result.exported(target, count), error -> result.failed(ErrorMapper.toErrorVm(error)));
    }
}
