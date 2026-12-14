-- Seed data. INSERT IGNORE skips the row if the bank code already exists,
-- so this runs safely on every restart.

INSERT IGNORE INTO bank (name, code) VALUES ('Mindfire Bank', 'MFB');
