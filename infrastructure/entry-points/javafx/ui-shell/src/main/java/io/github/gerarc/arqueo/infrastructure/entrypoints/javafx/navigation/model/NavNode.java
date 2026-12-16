package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model;

/** What the navigation tree holds: a year, an institution inside a year, or an account inside an institution. */
public sealed interface NavNode permits YearNode, InstitutionNode, AccountNode {

    int year();
}
