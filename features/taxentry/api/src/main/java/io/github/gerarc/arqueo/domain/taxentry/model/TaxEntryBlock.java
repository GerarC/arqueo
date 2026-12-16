package io.github.gerarc.arqueo.domain.taxentry.model;

/**
 * The part of the declaration a manual entry belongs to. Amounts are in pesos unless the currency says otherwise
 * (foreign amounts use the TRM of 31 December). A DEPENDENT entry stands for one dependent: its amount is zero
 * and its concept names the relationship, never a person.
 */
public enum TaxEntryBlock {
    ASSET,
    DEBT,
    /** Gross labor income of the year (form 220 box 52, or the sum of the boxes the user counts). */
    LABOR_INCOME,
    /** Mandatory health contributions of the employee (form 220 box 53). */
    MANDATORY_HEALTH,
    /** Mandatory pension contributions of the employee (form 220 box 54). */
    MANDATORY_PENSION,
    /** Voluntary pension and AFC contributions (form 220 boxes 55 to 58). */
    VOLUNTARY_PENSION_AFC,
    /** Withholding on labor income (form 220 box 60). */
    LABOR_WITHHOLDING,
    /** Capital income that no statement shows (rentals, interest of other banks). */
    CAPITAL_INCOME,
    /** Withholding on that capital income. */
    CAPITAL_WITHHOLDING,
    DIVIDEND_INCOME,
    DIVIDEND_WITHHOLDING,
    OCCASIONAL_GAIN,
    DEPENDENT,
    HOUSING_INTEREST,
    PREPAID_HEALTH,
    ICETEX_INTEREST,
    /** The 1 % deduction of purchases with electronic invoice: the deduction itself, already computed. */
    ONE_PERCENT_PURCHASES
}
