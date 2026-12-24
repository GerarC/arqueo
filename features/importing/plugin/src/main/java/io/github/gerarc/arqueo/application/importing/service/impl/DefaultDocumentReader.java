package io.github.gerarc.arqueo.application.importing.service.impl;

import io.github.gerarc.arqueo.domain.extraction.api.OpenProtectedDocumentServicePort;
import io.github.gerarc.arqueo.domain.statement.api.FindStatementParserServicePort;
import io.github.gerarc.arqueo.domain.statement.api.ParseStatementServicePort;
import io.github.gerarc.arqueo.domain.statement.model.ParserInfo;
import io.github.gerarc.arqueo.application.importing.model.DocumentReading;
import io.github.gerarc.arqueo.application.importing.model.ReadDocument;
import io.github.gerarc.arqueo.application.importing.model.UnreadDocument;
import io.github.gerarc.arqueo.application.importing.service.DocumentReader;
import io.github.gerarc.arqueo.application.importing.service.FailureRecorder;
import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.SourceFile;
import io.github.gerarc.arqueo.domain.importing.model.Unsupported;
import io.github.gerarc.arqueo.domain.importing.model.UnsupportedReason;
import io.github.gerarc.arqueo.domain.importing.utils.FailureParams;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.statement.exception.UnsupportedStatementException;
import io.github.gerarc.arqueo.domain.statement.model.Statement;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportStatementsUseCaseConstants.*;

public final class DefaultDocumentReader implements DocumentReader {

    private final OpenProtectedDocumentServicePort opener;
    private final FindStatementParserServicePort parsers;
    private final ParseStatementServicePort reader;
    private final FailureRecorder failures;

    public DefaultDocumentReader(OpenProtectedDocumentServicePort opener, FindStatementParserServicePort parsers,
            ParseStatementServicePort reader, FailureRecorder failures) {
        this.opener = opener;
        this.parsers = parsers;
        this.reader = reader;
        this.failures = failures;
    }

    @Override
    public DocumentReading read(SourceFile file) {
        Optional<String> sha = file.sha256();
        ExtractedDocument extracted;
        try {
            extracted = opener.openProtectedDocument(file.path());
        } catch (PdfExtractionException e) {
            return unread(STAGE_EXTRACT, NO_PARSER, sha, e.code(), FailureParams.sanitize(e.params()));
        } catch (RuntimeException e) {
            return unread(STAGE_EXTRACT, NO_PARSER, sha, UNEXPECTED_ERROR, failures.unexpected(e));
        }
        if (sha.isPresent() && !sha.get().equals(extracted.sha256())) {
            return unread(STAGE_EXTRACT, NO_PARSER, sha, SHA_MISMATCH, Map.of());
        }
        String hash = extracted.sha256();
        Optional<String> knownSha = Optional.of(hash);

        ParserInfo parser;
        try {
            parser = parsers.findStatementParser(extracted);
        } catch (UnsupportedStatementException _) {
            failures.reject(hash, DocumentStatus.UNSUPPORTED, NO_PARSER_CODE, Map.of());
            return new UnreadDocument(new Unsupported(knownSha, UnsupportedReason.NO_PARSER));
        } catch (DomainException e) {
            return unread(STAGE_SELECT_PARSER, NO_PARSER, knownSha, e.code(), FailureParams.sanitize(e.params()));
        } catch (RuntimeException e) {
            return unread(STAGE_SELECT_PARSER, NO_PARSER, knownSha, UNEXPECTED_ERROR, failures.unexpected(e));
        }

        List<Statement> parsed;
        try {
            parsed = reader.parseStatement(parser.id(), extracted);
        } catch (DomainException e) {
            return unread(STAGE_PARSE, parser.id(), knownSha, e.code(), FailureParams.sanitize(e.params()));
        } catch (RuntimeException e) {
            return unread(STAGE_PARSE, parser.id(), knownSha, UNEXPECTED_ERROR, failures.unexpected(e));
        }
        if (parsed.isEmpty()) {
            return unread(STAGE_PARSE, parser.id(), knownSha, UNEXPECTED_ERROR,
                    Map.of("exception", "EmptyParseResult"));
        }
        return new ReadDocument(hash, parser, parsed);
    }

    private DocumentReading unread(String stage, String parserId, Optional<String> sha256, String code,
            Map<String, String> params) {
        FileImportResult result = failures.failed(stage, parserId, sha256, code, params);
        return new UnreadDocument(result);
    }
}
