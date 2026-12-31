package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.PaymentVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;

import java.util.Currency;
import java.util.List;
import java.util.function.Consumer;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.utils.constants.RecurringControllerConstants.TABLE_HEIGHT;

/** The movements that come back, one row each, with how often and how much. */
public final class PaymentsTable {

    private final Messages messages;
    private final MoneyFormat money;

    public PaymentsTable(Messages messages, MoneyFormat money) {
        this.messages = messages;
        this.money = money;
    }

    public DataTable<PaymentVm> build(List<PaymentVm> payments, Currency currency, Consumer<PaymentVm> onChosen) {
        DataTable<PaymentVm> table = new DataTable<PaymentVm>()
                .column(messages.get("recurring.column.description"), PaymentVm::description)
                .column(messages.get("recurring.column.category"), PaymentVm::categoryText, ColumnOption.PHONE_HIDDEN)
                .formattedColumn(messages.get("recurring.column.times"), PaymentVm::occurrences, String::valueOf,
                        ColumnOption.RIGHT)
                .column(messages.get("recurring.column.first"), PaymentVm::firstText, ColumnOption.SECONDARY)
                .column(messages.get("recurring.column.last"), PaymentVm::lastText)
                .amountColumn(messages.get("recurring.column.average"), PaymentVm::average,
                        number -> money.format(number, currency))
                .column(messages.get("recurring.column.cadence"), PaymentVm::cadenceText)
                .placeholder(messages.get("recurring.empty"), null);
        table.setItems(payments);
        table.selectedProperty().addListener((observable, previous, chosen) -> {
            if (chosen != null) {
                onChosen.accept(chosen);
            }
        });
        table.setPrefHeight(TABLE_HEIGHT);
        return table;
    }
}
