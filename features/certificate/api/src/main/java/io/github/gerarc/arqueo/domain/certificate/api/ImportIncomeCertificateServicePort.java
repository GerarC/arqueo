package io.github.gerarc.arqueo.domain.certificate.api;

import io.github.gerarc.arqueo.domain.certificate.model.CertificateImport;

import java.nio.file.Path;

/** Reads a certificate of income and withholdings (form 220) and turns its figures into tax entries of its year. */
public interface ImportIncomeCertificateServicePort {

    CertificateImport importIncomeCertificate(Path file);
}
