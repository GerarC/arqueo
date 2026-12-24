package io.github.gerarc.arqueo.domain.importing.api;

import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import java.util.List;

/** The documents that failed or are unsupported. */
public interface ListRejectedDocumentsServicePort {

    List<DocumentOverview> listRejectedDocuments();
}
