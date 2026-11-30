package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;

/** One word with the line it was read from. */
public record Token(TextWord word, NumberedLine line) {
    public String text() {
        return word.text();
    }

    public SourceRef source(String sha) {
        return new SourceRef(sha, line.page(), line.number());
    }
}
