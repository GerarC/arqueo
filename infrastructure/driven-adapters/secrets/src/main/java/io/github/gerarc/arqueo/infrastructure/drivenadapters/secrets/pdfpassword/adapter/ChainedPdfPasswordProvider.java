package io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.adapter;

import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Resolves PDF passwords in this order (ADR 0011): passwords that already worked in this session,
 * the environment variable, and finally the user. The OS keychain is not implemented yet.
 *
 * <p>Nothing is written to disk and nothing is logged. The session cache lives in memory only.
 */
public final class ChainedPdfPasswordProvider implements PdfPasswordProvider {

    /** Name of the environment variable holding a PDF password. */
    public static final String ENVIRONMENT_VARIABLE = "FINANCIAL_PDF_PASSWORD";

    private final Supplier<Optional<char[]>> environmentSource;
    private final PasswordPrompter prompter;
    private final List<char[]> sessionCache = new ArrayList<>();

    public ChainedPdfPasswordProvider(Supplier<Optional<char[]>> environmentSource, PasswordPrompter prompter) {
        this.environmentSource = environmentSource;
        this.prompter = prompter;
    }

    /** Reads {@value #ENVIRONMENT_VARIABLE} from the process environment. */
    public static ChainedPdfPasswordProvider fromEnvironment(PasswordPrompter prompter) {
        return new ChainedPdfPasswordProvider(() -> {
            String value = System.getenv(ENVIRONMENT_VARIABLE);
            return value == null || value.isEmpty() ? Optional.empty() : Optional.of(value.toCharArray());
        }, prompter);
    }

    @Override
    public synchronized List<char[]> candidates() {
        List<char[]> result = new ArrayList<>();
        for (char[] cached : sessionCache) {
            result.add(cached.clone());
        }
        Optional<char[]> fromEnvironment = environmentSource.get();
        if (fromEnvironment.isPresent()) {
            char[] value = fromEnvironment.get();
            if (result.stream().noneMatch(existing -> Arrays.equals(existing, value))) {
                result.add(value);
            } else {
                Arrays.fill(value, '\0');
            }
        }
        return result;
    }

    @Override
    public Optional<char[]> ask(Path file) {
        return prompter.prompt(file).filter(password -> password.length > 0);
    }

    @Override
    public synchronized void accepted(char[] password) {
        sessionCache.removeIf(existing -> Arrays.equals(existing, password));
        sessionCache.add(0, password.clone());
    }
}
