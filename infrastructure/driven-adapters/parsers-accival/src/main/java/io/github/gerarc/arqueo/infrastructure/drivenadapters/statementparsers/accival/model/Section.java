package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model;

import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioFigure;

/** The section labels of the detail page and the summary figure whose total each one repeats. */
public enum Section {
    ASSETS("Activos", PortfolioFigure.TOTAL_ASSETS),
    CASH("Saldos en Efectivo", PortfolioFigure.CASH),
    EQUITY("Renta Variable", PortfolioFigure.EQUITY),
    FUNDS("Fondo de Inversión Colectiva", PortfolioFigure.COLLECTIVE_FUNDS),
    LIABILITIES("Pasivos", PortfolioFigure.TOTAL_LIABILITIES);

    public final String key;
    public final PortfolioFigure figure;

    Section(String label, PortfolioFigure figure) {
        this.key = TextNormalizer.key(label);
        this.figure = figure;
    }
}
