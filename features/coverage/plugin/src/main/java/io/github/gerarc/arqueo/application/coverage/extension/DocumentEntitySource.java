package io.github.gerarc.arqueo.application.coverage.extension;

import io.github.gerarc.arqueo.domain.data.extension.EntitySource;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;
import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.ENTITY_DOCUMENT;

/**
 * The documents that are stored but have no statement (failed or unsupported), with the stable code of the reason. No
 * file name, path, hash or text of the file: only that it exists and why it was left out.
 */
public final class DocumentEntitySource implements EntitySource {

    private static final EntityDescriptor DESCRIPTOR = new EntityDescriptor(ENTITY_DOCUMENT, List.of(
            FieldDescriptor.of("id", FieldType.ID),
            FieldDescriptor.of("status", FieldType.ENUM),
            FieldDescriptor.of("code", FieldType.TEXT)));

    private final GetCoverageReportServicePort coverage;

    public DocumentEntitySource(GetCoverageReportServicePort coverage) {
        this.coverage = Objects.requireNonNull(coverage, "coverage");
    }

    @Override
    public EntityDescriptor descriptor() {
        return DESCRIPTOR;
    }

    @Override
    public List<Map<String, Object>> rows() {
        return coverage.getCoverageReport().rejectedDocuments().stream()
                .map(DocumentEntitySource::row)
                .toList();
    }

    private static Map<String, Object> row(DocumentOverview document) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", document.documentId().toString());
        row.put("status", document.status().name());
        row.put("code", document.code());
        return row;
    }
}
