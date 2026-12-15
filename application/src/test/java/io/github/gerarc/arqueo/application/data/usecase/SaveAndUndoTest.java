package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.data.utils.EntityWriter;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.SaveEntityCommand;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Saving goes through the writer and is logged; undoing reverts what is still as the change left it. */
class SaveAndUndoTest {

    private final Map<String, Map<String, String>> rows = new HashMap<>(Map.of("m1", Map.of(), "m2", Map.of()));
    private final List<ChangeRecord> log = new ArrayList<>();
    private final java.util.concurrent.atomic.AtomicInteger backups = new java.util.concurrent.atomic.AtomicInteger();
    private final List<Object> published = new ArrayList<>();
    private final ClockPort clock = () -> Instant.parse("2031-01-01T00:00:00Z");

    private final EntityWriter writer = new EntityWriter() {
        public String entity() { return "movement"; }
        public Set<String> editableFields() { return Set.of("categoryId"); }
        public boolean exists(String id) { return rows.containsKey(id); }
        public Map<String, String> current(String id) { return rows.get(id); }
        public void apply(String id, Map<String, String> values) { rows.put(id, Map.copyOf(values)); }
    };

    private final ChangeLogCommandPort commands = new ChangeLogCommandPort() {
        public void record(ChangeRecord change) { log.add(0, change); }
        public void markUndone(UUID id, Instant at) {
            log.replaceAll(change -> change.id().equals(id) ? new ChangeRecord(change.id(), change.at(),
                    change.actor(), change.entity(), change.entityId(), change.operation(), change.before(),
                    change.after(), true) : change);
        }
    };
    private final ChangeLogQueryPort queries = actor -> log.stream().filter(c -> c.actor().equals(actor)).toList();

    private final SaveEntityUseCase save = new SaveEntityUseCase(List.of(writer), commands, clock, published::add, queries, () -> backups.incrementAndGet());
    private final UndoActorChangesUseCase undo = new UndoActorChangesUseCase(List.of(writer), queries, commands, clock);

    private void set(String id, String category) {
        save.saveEntity(new SaveEntityCommand("movement", Optional.of(id), Map.of("categoryId", category), "plugin-a"));
    }

    @Test
    void aSaveChangesTheRowThroughTheWriterAndLogsBeforeAndAfter() {
        set("m1", "food");

        assertThat(rows.get("m1")).containsEntry("categoryId", "food");
        assertThat(published).singleElement().isInstanceOf(io.github.gerarc.arqueo.domain.data.model.EntityChangedEvent.class);
        assertThat(log).singleElement().satisfies(change -> {
            assertThat(change.actor()).isEqualTo("plugin-a");
            assertThat(change.before()).isEmpty();
            assertThat(change.after()).containsEntry("categoryId", "food");
        });
    }

    @Test
    void aBackupIsTakenBeforeTheFirstWriteOfAPluginOnly() {
        set("m1", "a");
        set("m2", "b");
        save.saveEntity(new SaveEntityCommand("movement", Optional.of("m1"), Map.of("categoryId", "c"), "app"));

        assertThat(backups.get()).isEqualTo(1);
    }

    @Test
    void anUnknownEntityAFieldThatIsNotEditableOrAMissingRowIsRefused() {
        assertThatThrownBy(() -> save.saveEntity(new SaveEntityCommand("account", Optional.of("a"), Map.of(), "p")))
                .isInstanceOfSatisfying(DataQueryException.class, e -> assertThat(e.code()).isEqualTo("data.notEditable"));
        assertThatThrownBy(() -> save.saveEntity(new SaveEntityCommand("movement", Optional.of("m1"),
                Map.of("amount", "1"), "p"))).isInstanceOfSatisfying(DataQueryException.class,
                e -> assertThat(e.code()).isEqualTo("data.unknownField"));
        assertThatThrownBy(() -> save.saveEntity(new SaveEntityCommand("movement", Optional.of("zz"), Map.of(), "p")))
                .isInstanceOfSatisfying(DataQueryException.class, e -> assertThat(e.code()).isEqualTo("data.notFound"));
        assertThat(log).isEmpty();
    }

    @Test
    void undoRevertsWhatIsUntouchedAndLeavesWhatTheUserChangedSince() {
        set("m1", "food");
        set("m2", "travel");
        rows.put("m2", Map.of("categoryId", "chosen-by-the-user"));

        var result = undo.undoChangesOf("plugin-a");

        assertThat(result.undone()).isEqualTo(1);
        assertThat(result.conflicts()).containsExactly("movement:m2");
        assertThat(rows.get("m1")).isEmpty();
        assertThat(rows.get("m2")).containsEntry("categoryId", "chosen-by-the-user");
        assertThat(undo.undoChangesOf("plugin-a").undone()).isZero();
    }
}
