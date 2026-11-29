package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.viewmodel;

import java.time.LocalDate;
import java.util.List;

/**
 * The balance chart of one ledger of an account (one currency) as the screen shows it. The plotted values are doubles for drawing only; every
 * text the user reads is already formatted.
 *
 * @param seriesName the line name (the account label, followed by the currency when the account has several)
 * @param currency   the ISO code of the currency of the ledger; empty when there is no history at all
 * @param points     the points of the line, by date
 * @param pointsText how many points there are, as a text
 * @param minText    the lowest balance of the range, as a text (empty when there are no points)
 * @param maxText    the highest balance of the range, as a text (empty when there are no points)
 */
public record BalanceVm(String seriesName, String currency, List<PointVm> points, String pointsText, String minText,
        String maxText) {

    public BalanceVm {
        points = List.copyOf(points);
    }

    public boolean empty() {
        return points.isEmpty();
    }

    /** One point: its day, the value to plot and the balance text for its tooltip. */
    public record PointVm(LocalDate date, double plotted, String balanceText) {
    }
}
