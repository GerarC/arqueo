package io.github.gerarc.arqueo.domain.certificate.spi;

import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;

import java.time.Instant;

/** Writes of the stored income certificates. */
public interface IncomeCertificateCommandPort {

    /** Stores the certificate; a live one read from the same file (same hash) is retired first. */
    void save(IncomeCertificate certificate, Instant at);
}
