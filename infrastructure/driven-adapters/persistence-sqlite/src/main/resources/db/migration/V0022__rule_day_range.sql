-- The day condition of a rule may be a range: day_of_month is its first day (or the only one).
ALTER TABLE classification_rule ADD COLUMN last_day_of_month INTEGER CHECK (last_day_of_month IS NULL OR (last_day_of_month BETWEEN 1 AND 31));
