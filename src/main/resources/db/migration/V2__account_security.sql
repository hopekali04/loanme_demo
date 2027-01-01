ALTER TABLE users
    ADD COLUMN phone_number          VARCHAR(20),
    ADD COLUMN status                VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN failed_login_attempts INTEGER     NOT NULL DEFAULT 0,
    ADD COLUMN locked_until          TIMESTAMPTZ,
    ADD COLUMN last_login_at         TIMESTAMPTZ,
    -- Raised when the password changes or the account is disabled, so older sessions stop working.
    ADD COLUMN token_version         INTEGER     NOT NULL DEFAULT 0,
    ADD CONSTRAINT chk_user_status CHECK (status IN ('ACTIVE', 'DISABLED'));
