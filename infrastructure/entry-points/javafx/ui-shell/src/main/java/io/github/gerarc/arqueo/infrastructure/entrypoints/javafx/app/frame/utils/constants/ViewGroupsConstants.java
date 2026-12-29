package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.utils.constants;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiViewIds;

import java.util.List;
import java.util.Set;

/** The groups of the menu, in the order they are listed. */
public final class ViewGroupsConstants {

    public static final List<Set<String>> GROUPS = List.of(
            Set.of(UiViewIds.ACCOUNTS, UiViewIds.CARDS, UiViewIds.PORTFOLIO),
            Set.of(UiViewIds.SUMMARY, UiViewIds.BEHAVIOUR, UiViewIds.RECURRING, UiViewIds.PROFILE,
                    UiViewIds.PLANNING),
            Set.of(UiViewIds.DOCUMENTS, UiViewIds.RECONCILIATION, UiViewIds.AUDIT));

    /** The message keys of the group headings, in the same order. */
    public static final List<String> HEADINGS = List.of("sidebar.group.money", "sidebar.group.analysis",
            "sidebar.group.data");

    private ViewGroupsConstants() {
    }
}
