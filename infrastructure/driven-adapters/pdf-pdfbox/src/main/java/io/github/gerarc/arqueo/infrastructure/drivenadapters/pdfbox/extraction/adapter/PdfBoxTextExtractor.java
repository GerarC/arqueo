package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter;

import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.Reason;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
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
 * <p>A file is first opened without a password; if it is protected, the passwords supplied by the
 * {@link PdfPasswordProvider} are tried, then the user is asked (ADR 0011).
 */
public final class PdfBoxTextExtractor implements PdfTextExtractor {

    private final System.Logger log = System.getLogger(PdfBoxTextExtractor.class.getName());

    @Override
    public ExtractedDocument extract(Path file, PdfPasswordProvider passwords) {
        try {
            return extractDocument(file, passwords);
        } catch (PdfExtractionException e) {
            log.log(System.Logger.Level.WARNING, "PDF extraction failed: {0}", e.reason());
            throw e;
        }
    }

    private ExtractedDocument extractDocument(Path file, PdfPasswordProvider passwords) {
        String sha256;
        try {
            sha256 = Sha256.of(file);
        } catch (IOException e) {
            throw new PdfExtractionException(Reason.UNREADABLE_PDF, params(file), e);
        }
        String sha8 = sha256.substring(0, 8);
        long started = System.nanoTime();
        try (PDDocument document = open(file, sha8, passwords)) {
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

    private PDDocument open(Path file, String sha8, PdfPasswordProvider passwords) {
        try {
            return Loader.loadPDF(file.toFile());
        } catch (InvalidPasswordException _) {
            log.log(System.Logger.Level.DEBUG, "PDF {0} is password protected", sha8);
        } catch (IOException e) {
            throw new PdfExtractionException(Reason.UNREADABLE_PDF, params(file), e);
        }

        int attempts = 0;
        for (char[] candidate : passwords.candidates()) {
            attempts++;
            Optional<PDDocument> opened = tryOpen(file, candidate, passwords);
            if (opened.isPresent()) {
                log.log(System.Logger.Level.DEBUG, "PDF {0} opened with a known password (attempt {1})", sha8, attempts);
                return opened.get();
            }
        }
        int knownTried = attempts;
        int typed = 0;
        while (true) {
            Optional<char[]> asked = passwords.ask(file);
            if (asked.isEmpty()) {
                log.log(System.Logger.Level.WARNING,
                        "PDF {0} not opened: {1} known passwords failed and the user typed {2}", sha8, knownTried,
                        typed == 0 ? "none" : typed + " that failed");
                throw new PdfExtractionException(
                        attempts > 0 ? Reason.WRONG_PASSWORD : Reason.PASSWORD_REQUIRED, params(file));
            }
            attempts++;
            typed++;
            Optional<PDDocument> opened = tryOpen(file, asked.get(), passwords);
            if (opened.isPresent()) {
                log.log(System.Logger.Level.INFO, "PDF {0} opened with the password the user typed (attempt {1})",
                        sha8, typed);
                return opened.get();
            }
        }
    }

    private static Optional<PDDocument> tryOpen(Path file, char[] password, PdfPasswordProvider passwords) {
        try {
            // PDFBox only accepts a String: this is the one place the password leaves its char[] form.
            PDDocument document = Loader.loadPDF(file.toFile(), new String(password));
            passwords.accepted(password);
            return Optional.of(document);
        } catch (InvalidPasswordException _) {
            return Optional.empty();
        } catch (IOException ioException) {
            throw new PdfExtractionException(Reason.UNREADABLE_PDF, params(file), ioException);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private static Map<String, String> params(Path file) {
        Path name = file.getFileName();
        return Map.of(PARAM_FILE_NAME, name == null ? "" : name.toString());
    }
}
