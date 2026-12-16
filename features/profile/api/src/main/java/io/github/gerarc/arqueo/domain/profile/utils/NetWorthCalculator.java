package io.github.gerarc.arqueo.domain.profile.utils;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.profile.model.NetWorthPoint;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Rebuilds the position at the end of every month of a range from the closing balances of the statements: for each
 * account, the latest statement that ends on or before the month end (the last month is cut at the end of the
 * range). A positive balance is an asset, a negative one a debt; a credit balance on a card is ignored. Months
 * before the first balance have no point. Pure.
 */
public final class NetWorthCalculator {

    private NetWorthCalculator() {
    }

    public static List<NetWorthPoint> calculate(SummaryQuery query, List<StatementOverview> overviews) {
        Currency currency = query.currency();
        Map<UUID, List<StatementOverview>> byAccount = getAccountsFromOverview(query, overviews, currency);
        List<NetWorthPoint> points = new ArrayList<>();
        // The domain has no open ends, so "everything" starts in 1900: no month before the first closing balance has a
        // point, so the walk starts there.
        Optional<LocalDate> firstBalance = byAccount.values().stream().flatMap(List::stream)
                .map(statement -> statement.period().to()).min(Comparator.naturalOrder());
        if (firstBalance.isEmpty()) {
            return points;
        }
        LocalDate from = query.range().from().isAfter(firstBalance.get()) ? query.range().from() : firstBalance.get();
        for (YearMonth month = YearMonth.from(from); !month.isAfter(YearMonth.from(query.range().to())); month = month.plusMonths(1)) {
            LocalDate cutoff = month.atEndOfMonth().isAfter(query.range().to()) ? query.range().to()
                    : month.atEndOfMonth();
            pointAt(month, cutoff, byAccount, currency).ifPresent(points::add);
        }
        return points;
    }

    /** The position at the cutoff, or empty when no account has a balance yet. */
    private static Optional<NetWorthPoint> pointAt(YearMonth month, LocalDate cutoff,
            Map<UUID, List<StatementOverview>> byAccount, Currency currency) {
        List<StatementOverview> latest = byAccount.values().stream()
                .map(statements -> latestUntil(statements, cutoff))
                .flatMap(Optional::stream)
                .toList();
        if (latest.isEmpty()) {
            return Optional.empty();
        }
        Money assets = sumOf(latest, currency, NetWorthCalculator::isAsset);
        Money liquid = sumOf(latest, currency, s -> isAsset(s) && s.account().kind() == AccountKind.SAVINGS);
        Money debts = sumOf(latest, currency, NetWorthCalculator::isDebt);
        return Optional.of(new NetWorthPoint(month, assets, liquid, debts, assets.minus(debts)));
    }

    /** A negative closing balance is a debt, whatever the account. */
    private static boolean isDebt(StatementOverview statement) {
        return statement.closingBalance().money().amount().signum() < 0;
    }

    /** A balance that is not negative is an asset, except on a credit card (a credit balance is ignored). */
    private static boolean isAsset(StatementOverview statement) {
        return !isDebt(statement) && statement.account().kind() != AccountKind.CREDIT_CARD;
    }

    private static Money sumOf(List<StatementOverview> statements, Currency currency,
            Predicate<StatementOverview> filter) {
        BigDecimal total = BigDecimal.ZERO;
        for (StatementOverview statement : statements) {
            if (filter.test(statement)) {
                total = total.add(statement.closingBalance().money().amount().abs());
            }
        }
        return new Money(total, currency);
    }

    private static Map<UUID, List<StatementOverview>> getAccountsFromOverview(SummaryQuery query, List<StatementOverview> overviews, Currency currency) {
        return overviews.stream()
                .filter(s -> s.currency().equals(currency) && query.includes(s.accountId()))
                .collect(Collectors.groupingBy(StatementOverview::accountId));
    }

    private static Optional<StatementOverview> latestUntil(List<StatementOverview> statements, LocalDate cutoff) {
        return statements.stream().filter(s -> !s.period().to().isAfter(cutoff))
                .max(Comparator.comparing((StatementOverview s) -> s.period().to()));
    }
}
