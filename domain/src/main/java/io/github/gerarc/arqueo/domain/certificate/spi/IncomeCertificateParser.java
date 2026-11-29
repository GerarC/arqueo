package io.github.gerarc.arqueo.domain.certificate.spi;

import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;

/** Strategy that reads one kind of income certificate from the extracted content of a PDF. */
public interface IncomeCertificateParser {

    /** Whether the document is this kind of certificate, judged by its content. */
    boolean supports(ExtractedDocument document);

    /**
     * Reads the certificate and checks that its boxes add up.
     *
     * @throws io.github.gerarc.arqueo.domain.certificate.exception.IncomeCertificateException if it cannot be read or does not add up
     */
    IncomeCertificate parse(ExtractedDocument document);
}
