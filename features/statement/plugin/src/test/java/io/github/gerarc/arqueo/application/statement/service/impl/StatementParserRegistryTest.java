package io.github.gerarc.arqueo.application.statement.service.impl;

import io.github.gerarc.arqueo.application.statement.service.StatementParserRegistry;
import io.github.gerarc.arqueo.application.statement.service.impl.DefaultStatementParserRegistry;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.exception.AmbiguousStatementException;
import io.github.gerarc.arqueo.domain.statement.exception.UnsupportedStatementException;
import io.github.gerarc.arqueo.domain.statement.model.*;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StatementParserRegistryTest {

    private static final String HASH = "a".repeat(64);
    private static final ExtractedDocument DOCUMENT = new ExtractedDocument(HASH, List.of());

    private static Statement sampleStatement(String institution) {
        SourceRef ref = new SourceRef(HASH, 1, 1);
        SourcedMoney zero = new SourcedMoney(Money.of("0", "COP"), ref);
        return new AccountStatement(
                HASH,
                new Account(new Institution(institution), AccountKind.SAVINGS, "1234", HASH),
                new StatementPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)),
                zero, zero, List.of(),
                new AccountStatementSummary(zero, zero),
                ReconciliationStatus.RECONCILED);
    }

    private static StatementParser parser(String id, boolean supports) {
        return new StatementParser() {
            @Override
            public String id() {
                return id;
            }

            @Override
            public boolean supports(ExtractedDocument document) {
                return supports;
            }

            @Override
            public List<Statement> parse(ExtractedDocument document) {
                return List.of(sampleStatement(id));
            }
        };
    }

    @Test
    void usesTheOnlyParserThatSupportsTheDocument() {
        StatementParserRegistry registry = new DefaultStatementParserRegistry(
                List.of(parser("first", false), parser("second", true), parser("third", false)));

        assertThat(registry.select(DOCUMENT).id()).isEqualTo("second");
        assertThat(registry.parse(DOCUMENT)).singleElement()
                .satisfies(statement -> assertThat(statement.account().institution().code()).isEqualTo("second"));
    }

    @Test
    void returnsEveryStatementOfTheSelectedParserInItsOrder() {
        List<Statement> sections = List.of(sampleStatement("first-section"), sampleStatement("second-section"));
        StatementParser multi = new StatementParser() {
            @Override
            public String id() {
                return "multi";
            }

            @Override
            public boolean supports(ExtractedDocument document) {
                return true;
            }

            @Override
            public List<Statement> parse(ExtractedDocument document) {
                return sections;
            }
        };

        assertThat(new DefaultStatementParserRegistry(List.of(multi)).parse(DOCUMENT)).containsExactlyElementsOf(sections);
    }

    @Test
    void failsWhenNoParserSupportsTheDocument() {
        StatementParserRegistry registry = new DefaultStatementParserRegistry(List.of(parser("first", false)));

        assertThatThrownBy(() -> registry.parse(DOCUMENT)).isInstanceOf(UnsupportedStatementException.class);
        assertThatThrownBy(() -> new DefaultStatementParserRegistry(List.of()).select(DOCUMENT))
                .isInstanceOf(UnsupportedStatementException.class);
    }

    @Test
    void failsInsteadOfPickingTheFirstWhenSeveralParsersSupportTheDocument() {
        StatementParserRegistry registry = new DefaultStatementParserRegistry(
                List.of(parser("first", true), parser("second", true)));

        assertThatThrownBy(() -> registry.select(DOCUMENT))
                .isInstanceOfSatisfying(AmbiguousStatementException.class,
                        e -> assertThat(e.params()).containsEntry("parsers", "first,second"));
    }

    @Test
    void rejectsTwoParsersWithTheSameId() {
        assertThatThrownBy(() -> new DefaultStatementParserRegistry(List.of(parser("same", true), parser("same", false))))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
