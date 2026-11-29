package io.github.gerarc.arqueo.domain.tax.model;

/**
 * The numeric values a taxable year's parameters file can hold (ADR 0009). Amounts are in UVT unless the name
 * says percent. Nothing here carries a value: values live in the per-year file, never in code.
 */
public enum TaxParameterKey {
    UVT,
    PATRIMONIO_THRESHOLD_UVT,
    INCOME_THRESHOLD_UVT,
    CARD_THRESHOLD_UVT,
    PURCHASES_THRESHOLD_UVT,
    DEPOSITS_THRESHOLD_UVT,
    EXEMPT_LABOR_PERCENT,
    EXEMPT_LABOR_CAP_UVT,
    GLOBAL_CAP_PERCENT,
    GLOBAL_CAP_UVT,
    DEPENDENT_387_PERCENT,
    DEPENDENT_387_MONTHLY_UVT,
    DEPENDENT_EXTRA_UVT,
    DEPENDENT_EXTRA_MAX,
    PURCHASES_ONE_PERCENT_CAP_UVT,
    HOUSING_INTEREST_ANNUAL_UVT,
    ICETEX_INTEREST_UVT,
    VOLUNTARY_PENSION_PERCENT,
    VOLUNTARY_PENSION_CAP_UVT,
    GMF_DEDUCTIBLE_PERCENT,
    PREPAID_HEALTH_MONTHLY_UVT,
    DIVIDEND_THRESHOLD_UVT,
    DIVIDEND_WITHHOLDING_PERCENT,
    DIVIDEND_DISCOUNT_PERCENT,
    OCCASIONAL_GAINS_PERCENT,
    FOREIGN_ASSETS_THRESHOLD_UVT,
    INFLATIONARY_COMPONENT_PERCENT,
    SAVINGS_WITHHOLDING_PERCENT;

    /** Name used in the parameters file: lowercase with dots, e.g. {@code patrimonio.threshold.uvt}. */
    public String propertyName() {
        return name().toLowerCase(java.util.Locale.ROOT).replace('_', '.');
    }
}
