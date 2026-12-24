package io.github.gerarc.arqueo.application.certificate.service.impl;

import io.github.gerarc.arqueo.domain.taxentry.api.RemoveTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.AddTaxEntryServicePort;
import io.github.gerarc.arqueo.domain.taxentry.model.AddTaxEntryCommand;
import io.github.gerarc.arqueo.domain.taxentry.api.ListTaxEntriesServicePort;
import io.github.gerarc.arqueo.application.certificate.service.CertificateTaxEntries;
import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntryBlock;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.certificate.utils.constants.DefaultCertificateTaxEntriesConstants.COP;
import static io.github.gerarc.arqueo.application.certificate.utils.constants.DefaultCertificateTaxEntriesConstants.TAG_LENGTH;

public final class DefaultCertificateTaxEntries implements CertificateTaxEntries {

    private final ListTaxEntriesServicePort queries;
    private final RemoveTaxEntryServicePort remover;
    private final AddTaxEntryServicePort adder;

    public DefaultCertificateTaxEntries(ListTaxEntriesServicePort queries, RemoveTaxEntryServicePort remover,
            AddTaxEntryServicePort adder) {
        this.queries = Objects.requireNonNull(queries, "queries");
        this.remover = Objects.requireNonNull(remover, "remover");
        this.adder = Objects.requireNonNull(adder, "adder");
    }

    @Override
    public int replace(IncomeCertificate certificate) {
        String reference = "Form 220 " + certificate.fileSha256().substring(0, TAG_LENGTH);
        for (TaxEntry old : queries.listTaxEntries(certificate.year())) {
            if (old.reference().equals(reference)) {
                remover.removeTaxEntry(old.id());
            }
        }
        int created = 0;
        for (Map.Entry<TaxEntryBlock, BigDecimal> figure : figures(certificate).entrySet()) {
            adder.addTaxEntry(new AddTaxEntryCommand(certificate.year(), figure.getKey(), "Form 220",
                    new Money(figure.getValue(), COP), reference));
            created++;
        }
        return created;
    }

    /** The non-zero figures of the certificate by entry block, in a fixed order. */
    private static Map<TaxEntryBlock, BigDecimal> figures(IncomeCertificate certificate) {
        Map<TaxEntryBlock, BigDecimal> figures = new LinkedHashMap<>();
        figures.put(TaxEntryBlock.LABOR_INCOME, certificate.boxOrZero(52));
        figures.put(TaxEntryBlock.MANDATORY_HEALTH, certificate.boxOrZero(53));
        figures.put(TaxEntryBlock.MANDATORY_PENSION, certificate.boxOrZero(54));
        BigDecimal voluntaryTotal = BigDecimal.ZERO;
        for (int box : List.of(55, 56, 57, 58)) {
            voluntaryTotal = voluntaryTotal.add(certificate.boxOrZero(box));
        }
        figures.put(TaxEntryBlock.VOLUNTARY_PENSION_AFC, voluntaryTotal);
        figures.put(TaxEntryBlock.LABOR_WITHHOLDING, certificate.boxOrZero(60));
        figures.values().removeIf(value -> value.signum() == 0);
        return figures;
    }
}
