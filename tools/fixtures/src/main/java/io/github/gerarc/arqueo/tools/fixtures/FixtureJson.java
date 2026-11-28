package io.github.gerarc.arqueo.tools.fixtures;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import tools.jackson.databind.json.JsonMapper;

/** Reads and writes the output of a PDF extraction as JSON, the format of parser fixtures. */
public final class FixtureJson {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private FixtureJson() {
    }

    public static ExtractedDocument read(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return MAPPER.readValue(reader, ExtractedDocument.class);
        }
    }

    public static ExtractedDocument read(InputStream in) throws IOException {
        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return MAPPER.readValue(reader, ExtractedDocument.class);
        }
    }

    public static void write(ExtractedDocument document, Path file) throws IOException {
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(writer, document);
        }
    }
}
