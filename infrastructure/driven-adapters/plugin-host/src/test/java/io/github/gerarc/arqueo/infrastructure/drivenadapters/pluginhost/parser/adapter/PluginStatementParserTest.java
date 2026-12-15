package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.parser.adapter;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.pluginapi.domain.parser.exception.StatementFormatException;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.DocumentText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedStatement;
import io.github.gerarc.arqueo.pluginapi.domain.parser.spi.StatementParser;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PluginStatementParserTest {

    private static final ExtractedDocument DOCUMENT = new ExtractedDocument("a".repeat(64), List.of(
            new PageContent(1, 600, 800, List.of(new TextWord("HELLO", 10, 20, 30, 10),
                    new TextWord("WORLD", 50, 20, 30, 10), new TextWord("NEXT", 10, 40, 24, 10)))));

    private static StatementParser plugin(boolean supports, Supplier<List<ParsedStatement>> parse) {
        return new StatementParser() {
            public String id() {
                return "demo";
            }

            public boolean supports(DocumentText document) {
                if (!supports) {
                    throw new IllegalStateException("boom");
                }
                // The plugin sees lines with the same numbers the application stores as sources.
                return document.pages().getFirst().lines().get(1).number() == 2
                        && document.pages().getFirst().lines().getFirst().text().equals("HELLO WORLD");
            }

            public List<ParsedStatement> parse(DocumentText document) {
                return parse.get();
            }
        };
    }

    @Test
    void thePluginSeesTheLinesAndANonsenseAnswerIsNotAClaim() {
        assertThat(new PluginStatementParser(plugin(true, List::of)).supports(DOCUMENT)).isTrue();
        assertThat(new PluginStatementParser(plugin(false, List::of)).supports(DOCUMENT)).isFalse();
    }

    @Test
    void aFormatErrorOfThePluginBecomesAParseErrorWithItsPosition() {
        PluginStatementParser parser = new PluginStatementParser(plugin(true, () -> {
            throw new StatementFormatException("badRow", 1, 2);
        }));

        assertThatThrownBy(() -> parser.parse(DOCUMENT)).isInstanceOf(DomainException.class)
                .extracting(e -> ((DomainException) e).code()).isEqualTo("statement.parse.pluginFormat");
    }

    @Test
    void aCrashOrAnEmptyAnswerNeverEscapesAsARawException() {
        assertThatThrownBy(() -> new PluginStatementParser(plugin(true, () -> {
            throw new IllegalStateException("boom");
        })).parse(DOCUMENT)).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> new PluginStatementParser(plugin(true, List::of)).parse(DOCUMENT))
                .isInstanceOf(DomainException.class);
    }
}
