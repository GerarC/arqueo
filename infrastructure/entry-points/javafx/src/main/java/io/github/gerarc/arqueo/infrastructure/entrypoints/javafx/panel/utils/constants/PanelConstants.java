package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants;

import java.util.List;

/** Constants of the "My panel" view. */
public final class PanelConstants {

    private PanelConstants() {
    }

    public static final String VIEW_ID = "panel";
    public static final String ID_BALANCE = "arqueo.balance";
    public static final String ID_FLOW = "arqueo.flow";
    public static final String ID_BUDGETS = "arqueo.budgets";
    public static final String ID_COVERAGE = "arqueo.coverage";
    public static final String ID_DOCUMENTS = "arqueo.documents";
    /** What the panel shows until the user chooses. */
    public static final List<String> DEFAULT_SHOWN = List.of(ID_BALANCE, ID_FLOW);
    /** The currency a person with accounts in several uses first, when there is no better signal. */
    public static final String PREFERRED_CURRENCY = "COP";
    /** The data scopes the widgets of Arqueo itself read with. */
    public static final java.util.Set<String> SCOPES = java.util.Set.of("data:summary:read", "data:budget:read",
            "data:coverage:read", "data:document:read");
    public static final int FLOW_MONTHS = 12;
    public static final int COVERAGE_ROWS = 10;
    public static final double GAP = 12;
}
