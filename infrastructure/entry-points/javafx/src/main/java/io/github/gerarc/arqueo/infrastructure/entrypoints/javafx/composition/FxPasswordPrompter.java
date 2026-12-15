package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.utils.helpers.PasswordPrompter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.organism.SecretPromptDialog;
import io.github.gerarc.arqueo.uikit.component.organism.model.SecretPromptDialogTexts;
import javafx.stage.Window;

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Asks for a PDF password in a dialog. It is called on the importer's worker thread and shows the dialog on the
 * FX thread, waiting for the answer. The file name is shown on screen only; nothing is logged or stored here.
 */
public final class FxPasswordPrompter implements PasswordPrompter {

    private final Supplier<Window> owner;
    private final Supplier<Messages> currentMessages;

    /**
     * @param owner           the window the dialog belongs to
     * @param currentMessages the texts in the language in use now (the language can change while running)
     */
    public FxPasswordPrompter(Supplier<Window> owner, Supplier<Messages> currentMessages) {
        this.owner = owner;
        this.currentMessages = currentMessages;
    }

    @Override
    public Optional<char[]> prompt(Path file) {
        Path name = file.getFileName();
        String shown = (name == null ? file : name).toString();
        return SecretPromptDialog.promptFromWorker(owner, texts(shown));
    }

    private SecretPromptDialogTexts texts(String shownName) {
        Messages messages = currentMessages.get();
        return new SecretPromptDialogTexts(
                messages.get("password.dialog.title"),
                messages.get("password.dialog.header", shownName),
                messages.get("password.dialog.label"),
                messages.get("password.dialog.ok"),
                messages.get("password.dialog.cancel"));
    }
}
