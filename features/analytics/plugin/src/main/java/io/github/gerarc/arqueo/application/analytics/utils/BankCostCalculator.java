package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.domain.analytics.model.BankCostRow;
import io.github.gerarc.arqueo.domain.analytics.model.ChargeKey;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.Statement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Currency;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static io.github.gerarc.arqueo.application.analytics.utils.constants.BankCostCalculatorConstants.MOVEMENT_CHARGES;

/**
 * Adds up, per year and account, the figures the statements print. A savings account also takes the charges that
 * only appear as movements (a management fee, the 4x1000), unless a statement of that year already prints that
 * same figure. Pure.
 */
public final class BankCostCalculator {

    private BankCostCalculator() {
    }

    /**
     * @param statements statements of one currency; the year of their figures is the year they end in
     * @param flows      movements of the same currency and dates
     */
    public static List<BankCostRow> calculate(List<Statement> statements, List<FlowRow> flows, Currency currency) {
        Map<UUID, Account> accounts = new LinkedHashMap<>();
        Map<ChargeKey, Money> totals = new LinkedHashMap<>();
        Set<ChargeKey> printed = new HashSet<>();
        for (Statement statement : statements) {
            UUID account = statement.account().id();
            accounts.put(account, statement.account());
            int year = statement.period().to().getYear();
            for (Fact fact : statement.facts()) {
                printed.add(new ChargeKey(year, account, fact.kind(), fact.detail()));
                totals.merge(new ChargeKey(year, account, fact.kind(), ""), fact.value().money(), Money::plus);
            }
        }
        for (FlowRow flow : flows) {
            Account account = accounts.get(flow.accountId());
            ChargeKey charge = MOVEMENT_CHARGES.get(flow.type());
            if (account == null || account.kind() != AccountKind.SAVINGS || charge == null) {
                continue;
            }
            int year = flow.date().getYear();
            if (!printed.contains(new ChargeKey(year, flow.accountId(), charge.kind(), charge.detail()))) {
                totals.merge(new ChargeKey(year, flow.accountId(), charge.kind(), ""), flow.amount(), Money::plus);
            }
        }
        return rows(accounts, totals, currency);
    }

    private static List<BankCostRow> rows(Map<UUID, Account> accounts, Map<ChargeKey, Money> totals,
            Currency currency) {
        List<BankCostRow> rows = new ArrayList<>();
        totals.keySet().stream().map(key -> Map.entry(key.year(), key.account())).distinct().forEach(entry -> {
            int year = entry.getKey();
            UUID account = entry.getValue();
            BankCostRow row = new BankCostRow(year, accounts.get(account), currency,
                    total(totals, year, account, FactKind.INTEREST_EARNED),
                    total(totals, year, account, FactKind.INVESTMENT_RETURN),
                    total(totals, year, account, FactKind.INTEREST_CHARGED),
                    total(totals, year, account, FactKind.FEE_CHARGED), total(totals, year, account, FactKind.TAX));
            if (row.interestEarned().isPresent() || row.investmentReturn().isPresent()
                    || row.interestCharged().isPresent() || row.fees().isPresent() || row.taxes().isPresent()) {
                rows.add(row);
            }
        });
        rows.sort(Comparator.comparingInt(BankCostRow::year).reversed()
                .thenComparing(row -> row.account().institution().code())
                .thenComparing(row -> row.account().kind())
                .thenComparing(row -> row.account().last4()));
        return List.copyOf(rows);
    }

    private static Optional<Money> total(Map<ChargeKey, Money> totals, int year, UUID account, FactKind kind) {
        return Optional.ofNullable(totals.get(new ChargeKey(year, account, kind, "")));
    }
}
