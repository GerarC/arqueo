package io.github.gerarc.arqueo.domain.importing.model;

/**
 * A file format an importer of a plugin reads, as the interface shows it.
 *
 * @param id        the importer's id
 * @param label     what the format is called
 * @param extension the file extension, without the dot
 */
public record ImporterInfo(String id, String label, String extension) {
}
