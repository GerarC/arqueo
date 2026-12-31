package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.utils;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.utils.constants.DashboardFilterConstants.EARLIEST;
import static io.github.gerarc.arqueo.domain.coverage.utils.constants.YearConstants.ALL_YEARS;
import java.util.function.Consumer;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountViewController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiViewIds;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.DashboardFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.controller.MovementInspectorController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.controller.MovementsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.controller.NavigationController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.YearNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.controller.YearOverviewController;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import java.time.LocalDate;

/** Cross-filtering: takes the user from a chart or a table of one view to the movements it stands for. */
public final class CrossFilter {

    private final MovementInspectorController inspector;
    private final DashboardFilter filter;
    private final ViewScope scope;
    private final NavigationController navigation;
    private final Consumer<String> showView;
    private final AccountViewController accountView;
    private final YearOverviewController yearView;
    private final MovementsController combinedMovements;
    private final MovementsController accountMovements;

    public CrossFilter(MovementInspectorController inspector, DashboardFilter filter, ViewScope scope,
            NavigationController navigation, Consumer<String> showView, AccountViewController accountView,
            YearOverviewController yearView, MovementsController combinedMovements,
            MovementsController accountMovements) {
        this.inspector = inspector;
        this.filter = filter;
        this.scope = scope;
        this.navigation = navigation;
        this.showView = showView;
        this.accountView = accountView;
        this.yearView = yearView;
        this.combinedMovements = combinedMovements;
        this.accountMovements = accountMovements;
    }

    /**
     * Shows the movements of a range, limited to the inflows or the outflows when the kind says so. The range becomes
     * the one of the top bar, and the year of the range is selected in the tree unless what is selected already is
     * of that year.
     */
    public void toMovements(LocalDate from, LocalDate to, FlowKind kind) {
        inspector.hide();
        // The tree sets its own period when it is selected, so the range asked for is set after it.
        if (from.equals(EARLIEST)) {
            navigation.select(new YearNode(ALL_YEARS));
        } else if (scope.shown() == null || scope.shown().year() != ALL_YEARS && scope.shown().year() != from.getYear()) {
            navigation.select(new YearNode(from.getYear()));
        }
        filter.setCustom(from, to);
        showView.accept(UiViewIds.ACCOUNTS);
        if (scope.shown() instanceof AccountNode) {
            accountView.showMovementsTab();
        } else {
            yearView.showMovementsTab();
        }
        MovementDirection direction = kind == FlowKind.INCOME ? MovementDirection.INFLOWS
                : kind == FlowKind.EXPENSE ? MovementDirection.OUTFLOWS : MovementDirection.ALL;
        combinedMovements.applyDirection(direction);
        accountMovements.applyDirection(direction);
    }
}
