package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.mapper;

import io.github.gerarc.arqueo.domain.importing.model.ImportEnded;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished;

import io.github.gerarc.arqueo.domain.data.model.EntityChangedEvent;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.EntityChanged;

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
            default -> Optional.empty();
        };
    }

    private static ImportFinished importFinished(ImportReport report) {
        return new ImportFinished(report.importedCount(), report.alreadyImportedCount(), report.failedCount(),
                report.unsupportedCount());
    }
}
