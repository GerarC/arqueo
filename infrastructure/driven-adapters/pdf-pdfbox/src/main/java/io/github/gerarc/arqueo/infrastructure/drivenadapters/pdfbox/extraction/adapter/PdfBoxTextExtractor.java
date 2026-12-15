package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter;

import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.Reason;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.utils.Sha256;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.utils.WordCollector;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.utils.constants.PdfBoxTextExtractorConstants.PARAM_FILE_NAME;

/**
 * Extracts words with coordinates using Apache PDFBox.
 *
 * <p>Each call opens the file once, with the password it is given or without one. Which passwords to try is decided by
 * the caller; the password is wiped as soon as it was used and never logged.
 */
public final class PdfBoxTextExtractor implements PdfTextExtractor {

    private final System.Logger log = System.getLogger(PdfBoxTextExtractor.class.getName());

    @Override
    public ExtractedDocument extract(Path file, Optional<char[]> password) {
        try {
            return extractDocument(file, password);
        } catch (PdfExtractionException e) {
            // A missing or wrong password is an expected step while the caller tries its passwords.
            boolean passwordStep = e.reason() == Reason.PASSWORD_REQUIRED || e.reason() == Reason.WRONG_PASSWORD;
            log.log(passwordStep ? System.Logger.Level.DEBUG : System.Logger.Level.WARNING,
                    "PDF extraction failed: {0}", e.reason());
            throw e;
        } finally {
            password.ifPresent(chars -> Arrays.fill(chars, '\0'));
        }
    }

    private ExtractedDocument extractDocument(Path file, Optional<char[]> password) {
        String sha256;
        try {
            sha256 = Sha256.of(file);
        } catch (IOException e) {
            throw new PdfExtractionException(Reason.UNREADABLE_PDF, params(file), e);
        }
        String sha8 = sha256.substring(0, 8);
        long started = System.nanoTime();
        try (PDDocument document = open(file, sha8, password)) {
            if (!document.getCurrentAccessPermission().canExtractContent()) {
                log.log(System.Logger.Level.WARNING, "PDF {0} does not allow its content to be extracted", sha8);
                throw new PdfExtractionException(Reason.EXTRACTION_NOT_PERMITTED, params(file));
            }
            WordCollector collector = new WordCollector();
            collector.getText(document);
            log.log(System.Logger.Level.DEBUG, "PDF {0} extracted: {1} pages, {2} words, {3} ms", sha8,
                    collector.pages().size(),
                    collector.pages().stream().mapToInt(page -> page.words().size()).sum(),
                    (System.nanoTime() - started) / 1_000_000);
            return new ExtractedDocument(sha256, collector.pages());
        } catch (IOException e) {
            throw new PdfExtractionException(Reason.UNREADABLE_PDF, params(file), e);
        }
    }

    private PDDocument open(Path file, String sha8, Optional<char[]> password) {
        try {
            if (password.isEmpty()) {
                return Loader.loadPDF(file.toFile());
            }
            // PDFBox only accepts a String: this is the one place the password leaves its char[] form.
            PDDocument document = Loader.loadPDF(file.toFile(), new String(password.get()));
            log.log(System.Logger.Level.DEBUG, "PDF {0} opened with a password", sha8);
            return document;
        } catch (InvalidPasswordException _) {
            log.log(System.Logger.Level.DEBUG, "PDF {0} is password protected", sha8);
            throw new PdfExtractionException(password.isEmpty() ? Reason.PASSWORD_REQUIRED : Reason.WRONG_PASSWORD,
                    params(file));
        } catch (IOException e) {
            throw new PdfExtractionException(Reason.UNREADABLE_PDF, params(file), e);
        }
    }

    private static Map<String, String> params(Path file) {
        Path name = file.getFileName();
        return Map.of(PARAM_FILE_NAME, name == null ? "" : name.toString());
    }
}
