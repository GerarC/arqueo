package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.account.model.Institution;

/**
 * Anything the application reads figures from. Statements are the MVP; payslips and tax certificates
 * join the hierarchy later (ADR 0006).
 */
public sealed interface SourceDocument permits Statement {

    /** SHA-256 of the file the document was read from: its identity. */
    String fileSha256();

    Institution institution();
}
