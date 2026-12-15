package io.github.gerarc.arqueo.example;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.example.parser.ExampleStatementParser;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExampleStatementParserTest {

    private final ExampleStatementParser parser = new ExampleStatementParser();

    @Test
    void readsAndReconcilesAMadeUpStatement() {
        ExtractedDocument document = document("EXAMPLE BANK DEMO STATEMENT", "Account 0000123456",
                "Period 2031-01-01 to 2031-01-31", "Opening balance 100.00", "2031-01-05 Coffee shop -3.50",
                "2031-01-20 Salary demo 50.00", "Closing balance 146.50");

        assertThat(parser.supports(document)).isTrue();
        List<Statement> statements = parser.parse(document);

        assertThat(statements).hasSize(1);
        AccountStatement statement = (AccountStatement) statements.getFirst();
        assertThat(statement.transactions()).hasSize(2);
        assertThat(statement.transactions().getFirst().description()).isEqualTo("Coffee shop");
        assertThat(statement.account().last4()).isEqualTo("3456");
    }

    @Test
    void rejectsAStatementWhoseBalancesDoNotAddUp() {
        ExtractedDocument document = document("EXAMPLE BANK DEMO STATEMENT", "Account 0000123456",
                "Period 2031-01-01 to 2031-01-31", "Opening balance 100.00", "2031-01-05 Coffee shop -3.50",
                "Closing balance 99.00");

        assertThatThrownBy(() -> parser.parse(document)).isInstanceOf(StatementReconciliationException.class);
    }

    @Test
    void doesNotClaimDocumentsOfOtherFormats() {
        assertThat(parser.supports(document("SOME OTHER BANK", "Account 1"))).isFalse();
    }

    private static ExtractedDocument document(String... lines) {
        List<TextWord> words = new ArrayList<>();
        double y = 50;
        for (String line : lines) {
            double x = 20;
            for (String token : line.split(" ")) {
                words.add(new TextWord(token, x, y, token.length() * 6, 10));
                x += token.length() * 6 + 4;
            }
            y += 20;
        }
        return new ExtractedDocument("a".repeat(64), List.of(new PageContent(1, 600, 800, words)));
    }
}
