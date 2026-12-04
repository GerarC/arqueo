package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.viewmodel.ProfileVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.MoneyParts;
import io.github.gerarc.arqueo.uikit.component.atom.Figure;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import javafx.scene.Node;

import java.math.BigDecimal;
import java.util.Currency;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.utils.constants.ProfileControllerConstants.GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.utils.constants.ProfileControllerConstants.TILE_MIN_WIDTH;

/** The rows of key figures of the profile: flow, position and financial costs. */
public final class ProfileTiles {

    private final Messages messages;
    private final DisplayFormats formats;
    private final MoneyFormat money;

    public ProfileTiles(Messages messages, DisplayFormats formats, MoneyFormat money) {
        this.messages = messages;
        this.formats = formats;
        this.money = money;
    }

    public Node flow(ProfileVm profile) {
        Currency currency = profile.currency();
        return row(
                amount("summary.kpi.income", profile.income(), currency),
                amount("summary.kpi.expense", profile.spent(), currency),
                amount("summary.kpi.net", profile.net(), currency),
                text("summary.kpi.savingsRate", percent(profile.savingsRate())),
                amount("profile.kpi.averageSpend", profile.averageSpend(), currency));
    }

    public Node position(ProfileVm profile) {
        Currency currency = profile.currency();
        return row(
                amountOrDash("profile.kpi.netWorth", profile.netWorth(), currency),
                amountOrDash("profile.kpi.liquid", profile.liquid(), currency),
                text("profile.kpi.runway", profile.runwayMonths() == null ? "-"
                        : messages.get("profile.months", format(profile.runwayMonths(), 1))),
                amountOrDash("profile.kpi.debts", profile.debts(), currency),
                text("profile.kpi.debtRatio", percent(profile.debtRatio())));
    }

    /** The financial costs: the total, its share of the income and one tile per kind of cost. */
    public Node costs(ProfileVm profile) {
        Currency currency = profile.currency();
        ResponsiveGrid grid = row(
                amount("profile.kpi.costs", profile.totalCosts(), currency),
                text("profile.kpi.costsShare", percent(profile.costsShare())));
        profile.costs().forEach(line -> grid.getChildren().add(
                tile(new Figure(line.label(), parts(line.amount(), currency).whole(),
                        parts(line.amount(), currency).fraction()))));
        return new Card(messages.get("profile.card.costs"), grid);
    }

    private ResponsiveGrid row(Node... tiles) {
        ResponsiveGrid grid = new ResponsiveGrid(TILE_MIN_WIDTH, GAP);
        grid.getChildren().addAll(tiles);
        return grid;
    }

    private Node tile(Figure figure) {
        return new Card(null, figure.compact());
    }

    private Node amount(String labelKey, double value, Currency currency) {
        MoneyParts parts = parts(value, currency);
        return tile(new Figure(messages.get(labelKey), parts.whole(), parts.fraction()));
    }

    private Node amountOrDash(String labelKey, Double value, Currency currency) {
        return value == null ? text(labelKey, "-") : amount(labelKey, value, currency);
    }

    private Node text(String labelKey, String value) {
        return tile(new Figure(messages.get(labelKey), value));
    }

    private MoneyParts parts(double value, Currency currency) {
        return money.parts(BigDecimal.valueOf(value), currency);
    }

    private String percent(Double fraction) {
        return fraction == null ? "-" : format(fraction * 100, 1) + " %";
    }

    private String format(double value, int decimals) {
        return String.format(formats.formatLocale(), "%." + decimals + "f", value);
    }
}
