-- A Bancolombia savings statement printed the closing date of the previous one as its start, so consecutive
-- statements shared that day and the overlap check warned about it. The period now starts on the first day with
-- movements. Only a start that is the last day of a month is moved; the migration is idempotent.
UPDATE statement
SET period_from = date(period_from, '+1 day'),
    updated_at = strftime('%Y-%m-%dT%H:%M:%SZ', 'now'),
    version = version + 1
WHERE parser_id = 'bancolombia-savings'
  AND strftime('%d', date(period_from, '+1 day')) = '01';

-- The warnings that came from that shared day are stale now: a single-day window on those statements.
UPDATE document_issue
SET deleted_at = strftime('%Y-%m-%dT%H:%M:%SZ', 'now'),
    updated_at = strftime('%Y-%m-%dT%H:%M:%SZ', 'now'),
    version = version + 1
WHERE code = 'OVERLAP_MISMATCH'
  AND deleted_at IS NULL
  AND document_id IN (SELECT document_id FROM statement WHERE parser_id = 'bancolombia-savings')
  AND id IN (SELECT f.issue_id FROM document_issue_param f
             JOIN document_issue_param t ON t.issue_id = f.issue_id AND t.key = 'to'
             WHERE f.key = 'from' AND f.value = t.value);
