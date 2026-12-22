package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import io.github.gerarc.arqueo.domain.importing.model.ReadAgain;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.importing.model.*;
import io.github.gerarc.arqueo.domain.importing.model.AlreadyImported;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.Failed;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.Unsupported;
import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

/** Translated names of the domain enumerations, each with an exhaustive switch so a new value cannot be missed. */
public final class EnumLabels {

    private final Messages messages;

    public EnumLabels(Messages messages) {
        this.messages = messages;
    }

    public String language(SupportedLanguage language) {
        return switch (language) {
            case ENGLISH -> messages.get("settings.language.option.en");
            case SPANISH -> messages.get("settings.language.option.es");
        };
    }

    public String reconciliation(ReconciliationStatus status) {
        return switch (status) {
            case RECONCILED -> messages.get("reconciliation.status.reconciled");
            case NOT_RECONCILED -> messages.get("reconciliation.status.notReconciled");
            case UNVERIFIABLE -> messages.get("reconciliation.status.unverifiable");
        };
    }

    public String transactionType(TransactionType type) {
        return switch (type) {
            case PURCHASE -> messages.get("movement.type.purchase");
            case CASH_WITHDRAWAL -> messages.get("movement.type.cashWithdrawal");
            case CARD_PAYMENT -> messages.get("movement.type.cardPayment");
            case INTERNAL_TRANSFER -> messages.get("movement.type.internalTransfer");
            case THIRD_PARTY_TRANSFER -> messages.get("movement.type.thirdPartyTransfer");
            case PAYROLL_INCOME -> messages.get("movement.type.payrollIncome");
            case OTHER_INCOME -> messages.get("movement.type.otherIncome");
            case INTEREST -> messages.get("movement.type.interest");
            case WITHHOLDING_TAX -> messages.get("movement.type.withholdingTax");
            case FINANCIAL_TRANSACTION_TAX -> messages.get("movement.type.financialTransactionTax");
            case MANAGEMENT_FEE -> messages.get("movement.type.managementFee");
            case COMMISSION -> messages.get("movement.type.commission");
            case CARD_INTEREST -> messages.get("movement.type.cardInterest");
            case CARD_REFUND -> messages.get("movement.type.cardRefund");
            case FUND_DEPOSIT -> messages.get("movement.type.fundDeposit");
            case FUND_WITHDRAWAL -> messages.get("movement.type.fundWithdrawal");
            case UNCLASSIFIED -> messages.get("movement.type.unclassified");
        };
    }

    public String documentStatus(DocumentStatus status) {
        return switch (status) {
            case IMPORTED -> messages.get("document.status.imported");
            case FAILED -> messages.get("document.status.failed");
            case UNSUPPORTED -> messages.get("document.status.unsupported");
        };
    }

    public String accountKind(AccountKind kind) {
        return switch (kind) {
            case SAVINGS -> messages.get("account.kind.savings");
            case CREDIT_CARD -> messages.get("account.kind.creditCard");
            case INVESTMENT_FUND -> messages.get("account.kind.investmentFund");
            case BROKERAGE -> messages.get("account.kind.brokerage");
        };
    }

    /** A two-letter abbreviation of the kind, for the avatar of an account row. */
    public String accountKindShort(AccountKind kind) {
        return switch (kind) {
            case SAVINGS -> messages.get("account.kind.short.savings");
            case CREDIT_CARD -> messages.get("account.kind.short.creditCard");
            case INVESTMENT_FUND -> messages.get("account.kind.short.investmentFund");
            case BROKERAGE -> messages.get("account.kind.short.brokerage");
        };
    }

    public String direction(MovementDirection direction) {
        return switch (direction) {
            case ALL -> messages.get("movements.direction.all");
            case INFLOWS -> messages.get("movements.direction.inflows");
            case OUTFLOWS -> messages.get("movements.direction.outflows");
        };
    }

    public String importStatus(FileImportResult result) {
        return switch (result) {
            case Imported imported -> messages.get("import.status.imported");
            case AlreadyImported already -> messages.get("import.status.alreadyImported");
            case ReadAgain again -> messages.get("import.status.readAgain");
            case Failed failed -> messages.get("import.status.failed");
            case Unsupported unsupported -> messages.get("import.status.unsupported");
        };
    }

    /** The institution name when it has a translation, its code otherwise. */
    public String institution(String code) {
        return messages.find("institution." + code).orElse(code);
    }

    /** {@code Bancolombia Savings account ****1234}, the way an account is named in lists. */
    public String account(Account account) {
        return messages.get("nav.account", institution(account.institution().code()),
                accountKind(account.kind()), account.last4());
    }
}
