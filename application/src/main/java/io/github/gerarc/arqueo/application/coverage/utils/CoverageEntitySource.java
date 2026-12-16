package io.github.gerarc.arqueo.application.coverage.utils;

import io.github.gerarc.arqueo.application.data.utils.EntitySource;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.ENTITY_COVERAGE;

/** A read-only dataset: for every account the runs of days that documents cover ({@code COVERED}) and the gaps. */
public final class CoverageEntitySource implements EntitySource {

    private static final String COVERED = "COVERED";
    private static final String GAP = "GAP";

    private static final EntityDescriptor DESCRIPTOR = new EntityDescriptor(ENTITY_COVERAGE, List.of(
            FieldDescriptor.of("accountId", FieldType.ID),
            FieldDescriptor.of("kind", FieldType.ENUM),
            FieldDescriptor.of("from", FieldType.DATE),
            FieldDescriptor.of("to", FieldType.DATE)));

    private final GetCoverageReportServicePort coverage;

    public CoverageEntitySource(GetCoverageReportServicePort coverage) {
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
            account.covered().forEach(range -> rows.add(row(account, COVERED, range)));
            account.gaps().forEach(range -> rows.add(row(account, GAP, range)));
        }
        return rows;
    }

    private static Map<String, Object> row(AccountCoverage account, String kind, DateRange range) {
        Map<String, Object> row = new HashMap<>();
        row.put("accountId", account.accountId().toString());
        row.put("kind", kind);
        row.put("from", range.from());
        row.put("to", range.to());
        return row;
    }
}
