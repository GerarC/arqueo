package io.github.gerarc.arqueo.domain.certificate.spi;

import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;

import java.util.List;

/** Reads of the stored income certificates. */
public interface IncomeCertificateQueryPort {

    /** The live certificates of the taxable year, in the order they were stored. */
    List<IncomeCertificate> findByYear(int year);
}
