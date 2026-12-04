package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.mapper.DocumentsMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.presenter.GetAccountDocumentsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.viewmodel.DocumentRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.viewmodel.DocumentsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.atom.CopyableText;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The statements of one account in one year, with the gaps and balance breaks below the table. The logic lives in
 * the {@link GetAccountDocumentsPresenter}.
 */
public final class DocumentsController implements View {

    private final Messages messages;
    private final CodeMessages codes;
    private final DocumentsMapper mapper;
    private final GetAccountDocumentsPresenter presenter;
    private final DataTable<DocumentRowVm> table = new DataTable<>();
    private final VBox notice = new VBox(6);
    private final VBox notes = new VBox(8);
    private final VBox root = new VBox(8);
    private CompletableFuture<Void> expected;

    public DocumentsController(Messages messages, DocumentsMapper mapper, GetAccountDocumentsPresenter presenter) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.mapper = mapper;
        this.presenter = presenter;
        table.nodeColumn(messages.get("documents.column.period"), row -> new Label(row.periodText()),
                        Comparator.comparing(DocumentRowVm::from))
                .column(messages.get("documents.column.parser"), DocumentRowVm::parserText)
                .nodeColumn(messages.get("documents.column.status"), this::statusCell, null)
                .nodeColumn(messages.get("documents.column.hash"), this::hashCell, null)
                .placeholder(messages.get("documents.empty"), messages.get("documents.empty.hint"));
        VBox.setVgrow(table, Priority.ALWAYS);
        root.getChildren().addAll(notice, table, notes);
    }

    public Region root() {
        return root;
    }

    /** Connects to the presenter and shows its last answer again. */
    public void start() {
        presenter.attach(this, mapper);
    }

    public void load(UUID accountId, int year) {
        presenter.load(accountId, year);
    }

    public void refresh() {
        presenter.refresh();
    }

    /** A future that completes with the next answer of the presenter (used by the startup check). */
    public CompletableFuture<Void> expectResult() {
        expected = new CompletableFuture<>();
        return expected;
    }

    @Override
    public void showLoading() {
        notice.getChildren().clear();
    }

    @Override
    public void showDocuments(DocumentsVm documents) {
        notice.getChildren().clear();
        table.setItems(documents.rows());
        notes.getChildren().clear();
        addNote(messages.get("documents.gaps.title"), Tone.WARNING, documents.gaps());
        addNote(messages.get("documents.breaks.title"), Tone.DANGER, documents.balanceBreaks());
        complete(null);
    }

    @Override
    public void showError(ErrorVm error) {
        table.setItems(List.of());
        notes.getChildren().clear();
        String text = codes.describe(error.code(), error.params());
        notice.getChildren().setAll(new Banner(Tone.DANGER, messages.get("documents.loadError", text)));
        complete(new IllegalStateException(text));
    }

    private void addNote(String title, Tone tone, List<String> lines) {
        if (lines.isEmpty()) {
            return;
        }
        VBox box = new VBox(2);
        lines.forEach(line -> box.getChildren().add(new Label(line)));
        notes.getChildren().add(new Card(title, box, tone));
    }

    private Node statusCell(DocumentRowVm row) {
        return new Badge(row.statusText(), row.statusTone());
    }

    private Node hashCell(DocumentRowVm row) {
        return new CopyableText(row.shaPrefix(), row.sha(), messages.get("documents.hash.copy"));
    }

    private void complete(Throwable error) {
        CompletableFuture<Void> waiting = expected;
        if (waiting != null) {
            expected = null;
            if (error == null) {
                waiting.complete(null);
            } else {
                waiting.completeExceptionally(error);
            }
        }
    }
}
