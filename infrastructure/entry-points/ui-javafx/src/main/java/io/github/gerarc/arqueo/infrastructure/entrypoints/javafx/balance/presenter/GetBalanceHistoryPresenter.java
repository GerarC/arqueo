package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.presenter;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.api.GetBalanceHistoryServicePort;
import io.github.gerarc.arqueo.domain.movement.model.BalanceHistory;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.mapper.BalanceMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.viewmodel.BalanceVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;

/** Loads the balance history of one account (one per currency) over one calendar year off the UI thread and keeps the last answer. */
public final class GetBalanceHistoryPresenter {

    /** What the screen must be able to show. */
    public interface View {

        void showLoading();

        /** One chart per currency of the account; never empty (one chart means a single-currency account). */
        void showBalances(List<BalanceVm> balances);

        void showError(ErrorVm error);
    }

    private final GetBalanceHistoryServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;
    private BalanceMapper mapper;
    private UUID accountId;
    private Integer year;
    private String label = "";
    /** The range of the top bar, intersected with the year on screen; null means the whole year. */
    private DateRange globalRange;
    private List<BalanceHistory> last;
    private long request;

    public GetBalanceHistoryPresenter(GetBalanceHistoryServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last answer again, if there is one. */
    public void attach(View newView, BalanceMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        publish();
    }

    /** Loads the year of an account; when it is the one already loaded, the last answer is shown again instead. */
    public void load(UUID newAccountId, String accountLabel, int newYear) {
        this.label = accountLabel;
        if (newAccountId.equals(accountId) && Integer.valueOf(newYear).equals(year) && last != null) {
            publish();
            return;
        }
        this.accountId = newAccountId;
        this.year = newYear;
        this.last = null;
        run();
    }

    /** The range of the top bar: the balance covers its overlap with the year; asks again when it changed. */
    public void setGlobalRange(DateRange range) {
        if (Objects.equals(range, globalRange)) {
            return;
        }
        globalRange = range;
        run();
    }

    /** Loads the same account and year again (after an import); nothing before the first load. */
    public void refresh() {
        run();
    }

    /** The name of the line changed (rename, language); shows the last answer again with it. */
    public void relabel(String accountLabel) {
        this.label = accountLabel;
        publish();
    }

    private void run() {
        if (accountId == null || year == null) {
            return;
        }
        UUID requestedAccount = accountId;
        LocalDate first = LocalDate.of(year, 1, 1);
        LocalDate lastDay = LocalDate.of(year, 12, 31);
        LocalDate from = globalRange != null && globalRange.from().isAfter(first) ? globalRange.from() : first;
        LocalDate to = globalRange != null && globalRange.to().isBefore(lastDay) ? globalRange.to() : lastDay;
        long mine = ++request;
        if (from.isAfter(to)) {
            // Nothing of the year is in the range: no query, an empty history.
            last = List.of();
            publish();
            return;
        }
        DateRange range = new DateRange(from, to);
        view.showLoading();
        BackgroundCalls.run(background, ui, () -> service.getBalanceHistory(requestedAccount, range), history -> {
            if (mine == request) {
                last = history;
                publish();
            }
        }, error -> {
            if (mine == request) {
                view.showError(ErrorMapper.toErrorVm(error));
            }
        });
    }

    private void publish() {
        if (view != null && last != null) {
            view.showBalances(mapper.mapAll(label, last));
        }
    }
}
