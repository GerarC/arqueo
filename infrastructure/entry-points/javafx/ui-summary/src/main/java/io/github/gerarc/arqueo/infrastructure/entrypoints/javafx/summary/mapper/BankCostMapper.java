package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.mapper;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.analytics.model.BankCostRow;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.BankCostVm;

import java.util.Optional;
import java.util.function.Function;

/** Text of the charges and yields table; a figure nobody printed shows as a dash, never as zero. */
public final class BankCostMapper {

    private final DisplayFormats formats;
    private final Function<Account, String> accountName;

    public BankCostMapper(DisplayFormats formats, Function<Account, String> accountName) {
        this.formats = formats;
        this.accountName = accountName;
    }

    public BankCostVm map(BankCostRow row) {
        return new BankCostVm(String.valueOf(row.year()), accountName.apply(row.account()),
                money(row.interestEarned()), money(row.investmentReturn()), money(row.interestCharged()),
                money(row.fees()), money(row.taxes()));
    }

    private String money(Optional<Money> money) {
        return money.map(formats::money).orElse("—");
    }
}
