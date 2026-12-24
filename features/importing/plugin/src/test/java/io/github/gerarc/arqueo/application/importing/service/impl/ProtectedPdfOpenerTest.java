package io.github.gerarc.arqueo.application.importing.service.impl;

import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.Reason;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProtectedPdfOpenerTest {

    private static final Path FILE = Path.of("synthetic.pdf");
    private static final String RIGHT = "synthetic-right";
    private static final ExtractedDocument DOCUMENT = new ExtractedDocument("a".repeat(64), List.of());

    /** A protected file that only the right password opens. */
    private final PdfTextExtractor protectedFile = (file, password) -> {
        if (password.isEmpty()) {
            throw new PdfExtractionException(Reason.PASSWORD_REQUIRED, Map.of());
        }
        if (!new String(password.get()).equals(RIGHT)) {
            throw new PdfExtractionException(Reason.WRONG_PASSWORD, Map.of());
        }
        return DOCUMENT;
    };

    private static final class Provider implements PdfPasswordProvider {
        private final List<String> candidates;
        private final List<String> answers;
        private final List<String> accepted = new ArrayList<>();
        private int asked;

        Provider(List<String> candidates, List<String> answers) {
            this.candidates = candidates;
            this.answers = new ArrayList<>(answers);
        }

        @Override
        public List<char[]> candidates() {
            return candidates.stream().map(String::toCharArray).toList();
        }

        @Override
        public Optional<char[]> ask(Path file) {
            asked++;
            return answers.isEmpty() ? Optional.empty() : Optional.of(answers.removeFirst().toCharArray());
        }

        @Override
        public void accepted(char[] password) {
            accepted.add(new String(password));
        }
    }

    @Test
    void knownPasswordsAreTriedFirstThenTheUserIsAskedAndTheOneThatWorkedIsRemembered() {
        Provider provider = new Provider(List.of("wrong-one"), List.of("also-wrong", RIGHT));

        ExtractedDocument document = new DefaultProtectedPdfOpener(protectedFile, provider).extract(FILE);

        assertThat(document).isSameAs(DOCUMENT);
        assertThat(provider.asked).isEqualTo(2);
        assertThat(provider.accepted).containsExactly(RIGHT);
    }

    @Test
    void anUnprotectedFileNeverTouchesThePasswords() {
        Provider provider = new Provider(List.of(RIGHT), List.of());

        new DefaultProtectedPdfOpener((file, password) -> DOCUMENT, provider).extract(FILE);

        assertThat(provider.asked).isZero();
        assertThat(provider.accepted).isEmpty();
    }

    @Test
    void whenTheUserGivesUpTheReasonSaysWhetherAPasswordWasTried() {
        assertThatThrownBy(() -> new DefaultProtectedPdfOpener(protectedFile, PdfPasswordProvider.none()).extract(FILE))
                .isInstanceOfSatisfying(PdfExtractionException.class,
                        e -> assertThat(e.reason()).isEqualTo(Reason.PASSWORD_REQUIRED));
        Provider tried = new Provider(List.of("wrong-one"), List.of());
        assertThatThrownBy(() -> new DefaultProtectedPdfOpener(protectedFile, tried).extract(FILE))
                .isInstanceOfSatisfying(PdfExtractionException.class,
                        e -> assertThat(e.reason()).isEqualTo(Reason.WRONG_PASSWORD));
        assertThat(tried.accepted).isEmpty();
    }
}
