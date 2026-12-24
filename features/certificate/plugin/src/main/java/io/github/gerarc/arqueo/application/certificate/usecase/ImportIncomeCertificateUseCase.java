package io.github.gerarc.arqueo.application.certificate.usecase;

import io.github.gerarc.arqueo.application.certificate.service.CertificateReader;
import io.github.gerarc.arqueo.application.certificate.service.CertificateTaxEntries;
import io.github.gerarc.arqueo.domain.certificate.api.ImportIncomeCertificateServicePort;
import io.github.gerarc.arqueo.domain.certificate.model.CertificateImport;
import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateCommandPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Objects;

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

    private final CertificateReader reader;
    private final CertificateTaxEntries entries;
    private final IncomeCertificateCommandPort certificates;
    private final ClockPort clock;

    public ImportIncomeCertificateUseCase(CertificateReader reader, CertificateTaxEntries entries,
            IncomeCertificateCommandPort certificates, ClockPort clock) {
        this.reader = Objects.requireNonNull(reader, "reader");
        this.entries = Objects.requireNonNull(entries, "entries");
        this.certificates = Objects.requireNonNull(certificates, "certificates");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public CertificateImport importIncomeCertificate(Path file) {
        IncomeCertificate certificate = reader.read(file);
        Instant at = clock.now();
        certificates.save(certificate, at);
        int created = entries.replace(certificate, at);
        log.log(System.Logger.Level.INFO, "Income certificate imported: year {0}, {1} entries", certificate.year(),
                created);
        return new CertificateImport(certificate.year(), created);
    }
}
