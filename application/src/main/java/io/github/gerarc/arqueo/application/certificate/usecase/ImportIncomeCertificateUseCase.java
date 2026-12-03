package io.github.gerarc.arqueo.application.certificate.usecase;

import static io.github.gerarc.arqueo.application.certificate.utils.constants.ImportIncomeCertificateUseCaseConstants.COP;
import static io.github.gerarc.arqueo.application.certificate.utils.constants.ImportIncomeCertificateUseCaseConstants.TAG_LENGTH;

import io.github.gerarc.arqueo.domain.certificate.api.ImportIncomeCertificateServicePort;
import io.github.gerarc.arqueo.domain.certificate.exception.IncomeCertificateException;
import io.github.gerarc.arqueo.domain.certificate.model.CertificateImport;
import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateCommandPort;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateParser;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntryBlock;
import io.github.gerarc.arqueo.domain.tax.spi.TaxEntryCommandPort;
import io.github.gerarc.arqueo.domain.tax.spi.TaxEntryQueryPort;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Reads a form 220 and stores its figures as tax entries of its year: gross income (box 52), mandatory health (53) and
 * pension (54), voluntary pension and AFC (55 to 58 added), and the withholding on labor income (60). Only the figures
 * that are not zero become entries. Every entry carries the first characters of the file hash as its reference, so
 * importing the same file again replaces its entries instead of duplicating them; certificates of other employers
 * (other files) add up. The certificate itself is also stored (retiring the one read from the same file) so the tax
 * report can compare it with the payroll deposits.
 */
public final class ImportIncomeCertificateUseCase implements ImportIncomeCertificateServicePort {

    private final System.Logger log = System.getLogger(ImportIncomeCertificateUseCase.class.getName());

    private final PdfTextExtractor extractor;
    private final IncomeCertificateParser parser;
    private final TaxEntryQueryPort queries;
    private final TaxEntryCommandPort commands;
    private final IncomeCertificateCommandPort certificates;
    private final ClockPort clock;

    public ImportIncomeCertificateUseCase(PdfTextExtractor extractor, IncomeCertificateParser parser,
            TaxEntryQueryPort queries, TaxEntryCommandPort commands, IncomeCertificateCommandPort certificates,
            ClockPort clock) {
        this.extractor = Objects.requireNonNull(extractor, "extractor");
        this.parser = Objects.requireNonNull(parser, "parser");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.commands = Objects.requireNonNull(commands, "commands");
        this.certificates = Objects.requireNonNull(certificates, "certificates");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public CertificateImport importIncomeCertificate(Path file) {
        ExtractedDocument document = extractor.extract(file, PdfPasswordProvider.none());
        if (!parser.supports(document)) {
            log.log(System.Logger.Level.WARNING, "Income certificate not supported by the parser");
            throw IncomeCertificateException.unsupported();
        }
        IncomeCertificate certificate = parser.parse(document);
        String reference = "Form 220 " + certificate.fileSha256().substring(0, TAG_LENGTH);
        Instant at = clock.now();
        certificates.save(certificate, at);
        for (TaxEntry old : queries.findByYear(certificate.year())) {
            if (old.reference().equals(reference)) {
                commands.remove(old.id(), at);
            }
        }
        int created = 0;
        for (Map.Entry<TaxEntryBlock, BigDecimal> figure : figures(certificate).entrySet()) {
            commands.save(new TaxEntry(UUID.randomUUID(), certificate.year(), figure.getKey(), "Form 220",
                    new Money(figure.getValue(), COP), reference), at);
            created++;
        }
        log.log(System.Logger.Level.INFO, "Income certificate imported: year {0}, {1} entries", certificate.year(),
                created);
        return new CertificateImport(certificate.year(), created);
    }

    /** The non-zero figures of the certificate by entry block, in a fixed order. */
    static Map<TaxEntryBlock, BigDecimal> figures(IncomeCertificate certificate) {
        Map<TaxEntryBlock, BigDecimal> figures = new LinkedHashMap<>();
        figures.put(TaxEntryBlock.LABOR_INCOME, certificate.boxOrZero(52));
        figures.put(TaxEntryBlock.MANDATORY_HEALTH, certificate.boxOrZero(53));
        figures.put(TaxEntryBlock.MANDATORY_PENSION, certificate.boxOrZero(54));
        List<Integer> voluntary = new ArrayList<>(List.of(55, 56, 57, 58));
        BigDecimal voluntaryTotal = BigDecimal.ZERO;
        for (int box : voluntary) {
            voluntaryTotal = voluntaryTotal.add(certificate.boxOrZero(box));
        }
        figures.put(TaxEntryBlock.VOLUNTARY_PENSION_AFC, voluntaryTotal);
        figures.put(TaxEntryBlock.LABOR_WITHHOLDING, certificate.boxOrZero(60));
        figures.values().removeIf(value -> value.signum() == 0);
        return figures;
    }
}
