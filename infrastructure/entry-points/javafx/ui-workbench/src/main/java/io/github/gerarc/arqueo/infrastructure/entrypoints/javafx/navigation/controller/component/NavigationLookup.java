package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.InstitutionGroup;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.InstitutionNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.YearNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavigationVm;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/** Questions about the tree that is shown now: first year, institution or account, and the accounts of a year. */
public final class NavigationLookup {

    private NavigationVm current;

    public void update(NavigationVm navigation) {
        current = navigation;
    }

    public NavigationVm current() {
        return current;
    }

    public Optional<YearNode> firstYear() {
        return current == null || current.isEmpty() ? Optional.empty()
                : Optional.of(current.years().get(0).year());
    }

    public Optional<InstitutionNode> firstInstitution(int year) {
        return institutionsOf(year).stream().map(InstitutionGroup::institution).findFirst();
    }

    public List<AccountNode> accountsOf(int year) {
        return institutionsOf(year).stream().flatMap(group -> group.accounts().stream()).toList();
    }

    public List<AccountNode> accountsOf(int year, String institutionCode) {
        return institutionsOf(year).stream()
                .filter(group -> group.institution().institutionCode().equals(institutionCode))
                .flatMap(group -> group.accounts().stream())
                .toList();
    }

    /** Every account of every year, once each (the newest year's node wins). */
    public List<AccountNode> allAccounts() {
        if (current == null) {
            return List.of();
        }
        Map<UUID, AccountNode> byId = new LinkedHashMap<>();
        current.years().forEach(group -> group.accounts().forEach(node -> byId.putIfAbsent(node.accountId(), node)));
        return List.copyOf(byId.values());
    }

    private List<InstitutionGroup> institutionsOf(int year) {
        return current == null ? List.of() : Stream.concat(current.all().stream(), current.years().stream())
                .filter(group -> group.year().year() == year)
                .flatMap(group -> group.institutions().stream())
                .toList();
    }
}
