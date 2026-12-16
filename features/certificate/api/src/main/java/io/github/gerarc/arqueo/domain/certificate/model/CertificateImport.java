package io.github.gerarc.arqueo.domain.certificate.model;

/** What importing a certificate did: the year it certifies and how many entries it now holds. */
public record CertificateImport(int year, int entries) {
}
