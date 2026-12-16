-- Price paid for one unit of a share, as the brokerage prints it. Null for positions that have none and for the
-- positions stored before this column existed; an amount in the currency of the row, like unit_price.

ALTER TABLE portfolio_position ADD COLUMN cost_price TEXT;
