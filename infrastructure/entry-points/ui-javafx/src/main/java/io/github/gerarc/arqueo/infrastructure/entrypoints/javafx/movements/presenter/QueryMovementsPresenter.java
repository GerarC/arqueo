package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.domain.movement.model.MovementFilter;
import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper.MovementRowMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.FilterState;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;

/**
 * Runs the movement query for one year (and one account, or all) off the UI thread. It holds the filter state
 * (text, direction, date range, account) and the last answer, and queries again whenever a filter changes.
 */
public final class QueryMovementsPresenter {

    /** What the screen must be able to show. */
    public interface View {

        void showLoading();

        void showMovements(MovementsVm movements);

        void showError(ErrorVm error);
    }

    private final QueryMovementsServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;
    private MovementRowMapper mapper;
    private Integer year;
    private Optional<UUID> fixedAccount = Optional.empty();
    /** When not empty, only the movements of these accounts are shown (the accounts of one institution). */
    private Set<UUID> scope = Set.of();
    private FilterState filters = FilterState.none();
    /** The text and range of the top bar; they outlive an open() and limit every query. */
    private String globalText = "";
    private DateRange globalRange;
    private final Map<UUID, AccountRef> accounts = new HashMap<>();
    private MovementList last;
    private long request;

    public QueryMovementsPresenter(QueryMovementsServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last answer again, if there is one. */
    public void attach(View newView, MovementRowMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        publish();
    }

    /** The names to show in the account column; shows the last answer again with them. */
    public void setAccounts(List<AccountRef> refs) {
        accounts.clear();
        refs.forEach(ref -> accounts.put(ref.accountId(), ref));
        publish();
    }

    /** Starts on a year, for one account or for all of them, with no filters. */
    public void open(int newYear, Optional<UUID> account) {
        this.year = newYear;
        this.fixedAccount = account;
        this.scope = Set.of();
        this.filters = FilterState.none();
        this.last = null;
        run();
    }

    /**
     * Starts on a year limited to a set of accounts (the accounts of one institution), with no filters. The query
     * is the one of the whole year; the rows of other accounts are dropped from the answer, and the row count is
     * the one of what is kept. The truncated flag is the one of the query.
     */
    public void openInstitution(int newYear, Set<UUID> accountIds) {
        this.year = newYear;
        this.fixedAccount = Optional.empty();
        this.scope = Set.copyOf(accountIds);
        this.filters = FilterState.none();
        this.last = null;
        run();
    }

    /** The accounts the movements are limited to; empty when the whole year (or one account) is shown. */
    public Set<UUID> scope() {
        return scope;
    }

    /** Asks again with the same year and filters (after an import, for instance); nothing before the first open. */
    public void refresh() {
        run();
    }

    /** The filters now in force, for a screen that is being rebuilt. */
    public FilterState state() {
        return filters;
    }

    /**
     * The global filter of the top bar: its text and its range, which is intersected with the year on screen
     * (a range that misses the year shows no rows). Kept when another year or account is opened.
     */
    public void setGlobalFilter(String text, DateRange range) {
        String clean = text == null ? "" : text.strip();
        if (clean.equals(globalText) && Objects.equals(range, globalRange)) {
            return;
        }
        globalText = clean;
        globalRange = range;
        run();
    }

    public void setText(String text) {
        String clean = text == null ? "" : text.strip();
        change(new FilterState(clean, filters.direction(), filters.from(), filters.to(), filters.accountId()));
    }

    public void setDirection(MovementDirection direction) {
        change(new FilterState(filters.text(), direction, filters.from(), filters.to(), filters.accountId()));
    }

    public void setDateRange(Optional<LocalDate> from, Optional<LocalDate> to) {
        change(new FilterState(filters.text(), filters.direction(), from, to, filters.accountId()));
    }

    public void setAccount(Optional<UUID> account) {
        change(new FilterState(filters.text(), filters.direction(), filters.from(), filters.to(), account));
    }

    private void change(FilterState next) {
        if (next.equals(filters)) {
            return;
        }
        filters = next;
        run();
    }

    private void run() {
        if (year == null) {
            return;
        }
        int requestedYear = year;
        Optional<DateRange> range = range(requestedYear);
        long mine = ++request;
        if (range.isEmpty()) {
            last = new MovementList(List.of(), false);
            publish();
            return;
        }
        String text = globalText.isEmpty() ? filters.text() : globalText;
        MovementQuery query = new MovementQuery(fixedAccount.or(() -> filters.accountId()),
                range.get(),
                new MovementFilter(Optional.of(text).filter(clean -> !clean.isEmpty()),
                        filters.direction()));
        view.showLoading();
        BackgroundCalls.run(background, ui, () -> service.queryMovements(query), list -> {
            if (mine == request) {
                last = limitedToScope(list);
                publish();
            }
        }, error -> {
            if (mine == request) {
                view.showError(ErrorMapper.toErrorVm(error));
            }
        });
    }

    private MovementList limitedToScope(MovementList list) {
        if (scope.isEmpty()) {
            return list;
        }
        return new MovementList(list.rows().stream().filter(row -> scope.contains(row.accountId())).toList(),
                list.truncated());
    }

    /**
     * The chosen dates kept inside the year (swapped when they come in the wrong order) and inside the global
     * range; empty when nothing of the year is left.
     */
    private Optional<DateRange> range(int forYear) {
        LocalDate first = LocalDate.of(forYear, 1, 1);
        LocalDate lastDay = LocalDate.of(forYear, 12, 31);
        LocalDate from = clamp(filters.from().orElse(first), first, lastDay);
        LocalDate to = clamp(filters.to().orElse(lastDay), first, lastDay);
        DateRange local = from.isAfter(to) ? new DateRange(to, from) : new DateRange(from, to);
        if (globalRange == null) {
            return Optional.of(local);
        }
        LocalDate start = globalRange.from().isAfter(local.from()) ? globalRange.from() : local.from();
        LocalDate end = globalRange.to().isBefore(local.to()) ? globalRange.to() : local.to();
        return start.isAfter(end) ? Optional.empty() : Optional.of(new DateRange(start, end));
    }

    private static LocalDate clamp(LocalDate date, LocalDate min, LocalDate max) {
        return date.isBefore(min) ? min : date.isAfter(max) ? max : date;
    }

    private void publish() {
        if (view != null && last != null && year != null) {
            view.showMovements(mapper.map(year, last, accounts));
        }
    }
}
