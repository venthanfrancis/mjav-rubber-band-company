ALTER TABLE users
  ADD COLUMN account_status VARCHAR(255) NOT NULL DEFAULT 'APPROVED';

UPDATE users
SET account_status = 'APPROVED'
WHERE account_status IS NULL OR account_status = '';
