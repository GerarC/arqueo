-- Optional amount and day-of-month conditions of a classification rule (all null = no condition).
-- Amounts are stored as text like every money value; they compare with the absolute amount of a movement.
ALTER TABLE classification_rule ADD COLUMN min_amount TEXT;
ALTER TABLE classification_rule ADD COLUMN max_amount TEXT;
ALTER TABLE classification_rule ADD COLUMN day_of_month INTEGER CHECK (day_of_month IS NULL OR (day_of_month BETWEEN 1 AND 31));
