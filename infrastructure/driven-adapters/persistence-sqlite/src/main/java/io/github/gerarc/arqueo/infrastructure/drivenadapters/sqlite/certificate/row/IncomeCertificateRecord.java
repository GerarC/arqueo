package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.certificate.row;

/** An income certificate as the table stores it (every value as text, boxes as "number=value" pairs). */
public record IncomeCertificateRecord(String id, String fileSha256, int year, String from, String to, String boxes) {
}
