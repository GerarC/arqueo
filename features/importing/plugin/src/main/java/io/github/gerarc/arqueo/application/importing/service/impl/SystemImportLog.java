package io.github.gerarc.arqueo.application.importing.service.impl;

import io.github.gerarc.arqueo.application.importing.service.ImportLog;
import io.github.gerarc.arqueo.application.importing.utils.ShortHash;
import io.github.gerarc.arqueo.domain.importing.model.AlreadyImported;
import io.github.gerarc.arqueo.domain.importing.model.Failed;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.ReadAgain;
import io.github.gerarc.arqueo.domain.importing.model.Unsupported;

import java.util.List;
import java.util.Optional;

/** Writes the batch to {@link System.Logger}. */
public final class SystemImportLog implements ImportLog {

    private final System.Logger log = System.getLogger(SystemImportLog.class.getName());

    @Override
    public void started(int files, int sources) {
        log.log(System.Logger.Level.INFO, "Import started: {0} files found in {1} sources", files, sources);
    }

    /** One line per file that did something; files already in the store are logged at DEBUG and counted at the end. */
    @Override
    public void fileFinished(int number, int total, FileImportResult result, long startNanos) {
        long millis = millisSince(startNanos);
        String sha8 = sha8Of(result);
        switch (result) {
            case Imported(_, var parserId, var account, var period, var newMovements, var matchedMovements,
                    var issues) -> log.log(System.Logger.Level.INFO,
                    "File {0}/{1} ({2}) imported by {3}: {4} {5}, period {6}, {7} new and {8} already known"
                            + " movements, {9} issues, {10} ms",
                    number, total, sha8, parserId, account.institution().code(), account.kind(), period,
                    newMovements, matchedMovements, issues.size(), millis);
            case Unsupported(_, var reason) -> log.log(System.Logger.Level.WARNING,
                    "File {0}/{1} ({2}) skipped, unsupported: {3}, {4} ms", number, total, sha8, reason, millis);
            case Failed(_, var code, _) -> log.log(System.Logger.Level.DEBUG,
                    "File {0}/{1} ({2}) failed: {3}, {4} ms", number, total, sha8, code, millis);
            case AlreadyImported _ -> log.log(System.Logger.Level.DEBUG,
                    "File {0}/{1} ({2}) already imported, {3} ms", number, total, sha8, millis);
            default -> log.log(System.Logger.Level.DEBUG, "File {0}/{1} ({2}): {3}, {4} ms", number, total, sha8,
                    result.getClass().getSimpleName(), millis);
        }
    }

    @Override
    public void finished(List<FileImportResult> results, long startNanos) {
        long imported = results.stream().filter(Imported.class::isInstance).count();
        long already = results.stream().filter(AlreadyImported.class::isInstance).count();
        long failed = results.stream().filter(Failed.class::isInstance).count();
        long unsupported = results.stream().filter(Unsupported.class::isInstance).count();
        int newMovements = results.stream().filter(Imported.class::isInstance).map(Imported.class::cast)
                .mapToInt(Imported::newMovements).sum();
        log.log(System.Logger.Level.INFO,
                "Import finished in {0} ms: {1} files, {2} imported ({3} new movements), {4} already imported,"
                        + " {5} failed, {6} unsupported",
                millisSince(startNanos), results.size(), imported, newMovements, already, failed, unsupported);
    }

    private static String sha8Of(FileImportResult result) {
        Optional<String> sha = switch (result) {
            case Failed(var sha256, _, _) -> sha256;
            case Unsupported(var sha256, _) -> sha256;
            case AlreadyImported(var sha256) -> Optional.of(sha256);
            case ReadAgain(var sha256, _) -> Optional.of(sha256);
            case Imported(var sha256, _, _, _, _, _, _) -> Optional.of(sha256);
            default -> Optional.empty();
        };
        return sha.map(ShortHash::of).orElse("none");
    }

    private static long millisSince(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
