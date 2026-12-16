package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaSavingsParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser.NuAccountParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser.NuCardParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants;
import io.github.gerarc.arqueo.tools.fixtures.FixtureJson;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Every synthetic fixture must be recognised by exactly one parser: the one named by the file-name prefix.
 * This keeps two parsers from claiming the same document and catches a fixture stored under the wrong name.
 */
class StatementParserDetectionTest {

    // The synthetic fixtures live with the parser module that owns them.
    private static final List<Path> FIXTURE_FOLDERS = List.of(
            Path.of("..", "..", "..", "driven-adapters", "parsers-bancolombia", "src", "test", "resources", "fixtures"),
            Path.of("..", "..", "..", "driven-adapters", "parsers-nu", "src", "test", "resources", "fixtures"));
    private static final String SUFFIX = "-synthetic.json";
    private static final String EXPECTED_SUFFIX = ".expected.json";

    private static final List<StatementParser> PARSERS = List.of(
            new BancolombiaSavingsParser(), new NuAccountParser(), new NuCardParser());

    @Test
    void everyFixtureIsSupportedByExactlyTheParserNamedByItsFileNamePrefix() throws IOException {
        Map<String, StatementParser> byId = Map.of(
                BancolombiaSavingsParserConstants.PARSER_ID, PARSERS.get(0),
                NuAccountParserConstants.ID, PARSERS.get(1),
                NuCardParserConstants.ID, PARSERS.get(2));
        List<Path> fixtures = fixtureFiles();
        assertThat(fixtures).as("fixtures found in %s", FIXTURE_FOLDERS).hasSizeGreaterThanOrEqualTo(2);

        for (Path file : fixtures) {
            String name = file.getFileName().toString();
            String prefix = name.substring(0, name.length() - SUFFIX.length());
            ExtractedDocument document = FixtureJson.read(file);

            List<StatementParser> supporting = PARSERS.stream().filter(p -> p.supports(document)).toList();

            assertThat(byId).as("parser id named by %s", name).containsKey(prefix);
            assertThat(supporting).as("parsers supporting %s", name)
                    .containsExactly(byId.get(prefix));
        }
    }

    @Test
    void anUnrelatedDocumentIsSupportedByNoParser() {
        List<TextWord> words = new ArrayList<>();
        words.add(new TextWord("Hello", 10, 10, 25, 8));
        words.add(new TextWord("world", 40, 10, 25, 8));
        ExtractedDocument unrelated = new ExtractedDocument("0".repeat(64),
                List.of(new PageContent(1, 595, 842, words)));

        assertThat(PARSERS.stream().filter(p -> p.supports(unrelated))).isEmpty();
    }

    /** Fixtures by file name, so a copy kept in two modules is read once. */
    private static List<Path> fixtureFiles() throws IOException {
        Map<String, Path> byName = new TreeMap<>();
        for (Path folder : FIXTURE_FOLDERS) {
            assertThat(folder).as("fixtures folder reachable from the module directory").isDirectory();
            try (Stream<Path> listing = Files.list(folder)) {
                listing.filter(p -> p.getFileName().toString().endsWith(".json"))
                        .filter(p -> !p.getFileName().toString().endsWith(EXPECTED_SUFFIX))
                        .forEach(p -> byName.putIfAbsent(p.getFileName().toString(), p));
            }
        }
        return new ArrayList<>(byName.values());
    }
}
