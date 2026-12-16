package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi;

import io.github.gerarc.arqueo.domain.account.api.LinkPreviousAccountServicePort;
import io.github.gerarc.arqueo.domain.account.api.UpdateAccountAliasServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort;
import io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort;
import io.github.gerarc.arqueo.domain.movement.api.GetBalanceHistoryServicePort;
import io.github.gerarc.arqueo.domain.movement.api.GetMovementDetailServicePort;
import io.github.gerarc.arqueo.domain.movement.api.ListAllMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import java.util.List;

/** What the window frame asks of the program that hosts it: use cases, plugin-runtime views and lifecycle announcements. */
public interface ShellServices extends UserPluginServices {


    /** Registers (or renames) the shortcut action that shows a view; see {@link ViewActionRegistrar}. */
    void registerViewAction(String actionId, String title, int position);

    void announceClosing();

    void announceStarted();

    GetBalanceHistoryServicePort balanceHistory();

    ExportTableServicePort exportTable();

    ImportStatementsServicePort importStatements();

    LinkPreviousAccountServicePort linkPreviousAccount();

    ListAllMovementsServicePort listAllMovements();

    ListYearsServicePort listYears();

    GetMovementDetailServicePort movementDetail();

    QueryMovementsServicePort queryMovements();

    java.util.List<io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModuleFactory> uiModules();

    UpdateAccountAliasServicePort updateAccountAlias();

    GetYearOverviewServicePort yearOverview();

    /** A service the UI plugins can ask the window for (the user-plugin runtime, the shortcut use cases). */
    <T> T uiService(Class<T> type);
}
