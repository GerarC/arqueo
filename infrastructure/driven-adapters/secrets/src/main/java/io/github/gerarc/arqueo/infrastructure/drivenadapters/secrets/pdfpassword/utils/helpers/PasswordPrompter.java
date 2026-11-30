package io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.utils.helpers;

import java.nio.file.Path;
import java.util.Optional;

/** Asks the user for a PDF password (console now, a UI dialog later). */
public interface PasswordPrompter {

    /** @return the password typed by the user, or empty if they give up */
    Optional<char[]> prompt(Path file);
}
