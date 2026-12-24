package io.github.gerarc.arqueo.application.extraction.usecase;

import io.github.gerarc.arqueo.domain.extraction.api.OpenProtectedDocumentServicePort;
import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.Reason;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;

/**
 * Reads a PDF that may be protected. It is first read without a password; when it is protected, the passwords the
 * provider already knows are tried in order, then the user is asked until a password works or the user gives up. The
 * provider is told which password worked, so it is tried first next time. A password never leaves its {@code char[]}
 * here and every array is wiped after use.
 */
public final class OpenProtectedDocumentUseCase implements OpenProtectedDocumentServicePort {

    private final PdfTextExtractor extractor;
    private final PdfPasswordProvider passwords;

    public OpenProtectedDocumentUseCase(PdfTextExtractor extractor, PdfPasswordProvider passwords) {
        this.extractor = extractor;
        this.passwords = passwords;
    }

    /**
     * @throws PdfExtractionException when the file cannot be read: {@code PASSWORD_REQUIRED} when it is protected and
     *                                no password was available, {@code WRONG_PASSWORD} when none of them opened it
     */
    @Override
    public ExtractedDocument openProtectedDocument(Path file) {
        PdfExtractionException last;
        try {
            return extractor.extract(file, Optional.empty());
        } catch (PdfExtractionException e) {
            if (e.reason() != Reason.PASSWORD_REQUIRED) {
                throw e;
            }
            last = e;
        }
        int known = 0;
        for (char[] candidate : passwords.candidates()) {
            known++;
            try {
                return extractWith(extractor, passwords, file, candidate);
            } catch (PdfExtractionException e) {
                last = wrongPasswordOrThrow(e);
            }
        }
        int typed = 0;
        while (true) {
            Optional<char[]> asked = passwords.ask(file);
            if (asked.isEmpty()) {
                System.getLogger(OpenProtectedDocumentUseCase.class.getName()).log(System.Logger.Level.WARNING,
                        "PDF not opened: {0} known passwords failed and the user typed {1}", known,
                        typed == 0 ? "none" : typed + " that failed");
                throw last;
            }
            typed++;
            try {
                return extractWith(extractor, passwords, file, asked.get());
            } catch (PdfExtractionException e) {
                last = wrongPasswordOrThrow(e);
            }
        }
    }

    /** One attempt with one password; the provider hears about it only when it worked. */
    private static ExtractedDocument extractWith(PdfTextExtractor extractor, PdfPasswordProvider passwords, Path file,
            char[] password) {
        char[] copy = password.clone();
        try {
            ExtractedDocument document = extractor.extract(file, Optional.of(password));
            passwords.accepted(copy);
            return document;
        } finally {
            Arrays.fill(copy, '\0');
            Arrays.fill(password, '\0');
        }
    }

    /** A wrong password lets the next one be tried; any other failure ends the whole read. */
    private static PdfExtractionException wrongPasswordOrThrow(PdfExtractionException e) {
        if (e.reason() != Reason.WRONG_PASSWORD) {
            throw e;
        }
        return e;
    }
}
