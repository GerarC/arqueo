package io.github.gerarc.arqueo.application.certificate.service;

import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;

/** Turns the figures of a certificate into tax entries, replacing those of the same file. */
public interface CertificateTaxEntries {

    /** Returns how many entries were created. */
    int replace(IncomeCertificate certificate);
}
