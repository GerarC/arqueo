package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model;

import java.util.List;

/** An institution of a year and its accounts. */
public record InstitutionGroup(InstitutionNode institution, List<AccountNode> accounts) {

    public InstitutionGroup {
        accounts = List.copyOf(accounts);
    }
}
