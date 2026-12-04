package io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.utils.helpers;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.utils.constants.ChainedPdfPasswordProviderConstants;

import java.io.Console;
import java.nio.file.Path;
import java.util.Optional;

/** Prompts on the terminal without echoing. Gives up when there is no interactive terminal. */
public final class ConsolePasswordPrompter implements PasswordPrompter {

    @Override
    public Optional<char[]> prompt(Path file) {
        Console console = System.console();
        if (console == null || !console.isTerminal()) {
            System.err.println("A PDF password is needed but there is no interactive terminal. Set the "
                    + ChainedPdfPasswordProviderConstants.ENVIRONMENT_VARIABLE + " environment variable and retry.");
            return Optional.empty();
        }
        Path name = file.getFileName();
        char[] typed = console.readPassword("Password for %s (empty to give up): ", name == null ? file : name);
        return typed == null || typed.length == 0 ? Optional.empty() : Optional.of(typed);
    }
}
