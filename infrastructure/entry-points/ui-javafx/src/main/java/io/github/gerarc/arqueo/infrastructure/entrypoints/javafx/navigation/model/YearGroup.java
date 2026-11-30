package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model;

import java.util.List;

/** A year and the institutions that have accounts with statements in it. */
public record YearGroup(YearNode year, List<InstitutionGroup> institutions) {

    public YearGroup {
        institutions = List.copyOf(institutions);
    }

    /** Every account of the year, institution by institution. */
    public List<AccountNode> accounts() {
        return institutions.stream().flatMap(group -> group.accounts().stream()).toList();
    }
}
