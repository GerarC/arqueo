package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.domain.importing.model.*;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.DocumentRejection;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.domain.importing.model.KnownDocument;
import io.github.gerarc.arqueo.domain.importing.model.OverlappingStatement;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

import java.util.*;

/**
 * In-memory store of documents. Saving updates what {@link #findBySha256} reports, as the real store does.
 * Overlapping statements are kept per currency, as the real store filters them; the counts of a saved import
 * default to "every movement is new"; tests can set others.
 */
final class FakeDocumentCommandPort implements DocumentCommandPort {

    static final Currency COP = Currency.getInstance("COP");

    private record StoredOverlap(Currency currency, OverlappingStatement statement) {
    }

    private final Map<String, KnownDocument> known = new HashMap<>();
    private final List<StoredOverlap> overlapping = new ArrayList<>();
    private final List<Currency> overlapQueries = new ArrayList<>();
    private final List<DocumentImport> savedImports = new ArrayList<>();
    private final List<DocumentRejection> savedRejections = new ArrayList<>();
    private ImportCounts countsToReturn;

    /** A stored statement of the account in pesos. */
    FakeDocumentCommandPort withOverlapping(OverlappingStatement statement) {
        return withOverlapping(COP, statement);
    }

    FakeDocumentCommandPort withOverlapping(Currency currency, OverlappingStatement statement) {
        overlapping.add(new StoredOverlap(currency, statement));
        return this;
    }

    FakeDocumentCommandPort withCountsToReturn(ImportCounts counts) {
        this.countsToReturn = counts;
        return this;
    }

    FakeDocumentCommandPort withKnown(KnownDocument document) {
        known.put(document.sha256(), document);
        return this;
    }

    List<DocumentImport> savedImports() {
        return List.copyOf(savedImports);
    }

    List<DocumentRejection> savedRejections() {
        return List.copyOf(savedRejections);
    }

    /** The currencies the overlap check was asked about, in call order. */
    List<Currency> overlapQueries() {
        return List.copyOf(overlapQueries);
    }

    @Override
    public Optional<KnownDocument> findBySha256(String sha256) {
        return Optional.ofNullable(known.get(sha256));
    }

    @Override
    public List<OverlappingStatement> findOverlapping(UUID accountId, Currency currency, StatementPeriod period) {
        overlapQueries.add(currency);
        return overlapping.stream()
                .filter(stored -> stored.currency().equals(currency))
                .map(StoredOverlap::statement)
                .toList();
    }

    @Override
    public ImportCounts saveImported(DocumentImport document) {
        savedImports.add(document);
        known.put(document.sha256(), new KnownDocument(document.documentId(), document.sha256(),
                DocumentStatus.IMPORTED, Optional.of(document.parserId()), attemptsOf(document.sha256()) + 1));
        if (countsToReturn != null) {
            return countsToReturn;
        }
        int movements = document.statements().stream().mapToInt(statement -> statement.keys().size()).sum();
        return new ImportCounts(movements, 0);
    }

    @Override
    public void saveRejected(DocumentRejection rejection) {
        savedRejections.add(rejection);
        known.put(rejection.sha256(), new KnownDocument(FactIds.document(rejection.sha256()), rejection.sha256(),
                rejection.status(), Optional.empty(), attemptsOf(rejection.sha256()) + 1));
    }

    private int attemptsOf(String sha256) {
        return known.containsKey(sha256) ? known.get(sha256).attempts() : 0;
    }

    private List<List<UUID>> movementIds = List.of();
    private final List<DocumentImport> replacedReadings = new ArrayList<>();

    FakeDocumentCommandPort withMovementIds(List<List<UUID>> ids) {
        movementIds = ids;
        return this;
    }

    List<DocumentImport> replacedReadings() {
        return replacedReadings;
    }

    @Override
    public List<List<UUID>> findMovementIds(UUID documentId) {
        return movementIds;
    }

    @Override
    public void replaceReading(DocumentImport reading) {
        replacedReadings.add(reading);
    }
}
