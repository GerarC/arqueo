package io.github.gerarc.arqueo.domain.importing.spi;

import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;

import java.util.List;

/** Pure reads of stored documents. */
public interface DocumentQueryPort {

    /** Live documents that failed or are unsupported. */
    List<DocumentOverview> findRejected();
}
