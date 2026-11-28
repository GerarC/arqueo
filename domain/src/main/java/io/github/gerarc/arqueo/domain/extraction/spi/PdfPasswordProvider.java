package io.github.gerarc.arqueo.domain.extraction.spi;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Supplies the passwords used to open protected PDFs (see ADR 0011).
 *
 * <p>Passwords are {@code char[]} so they can be wiped. Implementations must return fresh copies and
 * copy what they keep, because callers overwrite the arrays after use. A password is never logged,
 * persisted in the database or written to a file by default.
 */
public interface PdfPasswordProvider {

    /** Passwords to try first, in priority order (already known to work, environment, keychain). */
    List<char[]> candidates();

    /**
     * Asks the user for a password for the given file.
     *
     * @return the password, or empty if the user gives up
     */
    Optional<char[]> ask(Path file);

    /** Tells the provider that this password opened a document, so it can be tried first next time. */
    void accepted(char[] password);

    /** A provider that knows no password and never asks. */
    static PdfPasswordProvider none() {
        return new PdfPasswordProvider() {
            @Override
            public List<char[]> candidates() {
                return List.of();
            }

            @Override
            public Optional<char[]> ask(Path file) {
                return Optional.empty();
            }

            @Override
            public void accepted(char[] password) {
                // nothing to remember
            }
        };
    }
}
