package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi;

import io.github.gerarc.arqueo.domain.account.api.LinkPreviousAccountServicePort;
import io.github.gerarc.arqueo.domain.account.api.UpdateAccountAliasServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort;
import io.github.gerarc.arqueo.domain.movement.api.GetBalanceHistoryServicePort;
import io.github.gerarc.arqueo.domain.movement.api.GetMovementDetailServicePort;
import io.github.gerarc.arqueo.domain.movement.api.ListAllMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;

/** The use cases the workbench (navigation, movements, accounts, inspector) reads and writes through. */
public interface WorkbenchServices {

    GetBalanceHistoryServicePort balanceHistory();

    ExportTableServicePort exportTable();

    LinkPreviousAccountServicePort linkPreviousAccount();

    ListAllMovementsServicePort listAllMovements();

    ListYearsServicePort listYears();

    GetMovementDetailServicePort movementDetail();

    QueryMovementsServicePort queryMovements();

    UpdateAccountAliasServicePort updateAccountAlias();

    GetYearOverviewServicePort yearOverview();

    GetCoverageReportServicePort coverageReport();
}
