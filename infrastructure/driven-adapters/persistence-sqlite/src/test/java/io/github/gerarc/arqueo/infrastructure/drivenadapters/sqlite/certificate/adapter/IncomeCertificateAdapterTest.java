package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.adapter;

import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static org.assertj.core.api.Assertions.assertThat;

/** The stored income certificates (V0010): round trip by year, and a re-import retires the old row. */
class IncomeCertificateAdapterTest {

    private static final Instant AT = Instant.parse("2031-01-01T10:00:00Z");

    private Path directory;
    private IncomeCertificateCommandAdapter commands;
    private IncomeCertificateQueryAdapter queries;

    @BeforeEach
    void newDatabase() {
        directory = newWorkingDirectory();
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        commands = new IncomeCertificateCommandAdapter(database);
        queries = new IncomeCertificateQueryAdapter(database);
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    private static IncomeCertificate certificate(String hashChar, int year, String gross) {
        return new IncomeCertificate(hashChar.repeat(64), year, LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31),
                Map.of(52, new BigDecimal(gross), 60, new BigDecimal("12.50")));
    }

    @Test
    void savedCertificateIsReadByYearWithItsBoxesAndPeriod() {
        IncomeCertificate saved = certificate("a", 2031, "1000");
        commands.save(saved, AT);
        commands.save(certificate("b", 2032, "5"), AT);

        assertThat(queries.findByYear(2031)).containsExactly(saved);
    }

    @Test
    void importingTheSameFileAgainRetiresTheOldRow() {
        commands.save(certificate("a", 2031, "1000"), AT);
        IncomeCertificate again = certificate("a", 2031, "1100");
        commands.save(again, AT.plusSeconds(1));
        IncomeCertificate other = certificate("c", 2031, "7");
        commands.save(other, AT.plusSeconds(2));

        assertThat(queries.findByYear(2031)).containsExactly(again, other);
    }
}
