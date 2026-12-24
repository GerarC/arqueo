-- ADR 0032: stored figures take the common vocabulary. Figures read only to check a statement keep their names.
-- Name: KIND or KIND:detail. Charges and taxes turn negative (the user's side); zero stays as it is.

UPDATE statement_figure SET name = 'INTEREST_EARNED' WHERE name = 'INTEREST_PAID';
UPDATE statement_figure SET name = 'INVESTMENT_RETURN' WHERE name = 'FUND_NET_YIELD';
UPDATE statement_figure SET name = 'CREDIT_LIMIT' WHERE name = 'CARD_CREDIT_LIMIT';
UPDATE statement_figure SET name = 'CREDIT_AVAILABLE' WHERE name = 'CARD_AVAILABLE_CREDIT';
UPDATE statement_figure SET name = 'MINIMUM_PAYMENT' WHERE name = 'CARD_MINIMUM_PAYMENT';
UPDATE statement_figure SET name = 'TOTAL_PAYMENT' WHERE name = 'CARD_TOTAL_PAYMENT';

UPDATE statement_figure SET
    amount = CASE
        WHEN amount LIKE '-%' THEN substr(amount, 2)
        WHEN trim(amount, '0.') = '' THEN amount
        ELSE '-' || amount
    END,
    name = CASE name
        WHEN 'WITHHOLDING_TAX' THEN 'TAX:withholding'
        WHEN 'FUND_WITHHOLDING' THEN 'TAX:withholding'
        WHEN 'FINANCIAL_TRANSACTION_TAX' THEN 'TAX:financial-transaction'
        WHEN 'WITHDRAWAL_COSTS' THEN 'FEE_CHARGED:withdrawal'
        WHEN 'CARD_CURRENT_INTEREST' THEN 'INTEREST_CHARGED:current'
        WHEN 'CARD_LATE_INTEREST' THEN 'INTEREST_CHARGED:late'
        WHEN 'CARD_INTEREST' THEN 'INTEREST_CHARGED'
        WHEN 'CARD_OTHER_CHARGES' THEN 'FEE_CHARGED:other'
        WHEN 'CARD_CASH_ADVANCE_FEES' THEN 'FEE_CHARGED:cash-advance'
        WHEN 'CARD_SERVICE_FEES' THEN 'FEE_CHARGED:service'
        WHEN 'CARD_CURRENCY_CONVERSION_CHARGES' THEN 'FEE_CHARGED:currency-conversion'
        WHEN 'CARD_MANAGEMENT_FEE' THEN 'FEE_CHARGED:management'
    END
WHERE name IN ('WITHHOLDING_TAX', 'FUND_WITHHOLDING', 'FINANCIAL_TRANSACTION_TAX', 'WITHDRAWAL_COSTS',
    'CARD_CURRENT_INTEREST', 'CARD_LATE_INTEREST', 'CARD_INTEREST', 'CARD_OTHER_CHARGES', 'CARD_CASH_ADVANCE_FEES',
    'CARD_SERVICE_FEES', 'CARD_CURRENCY_CONVERSION_CHARGES', 'CARD_MANAGEMENT_FEE');
