package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.controller.WorkbenchUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.ImportingUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.model.Observed;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Part of {@code --check-startup}: imports an empty folder and a small synthetic text file through the window's
 * own import flow (no real PDF and no password involved) and checks what the import area saw. The files live in a
 * temporary folder that is deleted at the end.
 */
final class ImportStartupCheck {

    private ImportStartupCheck() {
    }

    /** Runs on the FX thread; the returned future fails with a message when anything is not as expected. */
    // S5443: the JDK creates temporary files and folders readable by their owner only.
    @SuppressWarnings("java:S5443")
    static CompletableFuture<Void> run(MainWindow window, Messages messages) {
        Path root;
        Path emptyFolder;
        Path textFile;
        try {
            root = Files.createTempDirectory("arqueo-import-check");
            emptyFolder = Files.createDirectory(root.resolve("empty"));
            textFile = Files.writeString(root.resolve("sample.txt"), "synthetic text, not a PDF",
                    StandardCharsets.UTF_8);
        } catch (IOException e) {
            return CompletableFuture.failedFuture(new UncheckedIOException(e));
        }
        return window.module(ImportingUiModule.class).orElseThrow()
                .bar().importAndObserve(List.of(emptyFolder, textFile))
                .thenComposeAsync(observed -> window.module(WorkbenchUiModule.class).orElseThrow().navigationRefreshed().thenApply(ignored -> observed),
                        javafx.application.Platform::runLater)
                .thenAccept(observed -> verify(observed, messages))
                .whenComplete((ignored, error) -> delete(root, emptyFolder, textFile));
    }

    private static void verify(Observed observed, Messages messages) {
        if (observed.total() == null || observed.total() != 1) {
            throw new IllegalStateException("Import check: expected started(1), saw " + observed.total());
        }
        if (observed.rows().size() != 1) {
            throw new IllegalStateException("Import check: expected one finished file, saw "
                    + observed.rows().size());
        }
        String detail = observed.rows().get(0).detailText();
        if (!detail.equals(messages.get("import.unsupported.notAPdf"))) {
            throw new IllegalStateException("Import check: the text file was not reported as not a PDF");
        }
        if (observed.summary().unsupported() != 1 || observed.summary().total() != 1) {
            throw new IllegalStateException("Import check: unexpected summary counts");
        }
    }

    private static void delete(Path root, Path emptyFolder, Path textFile) {
        try {
            Files.deleteIfExists(textFile);
            Files.deleteIfExists(emptyFolder);
            Files.deleteIfExists(root);
        } catch (IOException e) {
            System.getLogger(ImportStartupCheck.class.getName()).log(System.Logger.Level.WARNING,
                    "Could not delete the temporary check files ({0})", e.getClass().getSimpleName());
        }
    }
}
