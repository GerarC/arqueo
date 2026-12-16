package io.github.gerarc.arqueo.application.coverage.utils;

import io.github.gerarc.arqueo.application.data.utils.EntitySource;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.ENTITY_ACCOUNT;

/** The accounts that have stored statements: institution, kind, last four digits (never the number) and coverage. */
public final class AccountEntitySource implements EntitySource {

    private static final EntityDescriptor DESCRIPTOR = new EntityDescriptor(ENTITY_ACCOUNT, List.of(
            FieldDescriptor.of("id", FieldType.ID),
            FieldDescriptor.of("institution", FieldType.TEXT),
            FieldDescriptor.of("kind", FieldType.ENUM),
            FieldDescriptor.of("last4", FieldType.TEXT),
            FieldDescriptor.of("currency", FieldType.TEXT),
            FieldDescriptor.of("firstDate", FieldType.DATE),
            FieldDescriptor.of("coveredUntil", FieldType.DATE),
            FieldDescriptor.of("gapCount", FieldType.INTEGER)));

    private final GetCoverageReportServicePort coverage;

    public AccountEntitySource(GetCoverageReportServicePort coverage) {
        this.coverage = Objects.requireNonNull(coverage, "coverage");
    }

    @Override
    public EntityDescriptor descriptor() {
        return DESCRIPTOR;
    }

    @Override
    public List<Map<String, Object>> rows() {
        return coverage.getCoverageReport().accounts().stream().map(AccountEntitySource::row).toList();
    }

    private static Map<String, Object> row(AccountCoverage account) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", account.accountId().toString());
        row.put("institution", account.account().institution().code());
        row.put("kind", account.account().kind().name());
        row.put("last4", account.account().last4());
        row.put("currency", account.currency().getCurrencyCode());
        row.put("firstDate", account.firstDate());
        row.put("coveredUntil", account.coveredUntil());
        row.put("gapCount", (long) account.gaps().size());
        return row;
    }
}
