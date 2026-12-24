package io.github.gerarc.arqueo.application.certificate.service.impl;

import io.github.gerarc.arqueo.application.certificate.service.CertificateReader;
import io.github.gerarc.arqueo.domain.certificate.exception.IncomeCertificateException;
import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateParser;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

public final class DefaultCertificateReader implements CertificateReader {

    private final System.Logger log = System.getLogger(DefaultCertificateReader.class.getName());

    private final PdfTextExtractor extractor;
    private final IncomeCertificateParser parser;

    public DefaultCertificateReader(PdfTextExtractor extractor, IncomeCertificateParser parser) {
        this.extractor = Objects.requireNonNull(extractor, "extractor");
        this.parser = Objects.requireNonNull(parser, "parser");
    }

    @Override
    public IncomeCertificate read(Path file) {
        ExtractedDocument document = extractor.extract(file, Optional.empty());
        if (!parser.supports(document)) {
            log.log(System.Logger.Level.WARNING, "Income certificate not supported by the parser");
            throw IncomeCertificateException.unsupported();
        }
        return parser.parse(document);
    }
}
