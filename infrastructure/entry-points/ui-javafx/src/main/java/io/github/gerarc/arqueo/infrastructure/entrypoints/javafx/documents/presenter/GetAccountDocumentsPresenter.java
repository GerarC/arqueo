package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.presenter;

import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.AccountYear;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.mapper.DocumentsMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.viewmodel.DocumentsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;

/** Loads the statements of one account for one year (from the year overview, one entry per currency) off the UI
 * thread. */
public final class GetAccountDocumentsPresenter {

    /** What the screen must be able to show. */
    public interface View {

        void showLoading();

        void showDocuments(DocumentsVm documents);

        void showError(ErrorVm error);
    }

    private final GetYearOverviewServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;
    private DocumentsMapper mapper;
    private UUID accountId;
    private Integer year;
    private boolean loaded;
    private List<AccountYear> last = List.of();
    private long request;

    public GetAccountDocumentsPresenter(GetYearOverviewServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last answer again, if there is one. */
    public void attach(View newView, DocumentsMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        publish();
    }

    /** Loads an account and year; when it is the one already loaded, the last answer is shown again instead. */
    public void load(UUID newAccountId, int newYear) {
        if (newAccountId.equals(accountId) && Integer.valueOf(newYear).equals(year) && loaded) {
            publish();
            return;
        }
        this.accountId = newAccountId;
        this.year = newYear;
        this.loaded = false;
        this.last = List.of();
        run();
    }

    /** Loads the same account and year again (after an import); nothing before the first load. */
    public void refresh() {
        run();
    }

    private void run() {
        if (accountId == null || year == null) {
            return;
        }
        UUID requestedAccount = accountId;
        int requestedYear = year;
        long mine = ++request;
        view.showLoading();
        BackgroundCalls.run(background, ui, () -> service.getYearOverview(requestedYear).accounts().stream()
                .filter(account -> account.accountId().equals(requestedAccount))
                .sorted(Comparator.comparing(account -> account.currency().getCurrencyCode())).toList(), found -> {
                    if (mine == request) {
                        last = found;
                        loaded = true;
                        publish();
                    }
                }, error -> {
                    if (mine == request) {
                        view.showError(ErrorMapper.toErrorVm(error));
                    }
                });
    }

    private void publish() {
        if (view != null && loaded) {
            view.showDocuments(last.isEmpty() ? mapper.none() : mapper.map(last));
        }
    }
}
