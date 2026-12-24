-- ADR 0032: which revision of its parser read each document, and when it was read again.

ALTER TABLE document ADD COLUMN parser_revision INTEGER NOT NULL DEFAULT 1;
ALTER TABLE document ADD COLUMN read_again_at TEXT;
ALTER TABLE document ADD COLUMN read_again_count INTEGER NOT NULL DEFAULT 0;
