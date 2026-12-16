package io.github.gerarc.arqueo.domain.profile.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.YearMonth;
import java.util.Objects;

/**
 * The position at the end of a month, from the closing balances of the statements. Assets, liquid and debts are
 * positive; the net worth is assets minus debts. Liquid is the part of the assets that sits in savings accounts.
 */
public record NetWorthPoint(YearMonth month, Money assets, Money liquid, Money debts, Money netWorth) {

    public NetWorthPoint {
        Objects.requireNonNull(month, "month");
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(liquid, "liquid");
        Objects.requireNonNull(debts, "debts");
        Objects.requireNonNull(netWorth, "netWorth");
    }
}
