package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import java.util.Objects;

/**
 * What a parser reads (contract 4). The names on screen are built from it.
 *
 * @param institution          the same code the parser puts in {@link ParsedStatement#institution()}
 * @param institutionName      the brand name, the same in every language
 * @param institutionShortName the brand name for narrow places
 * @param kind                 the product
 */
public record ParserFormat(String institution, String institutionName, String institutionShortName,
        ProductKind kind) {

    public ParserFormat {
        Objects.requireNonNull(institution, "institution");
        Objects.requireNonNull(institutionName, "institutionName");
        Objects.requireNonNull(institutionShortName, "institutionShortName");
        Objects.requireNonNull(kind, "kind");
    }
}
