package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter;

import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException.Reason;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.utils.WordCollector;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;

/**
 * Extracts words with coordinates using Apache PDFBox.
 *
 * <p>A file is first opened without a password; if it is protected, the passwords supplied by the
 * {@link PdfPasswordProvider} are tried, then the user is asked (ADR 0011).
 */
public final class PdfBoxTextExtractor implements PdfTextExtractor {

    private static final String PARAM_FILE_NAME = "fileName";

    @Override
    public ExtractedDocument extract(Path file, PdfPasswordProvider passwords) {
        String sha256 = sha256Of(file);
        try (PDDocument document = open(file, passwords)) {
            if (!document.getCurrentAccessPermission().canExtractContent()) {
                throw new PdfExtractionException(Reason.EXTRACTION_NOT_PERMITTED, params(file));
            }
            WordCollector collector = new WordCollector();
            collector.getText(document);
            return new ExtractedDocument(sha256, collector.pages());
        } catch (IOException e) {
            throw new PdfExtractionException(Reason.UNREADABLE_PDF, params(file), e);
        }
    }

    private static PDDocument open(Path file, PdfPasswordProvider passwords) {
        try {
            return Loader.loadPDF(file.toFile());
        } catch (InvalidPasswordException e) {
            // protected: fall through to the passwords below
        } catch (IOException e) {
            throw new PdfExtractionException(Reason.UNREADABLE_PDF, params(file), e);
        }

        boolean triedAny = false;
        for (char[] candidate : passwords.candidates()) {
            triedAny = true;
            Optional<PDDocument> opened = tryOpen(file, candidate, passwords);
            if (opened.isPresent()) {
                return opened.get();
            }
        }
        while (true) {
            Optional<char[]> asked = passwords.ask(file);
            if (asked.isEmpty()) {
                throw new PdfExtractionException(
                        triedAny ? Reason.WRONG_PASSWORD : Reason.PASSWORD_REQUIRED, params(file));
            }
            triedAny = true;
            Optional<PDDocument> opened = tryOpen(file, asked.get(), passwords);
            if (opened.isPresent()) {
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
        } catch (InvalidPasswordException e) {
            return Optional.empty();
        } catch (IOException e) {
            throw new PdfExtractionException(Reason.UNREADABLE_PDF, params(file), e);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private static String sha256Of(Path file) {
        try (InputStream in = Files.newInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (IOException e) {
            throw new PdfExtractionException(Reason.UNREADABLE_PDF, params(file), e);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by the Java platform", e);
        }
    }

    private static Map<String, String> params(Path file) {
        Path name = file.getFileName();
        return Map.of(PARAM_FILE_NAME, name == null ? "" : name.toString());
    }
}
