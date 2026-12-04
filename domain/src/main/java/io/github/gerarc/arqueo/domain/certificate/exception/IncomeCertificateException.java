package io.github.gerarc.arqueo.domain.certificate.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;

/** A certificate cannot be read or its figures do not add up. The code says why; the UI translates it. */
public class IncomeCertificateException extends DomainException {

    private static final long serialVersionUID = 1L;

    private IncomeCertificateException(String code, Map<String, String> params) {
        super(code, params);
    }

    /** The document is not a certificate the parser recognises. */
    public static IncomeCertificateException unsupported() {
        return new IncomeCertificateException("certificate.unsupported", Map.of());
    }

    /** A part of the document could not be read (the year, the period or the value of a box). */
    public static IncomeCertificateException unreadable(String part) {
        return new IncomeCertificateException("certificate.unreadable", Map.of("part", part));
    }

    /** A check between boxes failed: the certificate is not imported. */
    public static IncomeCertificateException totalMismatch(String check) {
        return new IncomeCertificateException("certificate.totalMismatch", Map.of("check", check));
    }
}
