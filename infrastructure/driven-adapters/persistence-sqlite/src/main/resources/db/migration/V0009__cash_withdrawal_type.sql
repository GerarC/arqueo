-- The predefined ATM rule set the category "cash" but no type, so cash withdrawals stayed "unclassified". It now sets the
-- new type "cash withdrawal". Only the predefined rule that still has no type is touched.

UPDATE classification_rule
SET transaction_type = 'CASH_WITHDRAWAL', updated_at = strftime('%Y-%m-%dT%H:%M:%fZ', 'now'), version = version + 1
WHERE builtin = 1
  AND deleted_at IS NULL
  AND match_mode = 'PREFIX'
  AND sign = 'OUT'
  AND transaction_type IS NULL
  AND pattern = 'RETIRO CAJERO ATM';
