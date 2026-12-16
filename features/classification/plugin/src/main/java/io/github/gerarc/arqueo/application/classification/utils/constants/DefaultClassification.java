package io.github.gerarc.arqueo.application.classification.utils.constants;

import io.github.gerarc.arqueo.domain.classification.model.*;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.CategoryKind;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The categories and rules inserted once as editable defaults. The rules are generic bank texts only (what a bank
 * prints for interest, taxes, fees, payroll and transfers) and a few generic keywords; no merchant and no person is
 * ever listed here, the user adds those. The patterns are the texts the banks print (literals of the source
 * documents) and are compared after normalisation, so spaces and accents do not matter.
 */
public final class DefaultClassification {

    private static final String SALARY = "salary";
    private static final String INTEREST = "interest";
    private static final String TRANSFERS_IN = "transfers_in";
    private static final String TRANSFERS_OUT = "transfers_out";
    private static final String TAXES = "taxes";
    private static final String BANK_FEES = "bank_fees";
    private static final String CASH = "cash";
    private static final String PARKING = "parking";
    private static final String FUEL = "fuel";
    private static final String UTILITIES = "utilities";
    private static final String TELECOM = "telecom";
    private static final String SUBSCRIPTIONS = "subscriptions";

    private DefaultClassification() {
    }

    /** The predefined categories with their translation keys, in display order. */
    public static List<Category> categories() {
        List<Category> list = new ArrayList<>();
        add(list, SALARY, CategoryKind.INCOME);
        add(list, INTEREST, CategoryKind.INCOME);
        add(list, TRANSFERS_IN, CategoryKind.NEUTRAL);
        add(list, TRANSFERS_OUT, CategoryKind.NEUTRAL);
        add(list, "groceries", CategoryKind.EXPENSE);
        add(list, "dining", CategoryKind.EXPENSE);
        add(list, "transport", CategoryKind.EXPENSE);
        add(list, FUEL, CategoryKind.EXPENSE);
        add(list, PARKING, CategoryKind.EXPENSE);
        add(list, UTILITIES, CategoryKind.EXPENSE);
        add(list, TELECOM, CategoryKind.EXPENSE);
        add(list, SUBSCRIPTIONS, CategoryKind.EXPENSE);
        add(list, "shopping", CategoryKind.EXPENSE);
        add(list, "health", CategoryKind.EXPENSE);
        add(list, "education", CategoryKind.EXPENSE);
        add(list, "entertainment", CategoryKind.EXPENSE);
        add(list, TAXES, CategoryKind.EXPENSE);
        add(list, BANK_FEES, CategoryKind.EXPENSE);
        add(list, CASH, CategoryKind.NEUTRAL);
        add(list, "savings_investment", CategoryKind.NEUTRAL);
        add(list, "other", CategoryKind.NEUTRAL);
        return List.copyOf(list);
    }

    /** The predefined rules, in the order they are tried (priority 1, 2, 3...). */
    public static List<ClassificationRule> rules() {
        List<ClassificationRule> list = new ArrayList<>();
        // Interest (savings account of Bancolombia, Nu).
        rule(list, "ABONO INTERESES AHORROS", MatchMode.PREFIX, RuleSign.IN, TransactionType.INTEREST, INTEREST);
        rule(list, "AJUSTE INTERES AHORROS", MatchMode.PREFIX, RuleSign.ANY, TransactionType.INTEREST, INTEREST);
        rule(list, "RENDIMIENTO TOTAL", MatchMode.PREFIX, RuleSign.ANY, TransactionType.INTEREST, INTEREST);
        // Taxes and fees.
        rule(list, "IMPUESTO DEL 4X1000", MatchMode.PREFIX, RuleSign.OUT, TransactionType.FINANCIAL_TRANSACTION_TAX,
                TAXES);
        rule(list, "CMANEJO TARJ DEB", MatchMode.PREFIX, RuleSign.OUT, TransactionType.MANAGEMENT_FEE, BANK_FEES);
        rule(list, "MANEJO TARJETA DEB", MatchMode.PREFIX, RuleSign.OUT, TransactionType.MANAGEMENT_FEE, BANK_FEES);
        rule(list, "IVA COBRO TRANSF", MatchMode.PREFIX, RuleSign.OUT, TransactionType.COMMISSION, BANK_FEES);
        rule(list, "COBRO TRANSF QR", MatchMode.PREFIX, RuleSign.OUT, TransactionType.COMMISSION, BANK_FEES);
        // Payroll and payments of the card from the savings account.
        rule(list, "PAGO DE NOMI", MatchMode.PREFIX, RuleSign.IN, TransactionType.PAYROLL_INCOME, SALARY);
        rule(list, "PAGO SUC VIRT TC", MatchMode.PREFIX, RuleSign.OUT, TransactionType.CARD_PAYMENT, null);
        // Transfers to and from third parties.
        rule(list, "TRANSF DE", MatchMode.PREFIX, RuleSign.IN, TransactionType.THIRD_PARTY_TRANSFER, TRANSFERS_IN);
        rule(list, "TRANSF A", MatchMode.PREFIX, RuleSign.OUT, TransactionType.THIRD_PARTY_TRANSFER, TRANSFERS_OUT);
        rule(list, "TRANSFERENCIA CTA SUC VIRTU", MatchMode.PREFIX, RuleSign.OUT,
                TransactionType.THIRD_PARTY_TRANSFER, TRANSFERS_OUT);
        rule(list, "TRANSF QR", MatchMode.PREFIX, RuleSign.OUT, TransactionType.THIRD_PARTY_TRANSFER, TRANSFERS_OUT);
        // Cash.
        rule(list, "RETIRO CAJERO ATM", MatchMode.PREFIX, RuleSign.OUT, TransactionType.CASH_WITHDRAWAL, CASH);
        // Generic keywords (no merchant names).
        rule(list, "PARQUEADERO", MatchMode.CONTAINS, RuleSign.OUT, TransactionType.PURCHASE, PARKING);
        rule(list, "ESTACIONAMIENTO", MatchMode.CONTAINS, RuleSign.OUT, TransactionType.PURCHASE, PARKING);
        rule(list, "ESTACION DE SERVICIO", MatchMode.CONTAINS, RuleSign.OUT, TransactionType.PURCHASE, FUEL);
        rule(list, "COMBUSTIBLE", MatchMode.CONTAINS, RuleSign.OUT, TransactionType.PURCHASE, FUEL);
        rule(list, "SUSCRIPCION", MatchMode.CONTAINS, RuleSign.OUT, TransactionType.PURCHASE, SUBSCRIPTIONS);
        rule(list, "SERVICIOS PUBLICOS", MatchMode.CONTAINS, RuleSign.OUT, TransactionType.PURCHASE, UTILITIES);
        rule(list, "TELECOMUNICACIONES", MatchMode.CONTAINS, RuleSign.OUT, TransactionType.PURCHASE, TELECOM);
        return List.copyOf(list);
    }

    /** The id of a predefined category: the same on every device. */
    public static UUID categoryId(String key) {
        return UUID.nameUUIDFromBytes(("category:" + key).getBytes(StandardCharsets.UTF_8));
    }

    private static void add(List<Category> list, String key, CategoryKind kind) {
        list.add(Category.predefined(categoryId(key), key, kind));
    }

    private static void rule(List<ClassificationRule> list, String pattern, MatchMode mode, RuleSign sign,
            TransactionType type, String categoryKey) {
        int priority = list.size() + 1;
        UUID id = UUID.nameUUIDFromBytes(("rule:" + priority).getBytes(StandardCharsets.UTF_8));
        list.add(new ClassificationRule(id, priority, true, true, mode, pattern, Optional.empty(), Optional.empty(),
                sign, Optional.ofNullable(type), Optional.ofNullable(categoryKey).map(DefaultClassification::categoryId)));
    }
}
