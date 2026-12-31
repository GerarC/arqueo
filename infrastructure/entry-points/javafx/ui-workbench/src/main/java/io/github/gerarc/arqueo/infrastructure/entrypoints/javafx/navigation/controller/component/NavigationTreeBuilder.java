package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.InstitutionGroup;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.NavNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavigationVm;
import io.github.gerarc.arqueo.uikit.component.organism.model.Node;

import java.util.List;
import java.util.stream.Stream;

/** Turns the navigation view model into the roots of the tree: years, institutions, accounts. */
public final class NavigationTreeBuilder {

    private NavigationTreeBuilder() {
    }

    public static List<Node<NavNode>> roots(NavigationVm navigation) {
        return Stream.concat(navigation.all().stream(), navigation.years().stream())
                .map(group -> new Node<NavNode>(group.year(),
                        group.institutions().stream().map(NavigationTreeBuilder::institution).toList()))
                .toList();
    }

    private static Node<NavNode> institution(InstitutionGroup group) {
        return new Node<NavNode>(group.institution(),
                group.accounts().stream().<Node<NavNode>>map(Node::leaf).toList());
    }
}
