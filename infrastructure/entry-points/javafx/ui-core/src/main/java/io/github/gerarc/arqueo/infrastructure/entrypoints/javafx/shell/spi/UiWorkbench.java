package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;
import java.util.UUID;

/** What the window asks of the workbench module: the navigation, the filters and the movements it owns. */
public interface UiWorkbench {

    /** Asks for the years and accounts again; the answer arrives through the navigation. */
    void loadNavigation();

    /** The name an account is shown with, when it is in the navigation. */
    Optional<String> accountLabel(UUID accountId);

    /** Shows the detail of one movement in the inspector. */
    void inspect(UUID movementId, UUID accountId, LocalDate date);

    /** Goes to the movements of one month of the given kind. */
    void drillDown(YearMonth month, FlowKind kind);

    /** Goes to the movements of the current range of the given kind. */
    void drillDown(FlowKind kind);

    /** Shows the movements of one category in a period; an empty category stands for the uncategorised ones. */
    void drillDownCategory(Optional<UUID> category, DateRange range);

    /** The data changed under the filters: hand them to the views again. */
    void dataChanged();

    /** See {@link UiHost#showAll()}. */
    void showAll();

    /** See {@link UiHost#drillDownSeries}. */
    void drillDownSeries(String description, Optional<UUID> category, FlowKind kind);

    /** See {@link UiHost#drillDownDates}. */
    void drillDownDates(DateRange range);
}
