package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationCandidate;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationOrigin;
import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * A movement the user classified by hand is never offered to the rules, so the rules can never overwrite it; once
 * the manual classification is cleared the movement is a candidate again. Invented data.
 */
class ManualClassificationPrecedenceTest {

    private static final Instant AT = Instant.parse("2031-03-20T12:00:00Z");
    private static final String SHA = sha256Of("manual classification precedence");

    private Path directory;
    private MovementClassificationQueryAdapter queries;
    private MovementClassificationCommandAdapter commands;

    @BeforeEach
    void importAStatementWithTwoMovements() {
        directory = newWorkingDirectory();
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        List<Transaction> transactions = List.of(
                SyntheticData.transaction(SHA, LocalDate.of(2031, 3, 5), "-1000.00", "Compra Ejemplo Uno",
                        TransactionType.UNCLASSIFIED, null, 2, 3),
                SyntheticData.transaction(SHA, LocalDate.of(2031, 3, 9), "-2000.00", "Compra Ejemplo Dos",
                        TransactionType.UNCLASSIFIED, null, 2, 4));
        new DocumentCommandAdapter(database).saveImported(SyntheticData.importOf(SHA, SyntheticData.statement(SHA,
                SyntheticData.account(),
                new StatementPeriod(LocalDate.of(2031, 3, 1), LocalDate.of(2031, 3, 31)), transactions)));
        queries = new MovementClassificationQueryAdapter(database);
        commands = new MovementClassificationCommandAdapter(database);
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    @Test
    void candidatesCarryTheBookingDateTheDayOfMonthConditionReads() {
        assertThat(queries.findRuleCandidates()).extracting(ClassificationCandidate::date)
                .containsExactlyInAnyOrder(LocalDate.of(2031, 3, 5), LocalDate.of(2031, 3, 9));
    }

    @Test
    void candidatesCarryTheDescriptionAsPrintedSoRegularExpressionsCanUseSpaces() {
        assertThat(queries.findRuleCandidates()).extracting(ClassificationCandidate::description)
                .containsExactlyInAnyOrder("Compra Ejemplo Uno", "Compra Ejemplo Dos");
    }

    @Test
    void aManuallyClassifiedMovementLeavesTheCandidatesUntilTheManualClassificationIsCleared() {
        UUID movementId = queries.findRuleCandidates().getFirst().movementId();

        commands.saveManual(new MovementClassification(movementId, Optional.of(TransactionType.PURCHASE),
                Optional.empty(), ClassificationOrigin.MANUAL, Optional.empty()), AT);

        assertThat(queries.findRuleCandidates()).hasSize(1).extracting(ClassificationCandidate::movementId)
                .doesNotContain(movementId);

        commands.clearManual(movementId, AT.plusSeconds(1));

        assertThat(queries.findRuleCandidates()).extracting(ClassificationCandidate::movementId)
                .contains(movementId).hasSize(2);
    }

    @Test
    void aPluginClassificationLeavesTheRulesAloneAndLosesToTheUsersOwnOne() {
        UUID movementId = queries.findRuleCandidates().getFirst().movementId();
        MovementClassification byPlugin = new MovementClassification(movementId, Optional.of(TransactionType.PURCHASE),
                Optional.empty(), ClassificationOrigin.PLUGIN, Optional.empty());

        commands.savePlugin(byPlugin, AT);

        assertThat(queries.findPlugin(movementId)).isPresent();
        assertThat(queries.findRuleCandidates()).extracting(ClassificationCandidate::movementId)
                .doesNotContain(movementId);

        commands.saveManual(new MovementClassification(movementId, Optional.of(TransactionType.UNCLASSIFIED),
                Optional.empty(), ClassificationOrigin.MANUAL, Optional.empty()), AT.plusSeconds(1));
        commands.savePlugin(byPlugin, AT.plusSeconds(2));

        assertThat(queries.findPlugin(movementId)).isEmpty();
        assertThat(queries.findManual(movementId)).isPresent();

        commands.clearManual(movementId, AT.plusSeconds(3));
        commands.savePlugin(byPlugin, AT.plusSeconds(4));
        commands.clearPlugin(movementId, AT.plusSeconds(5));

        assertThat(queries.findPlugin(movementId)).isEmpty();
        assertThat(queries.findRuleCandidates()).extracting(ClassificationCandidate::movementId)
                .contains(movementId);
    }
}
