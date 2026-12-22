package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.mapper;

import io.github.gerarc.arqueo.domain.importing.model.ReadAgain;
import io.github.gerarc.arqueo.domain.importing.model.*;
import io.github.gerarc.arqueo.domain.importing.model.AlreadyImported;
import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue;
import io.github.gerarc.arqueo.domain.importing.model.Failed;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.Unsupported;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel.ImportRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.viewmodel.ImportSummaryVm;
import io.github.gerarc.arqueo.uikit.theme.Tone;

import java.nio.file.Path;
import java.util.stream.Collectors;

/** Turns what happened to each file, and to the whole run, into texts of the current language. */
public final class ImportResultMapper {

    private final Messages messages;
    private final DisplayFormats formats;
    private final EnumLabels labels;
    private final CodeMessages codes;

    public ImportResultMapper(Messages messages, DisplayFormats formats, EnumLabels labels, CodeMessages codes) {
        this.messages = messages;
        this.formats = formats;
        this.labels = labels;
        this.codes = codes;
    }

    /** The row of one file; {@code fileName} is for the screen only. */
    public ImportRowVm row(int position, String fileName, Path source, FileImportResult result) {
        return new ImportRowVm(position, fileName, labels.importStatus(result), tone(result), detail(result),
                source, result instanceof Failed);
    }

    public ImportSummaryVm summary(ImportReport report) {
        int imported = report.importedCount();
        int already = report.alreadyImportedCount();
        int failed = report.failedCount();
        int unsupported = report.unsupportedCount();
        int total = report.results().size();
        String text = total == 0
                ? messages.get("import.summary.none")
                : messages.get("import.summary", String.valueOf(imported), String.valueOf(already),
                        String.valueOf(failed), String.valueOf(unsupported));
        Tone tone = failed > 0 ? Tone.DANGER : unsupported > 0 ? Tone.WARNING : Tone.SUCCESS;
        return new ImportSummaryVm(text, tone, total, imported, already, failed, unsupported);
    }

    private static Tone tone(FileImportResult result) {
        return switch (result) {
            case Imported imported -> Tone.SUCCESS;
            case AlreadyImported already -> Tone.NEUTRAL;
            case ReadAgain again -> Tone.SUCCESS;
            case Failed failed -> Tone.DANGER;
            case Unsupported unsupported -> Tone.WARNING;
        };
    }

    private String detail(FileImportResult result) {
        return switch (result) {
            case Imported imported -> imported(imported);
            case AlreadyImported already -> messages.get("import.detail.alreadyImported");
            case ReadAgain again -> messages.get("import.detail.readAgain");
            case Failed failed -> codes.describe(failed.code(), failed.params());
            case Unsupported unsupported -> switch (unsupported.reason()) {
                case NO_PARSER -> messages.get("import.unsupported.noParser");
                case NOT_A_PDF -> messages.get("import.unsupported.notAPdf");
            };
        };
    }

    private String imported(Imported imported) {
        String text = messages.get("import.detail.imported", labels.account(imported.account()),
                formats.date(imported.period().from()), formats.date(imported.period().to()),
                String.valueOf(imported.newMovements()), String.valueOf(imported.matchedMovements()));
        if (imported.issues().isEmpty()) {
            return text;
        }
        String warnings = imported.issues().stream()
                .map((DocumentIssue issue) -> codes.describe(issue.code(), issue.params()))
                .distinct()
                .collect(Collectors.joining(" "));
        return text + " " + messages.get("import.detail.warnings", warnings);
    }
}
