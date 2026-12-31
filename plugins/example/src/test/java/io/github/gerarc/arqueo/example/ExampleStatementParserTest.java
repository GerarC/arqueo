package io.github.gerarc.arqueo.example;

import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ProductKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.FigureKind;
import io.github.gerarc.arqueo.example.parser.ExampleCardParser;
import io.github.gerarc.arqueo.example.parser.ExampleStatementParser;
import io.github.gerarc.arqueo.pluginapi.domain.parser.exception.StatementFormatException;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.DocumentText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.LineText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.PageText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedStatement;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.WordText;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExampleStatementParserTest {

    private final ExampleStatementParser parser = new ExampleStatementParser();

    @Test
    void readsAMadeUpStatementWithThePositionOfEveryFigure() {
        DocumentText document = document("EXAMPLE BANK DEMO STATEMENT", "Account 0000123456",
                "Period 2031-01-01 to 2031-01-31", "Opening balance 100.00", "2031-01-05 Coffee shop -3.50",
                "2031-01-20 Salary demo 50.00", "Closing balance 146.50");

        assertThat(parser.supports(document)).isTrue();
        List<ParsedStatement> statements = parser.parse(document);

        assertThat(statements).hasSize(1);
        ParsedStatement statement = statements.getFirst();
        assertThat(statement.accountNumber()).isEqualTo("0000123456");
        assertThat(statement.transactions()).hasSize(2);
        assertThat(statement.transactions().getFirst().description()).isEqualTo("Coffee shop");
        assertThat(statement.transactions().getFirst().at().line()).isEqualTo(5);
    }

    @Test
    void reportsALayoutProblemWithItsPosition() {
        DocumentText document = document("EXAMPLE BANK DEMO STATEMENT", "Account 0000123456",
                "Period 2031-01-01 to 2031-01-31", "Opening balance abc");

        assertThatThrownBy(() -> parser.parse(document)).isInstanceOf(StatementFormatException.class)
                .hasMessageContaining("invalidAmount");
    }

    @Test
    void doesNotClaimDocumentsOfOtherFormats() {
        assertThat(parser.supports(document("SOME OTHER BANK", "Account 1"))).isFalse();
    }

    @Test
    void readsAMadeUpCardWithItsDueDateAndMinimumPayment() {
        ParsedStatement statement = new ExampleCardParser().parse(document("EXAMPLE BANK CARD STATEMENT",
                "Card 0000000000001234", "Period 2031-01-01 to 2031-01-31", "Previous balance -100.00",
                "Due date 2031-02-10", "Minimum payment 10.00", "2031-01-05 Book shop -40.00",
                "2031-01-06 Payment 100.00", "New balance -40.00")).getFirst();

        assertThat(statement.kind()).isEqualTo(ProductKind.CREDIT_CARD);
        assertThat(statement.transactions()).hasSize(2);
        assertThat(statement.terms()).extracting(term -> term.value()).containsExactly("2031-02-10");
        assertThat(statement.figures()).extracting(figure -> figure.kind())
                .containsExactly(FigureKind.MINIMUM_PAYMENT);
    }

    private static DocumentText document(String... texts) {
        List<LineText> lines = new ArrayList<>();
        double y = 50;
        for (int i = 0; i < texts.length; i++) {
            List<WordText> words = new ArrayList<>();
            double x = 20;
            for (String token : texts[i].split(" ")) {
                words.add(new WordText(token, x, y, token.length() * 6, 10));
                x += token.length() * 6 + 4;
            }
            lines.add(new LineText(i + 1, words));
            y += 20;
        }
        return new DocumentText("a".repeat(64), List.of(new PageText(1, lines)));
    }
}
