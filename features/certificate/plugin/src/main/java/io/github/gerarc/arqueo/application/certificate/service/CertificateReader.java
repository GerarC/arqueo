package io.github.gerarc.arqueo.application.certificate.service;

import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import java.nio.file.Path;

/** Extracts and parses a form 220. */
public interface CertificateReader {

    IncomeCertificate read(Path file);
}
