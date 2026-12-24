package io.github.gerarc.arqueo.application.analytics.utils.constants;

import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;

import java.util.List;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.ENTITY_SUMMARY;

public class SummaryEntitySourceConstants {
    public static final String CURRENCY = "currency";
    public static final String MONTH = "month";
    public static final String INCOME = "income";
    public static final String EXPENSE = "expense";
    public static final String NET = "net";
    public static final String SUMMARY = "summary";
    public static final String COVERAGE = "coverage";

    public static final EntityDescriptor DESCRIPTOR = new EntityDescriptor(ENTITY_SUMMARY, List.of(
            FieldDescriptor.of(MONTH, FieldType.DATE),
            FieldDescriptor.of(CURRENCY, FieldType.TEXT),
            FieldDescriptor.amount(INCOME, CURRENCY),
            FieldDescriptor.amount(EXPENSE, CURRENCY),
            FieldDescriptor.amount(NET, CURRENCY)));
}
