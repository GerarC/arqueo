package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.importing.adapter;

import io.github.gerarc.arqueo.domain.importing.model.AlreadyImported;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ImportEventAdapterTest {

    @Test
    void everyListenerIsToldTheCountsEvenWhenAnEarlierOneFails() {
        ImportEventAdapter adapter = new ImportEventAdapter();
        List<ImportFinished> told = new ArrayList<>();
        adapter.listen(List.of(event -> {
            throw new IllegalStateException("a listener that fails");
        }, told::add));

        adapter.importFinished(new ImportReport(List.of(new AlreadyImported("a".repeat(64)))));

        assertThat(told).containsExactly(new ImportFinished(0, 1, 0, 0));
    }
}
