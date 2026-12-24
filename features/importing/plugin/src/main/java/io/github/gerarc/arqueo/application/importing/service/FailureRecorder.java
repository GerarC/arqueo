package io.github.gerarc.arqueo.application.importing.service;

import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;

import java.util.Map;
import java.util.Optional;

/** Records what could not be imported without keeping or logging text of the document. */
public interface FailureRecorder {

    /** Logs the failure and, when the hash is known, stores the rejection. */
    FileImportResult failed(String stage, String parserId, Optional<String> sha256, String code,
            Map<String, String> params);

    /** Stores the rejection of a document, without a log line. */
    void reject(String sha256, DocumentStatus status, String code, Map<String, String> params);

    /** Logs an unexpected error and returns the parameters that are safe to keep. */
    Map<String, String> unexpected(RuntimeException error);
}
