package io.github.gerarc.arqueo.application.coverage.utils;

import io.github.gerarc.arqueo.application.data.utils.EntitySource;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.domain.coverage.model.CoveredDocument;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.ENTITY_STATEMENT;

/** The stored statements: period, parser and whether they reconcile. No file name or path (they are never stored). */
public final class StatementEntitySource implements EntitySource {

    private static final EntityDescriptor DESCRIPTOR = new EntityDescriptor(ENTITY_STATEMENT, List.of(
            FieldDescriptor.of("id", FieldType.ID),
            FieldDescriptor.of("accountId", FieldType.ID),
            FieldDescriptor.of("parser", FieldType.TEXT),
            FieldDescriptor.of("from", FieldType.DATE),
            FieldDescriptor.of("to", FieldType.DATE),
            FieldDescriptor.of("reconciliation", FieldType.ENUM)));

    private final GetCoverageReportServicePort coverage;

    public StatementEntitySource(GetCoverageReportServicePort coverage) {
        this.coverage = Objects.requireNonNull(coverage, "coverage");
    }

    @Override
    public EntityDescriptor descriptor() {
        return DESCRIPTOR;
    }

    @Override
    public List<Map<String, Object>> rows() {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (AccountCoverage account : coverage.getCoverageReport().accounts()) {
            for (CoveredDocument document : account.documents()) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", document.documentId().toString());
                row.put("accountId", account.accountId().toString());
                row.put("parser", document.parserId());
                row.put("from", document.period().from());
                row.put("to", document.period().to());
                row.put("reconciliation", document.reconciliation().name());
                rows.add(row);
            }
        }
        return rows;
    }
}
