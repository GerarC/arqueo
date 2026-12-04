package io.github.gerarc.arqueo.tools.fixtures;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FixtureJsonTest {

    @TempDir
    Path tempDir;

    @Test
    void writesAndReadsADocumentWithoutLosingAnything() throws IOException {
        ExtractedDocument document = new ExtractedDocument("ab".repeat(32), List.of(
                new PageContent(1, 612.0, 792.0, List.of(
                        new TextWord("DESCRIPCIÓN", 132.3, 189.2, 62.5, 8.0),
                        new TextWord("-.02", 481.8, 207.4, 19.2, 8.0))),
                new PageContent(2, 842.0, 596.0, List.of())));
        Path file = tempDir.resolve("fixture.json");

        FixtureJson.write(document, file);
        ExtractedDocument read = FixtureJson.read(file);

        assertThat(read).isEqualTo(document);
        assertThat(Files.readString(file)).contains("DESCRIPCIÓN");
    }

    @Test
    void readsFromAStream() throws IOException {
        ExtractedDocument document = new ExtractedDocument("cd".repeat(32), List.of(
                new PageContent(1, 100.0, 200.0, List.of(new TextWord("A", 1.0, 2.0, 3.0, 4.0)))));
        Path file = tempDir.resolve("stream.json");
        FixtureJson.write(document, file);

        try (var in = Files.newInputStream(file)) {
            assertThat(FixtureJson.read(in)).isEqualTo(document);
        }
    }
}
