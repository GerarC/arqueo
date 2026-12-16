package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import javafx.stage.Window;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

/** What a UI plugin can ask of the window it is shown in. The window implements it. */
public interface UiHost {

    /** The window dialogs should belong to (null before it is shown). */
    Window owner();

    /** Shows the state of the data in the health pill. */
    void health(int alerts, boolean severe);

    /** Sets, or clears with null, the badge of a menu entry. */
    void badge(String entry, String text);

    /** Runs an action another UI plugin offers (for example {@code transfers}). */
    void open(String action);

    /** Something every view shows may have changed (a rule, a transfer): read it all again. */
    void dataChanged();

    /** Statements were imported: every view that depends on what is stored reads it again. */
    void importFinished();

    /** Shows the detail of one movement in the inspector. */
    void inspect(UUID movementId, UUID accountId, LocalDate date);

    /** Goes to the movements of one month of the given kind. */
    void drillDown(YearMonth month, FlowKind kind);

    /** Goes to the movements of the current range of the given kind. */
    void drillDown(FlowKind kind);
}
