package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.mapper;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRulesAppliedEvent;
import io.github.gerarc.arqueo.domain.importing.model.StatementImportedEvent;
import io.github.gerarc.arqueo.domain.importing.model.StatementRejectedEvent;
import io.github.gerarc.arqueo.domain.shared.model.AppLifecycleEvent;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.ClassificationRulesApplied;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.AppLifecycle;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.StatementImported;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.StatementRejected;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PluginEventMapperTest {

    @Test
    void theNewEventsReachPluginsWithOnlyWhatTheContractPromises() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 1, 31);

        assertThat(PluginEventMapper.toContract(new StatementImportedEvent("example-bank", from, to, 4)))
                .contains(new StatementImported("example-bank", from, to, 4));
        assertThat(PluginEventMapper.toContract(new StatementRejectedEvent("import.notReconciled")))
                .contains(new StatementRejected("import.notReconciled"));
        assertThat(PluginEventMapper.toContract(new ClassificationRulesAppliedEvent(5, 3, 1)))
                .contains(new ClassificationRulesApplied(5, 3, 1));
        assertThat(PluginEventMapper.toContract(new AppLifecycleEvent(true))).contains(new AppLifecycle(true));
    }
}
