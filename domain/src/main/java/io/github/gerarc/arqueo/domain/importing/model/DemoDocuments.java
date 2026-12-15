package io.github.gerarc.arqueo.domain.importing.model;

import java.util.List;

/**
 * The invented documents of the demo mode.
 *
 * @param imported the documents stored as imported, with their statements
 * @param rejected the documents stored as rejected
 */
public record DemoDocuments(List<DocumentImport> imported, List<DocumentRejection> rejected) {

    public DemoDocuments {
        imported = List.copyOf(imported);
        rejected = List.copyOf(rejected);
    }
}
