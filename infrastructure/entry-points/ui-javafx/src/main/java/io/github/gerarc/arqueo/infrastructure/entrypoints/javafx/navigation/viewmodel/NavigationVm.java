package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavNode.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavNode.InstitutionNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavNode.YearNode;
import io.github.gerarc.arqueo.uikit.component.organism.GenericTree.RowContent;
import java.util.List;
import java.util.Map;

/**
 * The tree to show: years newest first, each with its institutions, each with its accounts. {@code rows} holds the
 * texts of every row (avatar, lines, count), keyed by node (nodes are equal by identity of what they stand for, not
 * by their texts).
 */
public record NavigationVm(List<YearGroup> years, Map<NavNode, RowContent> rows) {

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

    /** An institution of a year and its accounts. */
    public record InstitutionGroup(InstitutionNode institution, List<AccountNode> accounts) {

        public InstitutionGroup {
            accounts = List.copyOf(accounts);
        }
    }

    public NavigationVm {
        years = List.copyOf(years);
        rows = Map.copyOf(rows);
    }

    public boolean isEmpty() {
        return years.isEmpty();
    }
}
