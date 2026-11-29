package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.mapper;

import io.github.gerarc.arqueo.domain.movement.model.BalanceHistory;
import io.github.gerarc.arqueo.domain.movement.model.BalancePoint;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.viewmodel.BalanceVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.viewmodel.BalanceVm.PointVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import java.util.Comparator;
import java.util.List;

/** Turns a balance history into the view model of the chart. */
public final class BalanceMapper {

    private final Messages messages;
    private final DisplayFormats formats;

    public BalanceMapper(Messages messages, DisplayFormats formats) {
        this.messages = messages;
        this.formats = formats;
    }

    /**
     * One chart per currency of the account. Never empty: an account with no history gets one empty chart. The line
     * is named after the account alone, or after the account and the currency when there are several currencies.
     */
    public List<BalanceVm> mapAll(String accountLabel, List<BalanceHistory> histories) {
        if (histories.isEmpty()) {
            return List.of(new BalanceVm(accountLabel, "", List.of(), "", "", ""));
        }
        boolean several = histories.size() > 1;
        return histories.stream()
                .map(history -> map(several
                        ? messages.get("account.ledger.title", accountLabel, history.currency().getCurrencyCode())
                        : accountLabel, history))
                .toList();
    }

    public BalanceVm map(String seriesName, BalanceHistory history) {
        List<BalancePoint> points = history.points();
        String currency = history.currency().getCurrencyCode();
        if (points.isEmpty()) {
            return new BalanceVm(seriesName, currency, List.of(), "", "", "");
        }
        List<PointVm> mapped = points.stream()
                .map(point -> new PointVm(point.date(), point.balance().amount().doubleValue(),
                        formats.money(point.balance())))
                .toList();
        Money min = points.stream().map(BalancePoint::balance)
                .min(Comparator.comparing(Money::amount)).orElseThrow();
        Money max = points.stream().map(BalancePoint::balance)
                .max(Comparator.comparing(Money::amount)).orElseThrow();
        return new BalanceVm(seriesName, currency, mapped, messages.get("balance.points", String.valueOf(points.size())),
                formats.money(min), formats.money(max));
    }
}
