package io.github.gerarc.arqueo.application.importing.service.impl;

import io.github.gerarc.arqueo.application.importing.service.FailureRecorder;
import io.github.gerarc.arqueo.application.importing.utils.ShortHash;
import io.github.gerarc.arqueo.domain.importing.model.DocumentRejection;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.Failed;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

import static io.github.gerarc.arqueo.application.importing.utils.constants.DefaultFailureRecorderConstants.LOGGABLE_PARAMS;
import static io.github.gerarc.arqueo.application.importing.utils.constants.DefaultFailureRecorderConstants.LOGGED_STACK_FRAMES;

public final class DefaultFailureRecorder implements FailureRecorder {

    private final System.Logger log = System.getLogger(DefaultFailureRecorder.class.getName());

    private final DocumentCommandPort documents;
    private final ClockPort clock;

    public DefaultFailureRecorder(DocumentCommandPort documents, ClockPort clock) {
        this.documents = documents;
        this.clock = clock;
    }

    @Override
    public FileImportResult failed(String stage, String parserId, Optional<String> sha256, String code,
            Map<String, String> params) {
        log.log(System.Logger.Level.WARNING, "File {0} failed at {1} (parser {2}): {3} {4}",
                sha256.map(ShortHash::of).orElse("none"), stage, parserId, code, loggable(params));
        sha256.ifPresent(hash -> reject(hash, DocumentStatus.FAILED, code, params));
        return new Failed(sha256, code, params);
    }

    @Override
    public void reject(String sha256, DocumentStatus status, String code, Map<String, String> params) {
        documents.saveRejected(new DocumentRejection(sha256, status, code, params, clock.now()));
    }

    /**
     * Only the exception class is kept: its message could contain text of the document (personal data). A bug in
     * one file must not stop the rest of the batch; failures of the store itself are not caught and do abort.
     */
    @Override
    public Map<String, String> unexpected(RuntimeException e) {
        String frames = Arrays.stream(e.getStackTrace()).limit(LOGGED_STACK_FRAMES)
                .map(StackTraceElement::toString).collect(Collectors.joining(" <- "));
        log.log(System.Logger.Level.ERROR, "Unexpected {0} while importing a file, at {1}",
                e.getClass().getSimpleName(), frames);
        return Map.of("exception", e.getClass().getSimpleName());
    }

    /** Only the parameters that are safe to log (see LOGGABLE_PARAMS), in a stable order. */
    private static Map<String, String> loggable(Map<String, String> params) {
        Map<String, String> safe = new TreeMap<>();
        params.forEach((key, value) -> {
            if (LOGGABLE_PARAMS.contains(key)) {
                safe.put(key, value);
            }
        });
        return safe;
    }
}
