package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row;

import java.util.List;
import java.util.Objects;

/** Everything written for one imported statement. */
public record StatementRows(
        AccountRow account,
        StatementRow statement,
        List<FigureRow> figures,
        List<MovementRow> movements,
        List<MovementSourceRow> sources,
        List<PositionRow> positions,
        List<DetailRow> details,
        List<TermRow> terms) {

    /** Rows of a statement that has no portfolio positions. */
    public StatementRows(AccountRow account, StatementRow statement, List<FigureRow> figures,
            List<MovementRow> movements, List<MovementSourceRow> sources) {
        this(account, statement, figures, movements, sources, List.of(), List.of(), List.of());
    }

    public StatementRows {
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(statement, "statement");
        figures = List.copyOf(figures);
        movements = List.copyOf(movements);
        sources = List.copyOf(sources);
        positions = List.copyOf(positions);
        details = List.copyOf(details);
        terms = List.copyOf(terms);
    }
}
