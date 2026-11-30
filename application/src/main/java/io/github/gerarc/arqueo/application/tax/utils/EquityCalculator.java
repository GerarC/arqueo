package io.github.gerarc.arqueo.application.tax.utils;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.tax.model.EquityLine;
import io.github.gerarc.arqueo.domain.tax.model.EquityReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntryBlock;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Builds the gross equity and the debts at 31 December from the balances of the statements plus the manual
 * entries. A positive balance is an asset; a negative one is a debt (a credit card shows its debt as a negative
 * balance). Pure.
 */
public final class EquityCalculator {

    private EquityCalculator() {
    }

    public static EquityReport calculate(int year, List<StatementOverview> overviews, List<TaxEntry> entries,
            TaxParameters parameters) {
        LocalDate end = LocalDate.of(year, 12, 31);
        List<TaxWarning> warnings = new ArrayList<>();
        List<EquityLine> assets = new ArrayList<>();
        List<EquityLine> debts = new ArrayList<>();
        Set<String> missingTrm = new LinkedHashSet<>();

        List<LedgerBalance> balances = YearEndBalances.at(year, overviews);
        if (balances.isEmpty() && entries.isEmpty()) {
            warnings.add(TaxWarning.of("tax.equity.noData", "year", Integer.toString(year)));
        }
        for (LedgerBalance ledger : balances) {
            if (countsInEquity(ledger)) {
                addLedger(ledger, parameters, assets, debts, warnings);
            }
        }
        for (TaxEntry entry : entries) {
            EquityLine line = new EquityLine(Optional.empty(), Optional.of(entry.id()), entry.concept(), end,
                    entry.amount(), Pesos.of(entry.amount(), parameters));
            (entry.block() == TaxEntryBlock.DEBT ? debts : assets).add(line);
        }
        BigDecimal gross = total(assets, missingTrm);
        BigDecimal owed = total(debts, missingTrm);
        for (String currency : missingTrm) {
            warnings.add(TaxWarning.of("tax.trm.missing", "currency", currency, "year", Integer.toString(year)));
        }
        return new EquityReport(year, assets, debts, gross, owed, gross.subtract(owed), warnings);
    }

    /** A zero balance has nothing to show, and a credit balance on a card is ignored. */
    private static boolean countsInEquity(LedgerBalance ledger) {
        int sign = ledger.balance().amount().signum();
        return sign != 0 && !(sign > 0 && ledger.account().kind() == AccountKind.CREDIT_CARD);
    }

    /** Adds the ledger as an asset or a debt, with a warning when it is not at year end or does not reconcile. */
    private static void addLedger(LedgerBalance ledger, TaxParameters parameters, List<EquityLine> assets,
            List<EquityLine> debts, List<TaxWarning> warnings) {
        Money balance = ledger.balance();
        boolean debt = balance.amount().signum() < 0;
        Money shown = new Money(balance.amount().abs(), balance.currency());
        EquityLine line = new EquityLine(Optional.of(ledger.accountId()), Optional.empty(), label(ledger.account()),
                ledger.asOf(), shown, Pesos.of(shown, parameters));
        (debt ? debts : assets).add(line);
        if (!ledger.exact()) {
            warnings.add(TaxWarning.of("tax.equity.notAtYearEnd", "account", label(ledger.account()), "asOf",
                    ledger.asOf().toString(), "id", ledger.accountId().toString()));
        }
        if (!ledger.reconciled()) {
            warnings.add(TaxWarning.of("tax.equity.notReconciled", "account", label(ledger.account()), "id",
                    ledger.accountId().toString()));
        }
    }

    private static BigDecimal total(List<EquityLine> lines, Set<String> missingTrm) {
        BigDecimal sum = BigDecimal.ZERO;
        for (EquityLine line : lines) {
            Optional<BigDecimal> pesos = line.pesos();
            if (pesos.isPresent()) {
                sum = sum.add(pesos.get());
            } else {
                missingTrm.add(line.original().currency().getCurrencyCode());
            }
        }
        return sum;
    }

    /** A neutral label the screens can show: institution, kind and the last digits. */
    static String label(Account account) {
        return account.institution().code() + " " + account.kind().name() + " " + account.last4();
    }
}
