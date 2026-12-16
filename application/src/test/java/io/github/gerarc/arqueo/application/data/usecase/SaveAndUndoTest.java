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

    private final Map<String, Map<String, String>> notes = new HashMap<>();
    private int noteCounter;

    /** An entity whose rows can be created and deleted; a note with the text "bad" is refused. */
    private final EntityWriter noteWriter = new EntityWriter() {
        public String entity() { return "note"; }
        public Set<String> editableFields() { return Set.of("text"); }
        public boolean exists(String id) { return notes.containsKey(id); }
        public Map<String, String> current(String id) { return notes.getOrDefault(id, Map.of()); }
        public void apply(String id, Map<String, String> values) { notes.put(id, Map.copyOf(values)); }
        public boolean creatable() { return true; }
        public String create(Map<String, String> values) {
            if ("bad".equals(values.get("text"))) {
                throw new DataQueryException("data.badValue", "note", "text");
            }
            String id = "n" + (++noteCounter);
            notes.put(id, Map.copyOf(values));
            return id;
        }
        public boolean deletable() { return true; }
        public void delete(String id) { notes.remove(id); }
    };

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

    private final List<EntityWriter> all = List.of(writer, noteWriter);
    private final SaveEntitiesUseCase saveAll = new SaveEntitiesUseCase(all, commands, clock, published::add, queries,
            () -> backups.incrementAndGet());
    private final DeleteEntityUseCase delete = new DeleteEntityUseCase(all, commands, clock, published::add, queries,
            () -> backups.incrementAndGet());
    private final UndoActorChangesUseCase undoAll = new UndoActorChangesUseCase(all, queries, commands, clock);

    @Test
    void aCreationIsUndoneByDeletingAndADeletionByCreatingAgain() {
        String id = new SaveEntityUseCase(all, commands, clock, published::add, queries, () -> { })
                .saveEntity(new SaveEntityCommand("note", Optional.empty(), Map.of("text", "hi"), "plugin-a"));

        assertThat(notes).containsKey(id);
        assertThat(undoAll.undoChangesOf("plugin-a").undone()).isEqualTo(1);
        assertThat(notes).isEmpty();

        notes.put("old", Map.of("text", "kept"));
        delete.deleteEntity(new io.github.gerarc.arqueo.domain.data.model.DeleteEntityCommand("note", "old", "plugin-b"));
        assertThat(notes).isEmpty();

        var result = undoAll.undoChangesOf("plugin-b");

        assertThat(result.conflicts()).isEmpty();
        assertThat(notes.values()).containsExactly(Map.of("text", "kept"));
    }

    @Test
    void aBatchIsOneLogEntryAndIsUndoneAsAWhole() {
        saveAll.saveEntities(new io.github.gerarc.arqueo.domain.data.model.SaveEntitiesCommand("plugin-a", List.of(
                new SaveEntityCommand("note", Optional.empty(), Map.of("text", "one"), "plugin-a"),
                new SaveEntityCommand("movement", Optional.of("m1"), Map.of("categoryId", "food"), "plugin-a")),
                List.of()));

        assertThat(log).hasSize(1);
        assertThat(log.getFirst().operation()).isEqualTo(io.github.gerarc.arqueo.domain.data.model.ChangeOperation.BATCH);
        assertThat(notes).hasSize(1);
        assertThat(rows.get("m1")).containsEntry("categoryId", "food");

        assertThat(undoAll.undoChangesOf("plugin-a").undone()).isEqualTo(1);

        assertThat(notes).isEmpty();
        assertThat(rows.get("m1")).isEmpty();
    }

    @Test
    void aBatchWithAnInvalidChangeLeavesNothingBehind() {
        assertThatThrownBy(() -> saveAll.saveEntities(new io.github.gerarc.arqueo.domain.data.model.SaveEntitiesCommand(
                "plugin-a", List.of(
                        new SaveEntityCommand("movement", Optional.of("m1"), Map.of("categoryId", "food"), "plugin-a"),
                        new SaveEntityCommand("note", Optional.empty(), Map.of("text", "bad"), "plugin-a")),
                List.of()))).isInstanceOf(DataQueryException.class);

        assertThat(rows.get("m1")).isEmpty();
        assertThat(log).isEmpty();
        assertThat(published).isEmpty();
    }

    @Test
    void aBatchOverTheUsersThresholdWaitsUntilTheUserAnswers() {
        var pending = new io.github.gerarc.arqueo.application.data.utils.PendingWrites();
        SaveEntitiesUseCase guarded = new SaveEntitiesUseCase(all, commands, clock, published::add, queries,
                () -> { }, () -> 1, pending);
        var command = new io.github.gerarc.arqueo.domain.data.model.SaveEntitiesCommand("plugin-a", List.of(
                new SaveEntityCommand("note", Optional.empty(), Map.of("text", "one"), "plugin-a"),
                new SaveEntityCommand("note", Optional.empty(), Map.of("text", "two"), "plugin-a")), List.of());

        assertThatThrownBy(() -> guarded.saveEntities(command)).isInstanceOf(DataQueryException.class)
                .extracting(e -> ((DataQueryException) e).code()).isEqualTo("data.needsConfirmation");
        assertThat(notes).isEmpty();
        assertThat(log).isEmpty();
        assertThat(pending.all()).singleElement().satisfies(write -> assertThat(write.size()).isEqualTo(2));

        var confirm = new ConfirmPendingWriteUseCase(pending, guarded);
        confirm.answerPendingWrite(pending.all().getFirst().id(), true);

        assertThat(notes).hasSize(2);
        assertThat(log).hasSize(1);
        assertThat(pending.all()).isEmpty();

        // A batch at the threshold goes straight in, and a rejected one is dropped without a trace.
        guarded.saveEntities(new io.github.gerarc.arqueo.domain.data.model.SaveEntitiesCommand("plugin-a", List.of(
                new SaveEntityCommand("note", Optional.empty(), Map.of("text", "three"), "plugin-a")), List.of()));
        assertThat(notes).hasSize(3);
        assertThatThrownBy(() -> guarded.saveEntities(command)).isInstanceOf(DataQueryException.class);
        confirm.answerPendingWrite(pending.all().getFirst().id(), false);
        assertThat(notes).hasSize(3);
        assertThat(pending.all()).isEmpty();
    }
}
