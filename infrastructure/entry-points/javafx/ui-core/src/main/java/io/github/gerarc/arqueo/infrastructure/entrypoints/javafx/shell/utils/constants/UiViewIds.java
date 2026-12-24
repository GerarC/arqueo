package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants;

import java.util.Set;

/** The ids of the views the application itself offers; a view a user plugin contributes may not take one of them. */
public final class UiViewIds {

    public static final String ACCOUNTS = "accounts";
    public static final String SUMMARY = "summary";
    public static final String BEHAVIOUR = "behaviour";
    public static final String RECURRING = "recurring";
    public static final String CARDS = "cards";
    public static final String PROFILE = "profile";
    public static final String PORTFOLIO = "portfolio";
    public static final String PLANNING = "planning";
    public static final String DOCUMENTS = "documents";
    public static final String RECONCILIATION = "reconciliation";
    public static final String AUDIT = "audit";
    public static final Set<String> RESERVED = Set.of(ACCOUNTS, SUMMARY, BEHAVIOUR, RECURRING, CARDS, PROFILE, PORTFOLIO,
            PLANNING, DOCUMENTS, RECONCILIATION, AUDIT);

    private UiViewIds() {
    }
}
