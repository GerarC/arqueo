package io.github.gerarc.arqueo.domain.importing.spi;

import io.github.gerarc.arqueo.domain.statement.model.Statement;

import java.util.List;

/** Reads statements from the bytes of a file that is not a PDF. */
public interface StatementImporter {

    String id();

    /** What the format is called. */
    String label();

    /** The file extension it reads, without the dot. */
    String extension();

    /**
     * @param sha256 SHA-256 of {@code content}, to stamp every figure with where it came from
     * @throws io.github.gerarc.arqueo.domain.shared.exception.DomainException when the file is not valid or does not reconcile
     */
    List<Statement> read(byte[] content, String sha256);
}
