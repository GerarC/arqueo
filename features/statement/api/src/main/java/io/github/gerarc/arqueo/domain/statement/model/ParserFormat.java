package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;

import java.util.Objects;

/**
 * What a parser reads: a product of an institution. Screens build every name from this, so a new institution needs
 * no change in them.
 *
 * @param institution          the code the parser gives its accounts
 * @param institutionName      the brand name, the same in every language
 * @param institutionShortName the brand name for narrow places
 * @param kind                 the product
 */
public record ParserFormat(Institution institution, String institutionName, String institutionShortName,
        AccountKind kind) {

    public ParserFormat {
        Objects.requireNonNull(institution, "institution");
        Objects.requireNonNull(institutionName, "institutionName");
        Objects.requireNonNull(institutionShortName, "institutionShortName");
        Objects.requireNonNull(kind, "kind");
    }
}
