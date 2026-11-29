package io.github.gerarc.arqueo.application.profile.utils;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.profile.model.NetWorthPoint;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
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
        Money zero = Money.zero(currency);
        var byAccount = overviews.stream()
                .filter(s -> s.currency().equals(currency) && query.includes(s.accountId()))
                .collect(Collectors.groupingBy(StatementOverview::accountId));
        List<NetWorthPoint> points = new ArrayList<>();
        for (YearMonth month = YearMonth.from(query.range().from()); !month.isAfter(YearMonth.from(query.range().to()));
                month = month.plusMonths(1)) {
            LocalDate cutoff = month.atEndOfMonth().isAfter(query.range().to()) ? query.range().to()
                    : month.atEndOfMonth();
            Money assets = zero;
            Money liquid = zero;
            Money debts = zero;
            boolean any = false;
            for (List<StatementOverview> statements : byAccount.values()) {
                Optional<StatementOverview> last = latestUntil(statements, cutoff);
                if (last.isEmpty()) {
                    continue;
                }
                any = true;
                BigDecimal balance = last.get().closingBalance().money().amount();
                AccountKind kind = last.get().account().kind();
                if (balance.signum() < 0) {
                    debts = debts.plus(new Money(balance.abs(), currency));
                } else if (kind != AccountKind.CREDIT_CARD) {
                    assets = assets.plus(new Money(balance, currency));
                    if (kind == AccountKind.SAVINGS) {
                        liquid = liquid.plus(new Money(balance, currency));
                    }
                }
            }
            if (any) {
                points.add(new NetWorthPoint(month, assets, liquid, debts, assets.minus(debts)));
            }
        }
        return points;
    }

    private static Optional<StatementOverview> latestUntil(List<StatementOverview> statements, LocalDate cutoff) {
        return statements.stream().filter(s -> !s.period().to().isAfter(cutoff))
                .max(Comparator.comparing((StatementOverview s) -> s.period().to()));
    }
}
