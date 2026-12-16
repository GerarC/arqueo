package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.mapper;

import io.github.gerarc.arqueo.domain.importing.model.ImportEnded;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished;

import io.github.gerarc.arqueo.domain.data.model.EntityChangedEvent;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.EntityChanged;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRulesAppliedEvent;
import io.github.gerarc.arqueo.domain.importing.model.StatementImportedEvent;
import io.github.gerarc.arqueo.domain.importing.model.StatementRejectedEvent;
import io.github.gerarc.arqueo.domain.shared.model.AppLifecycleEvent;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.ClassificationRulesApplied;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.AppLifecycle;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.StatementImported;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.StatementRejected;
import io.github.gerarc.arqueo.domain.planning.model.BudgetExceededEvent;
import io.github.gerarc.arqueo.domain.shared.model.ViewOpenedEvent;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.ViewOpened;
import io.github.gerarc.arqueo.pluginapi.domain.planning.model.BudgetExceeded;
import java.util.Optional;

/**
 * Turns an event of the application into the event of the contract plugins see, with only what the contract promises.
 * An event the contract does not offer gives nothing. A new event for plugins is one more case here.
 */
public final class PluginEventMapper {

    private PluginEventMapper() {
    }

    public static Optional<ArqueoEvent> toContract(DomainEvent event) {
        return switch (event) {
            case ImportEnded ended -> Optional.of(importFinished(ended.report()));
            case EntityChangedEvent changed -> Optional.of(new EntityChanged(changed.entity(), changed.entityId(),
                    changed.operation().name(), changed.actor()));
            case StatementImportedEvent imported -> Optional.of(new StatementImported(imported.institution(),
                    imported.from(), imported.to(), imported.newMovements()));
            case StatementRejectedEvent rejected -> Optional.of(new StatementRejected(rejected.code()));
            case ClassificationRulesAppliedEvent applied -> Optional.of(new ClassificationRulesApplied(
                    applied.matched(), applied.written(), applied.cleared()));
            case AppLifecycleEvent lifecycle -> Optional.of(new AppLifecycle(lifecycle.closing()));
            case ViewOpenedEvent opened -> Optional.of(new ViewOpened(opened.viewId()));
            case BudgetExceededEvent exceeded -> Optional.of(new BudgetExceeded(exceeded.budgetId().toString(),
                    exceeded.categoryId().toString(), exceeded.month().toString(), exceeded.currency(),
                    exceeded.spent(), exceeded.cap()));
            default -> Optional.empty();
        };
    }

    private static ImportFinished importFinished(ImportReport report) {
        return new ImportFinished(report.importedCount(), report.alreadyImportedCount(), report.failedCount(),
                report.unsupportedCount());
    }
}
