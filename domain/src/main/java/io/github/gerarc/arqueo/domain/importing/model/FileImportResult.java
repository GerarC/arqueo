package io.github.gerarc.arqueo.domain.importing.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** What happened to one file during an import run. Never carries the file name or path. */
public sealed interface FileImportResult {

    /** Why a file was not imported although nothing went wrong with it. */
    enum UnsupportedReason {
        /** No parser recognises the content. */
        NO_PARSER,
        /** The file is not a PDF (or cannot be read at all). */
        NOT_A_PDF
    }

    /**
     * The statement was stored.
     *
     * @param sha256           SHA-256 of the file
     * @param parserId         parser that read it
     * @param account          the account it belongs to (that of the first statement of the document)
     * @param period           the days it covers (that of the first statement of the document)
     * @param newMovements     movements that were not known before, over all the statements of the document
     * @param matchedMovements movements already known from another statement, over all the statements
     * @param issues           warnings found while importing
     */
    record Imported(
            String sha256,
            String parserId,
            Account account,
            StatementPeriod period,
            int newMovements,
            int matchedMovements,
            List<DocumentIssue> issues) implements FileImportResult {

        public Imported {
            Objects.requireNonNull(sha256, "sha256");
            Objects.requireNonNull(parserId, "parserId");
            Objects.requireNonNull(account, "account");
            Objects.requireNonNull(period, "period");
            issues = List.copyOf(issues);
        }
    }

    /** The file was imported before (or appeared twice in this run). */
    record AlreadyImported(String sha256) implements FileImportResult {

        public AlreadyImported {
            Objects.requireNonNull(sha256, "sha256");
        }
    }

    /**
     * The file could not be imported: reading failed, the layout was unexpected or the figures did not add up.
     *
     * @param sha256 SHA-256 of the file, when it could be computed
     * @param code   stable error code
     * @param params error parameters, already free of file names and paths
     */
    record Failed(Optional<String> sha256, String code, Map<String, String> params) implements FileImportResult {

        public Failed {
            Objects.requireNonNull(sha256, "sha256");
            Objects.requireNonNull(code, "code");
            params = Map.copyOf(params);
        }
    }

    /** The file is not something the application can read. */
    record Unsupported(Optional<String> sha256, UnsupportedReason reason) implements FileImportResult {

        public Unsupported {
            Objects.requireNonNull(sha256, "sha256");
            Objects.requireNonNull(reason, "reason");
        }
    }
}
