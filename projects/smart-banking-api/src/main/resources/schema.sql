-- Smart Banking schema: bank, customer, account, transaction_record, app_user, revoked_token.
-- IF NOT EXISTS keeps existing data safe when the app restarts.

-- The bank that owns every account. One row is seeded in data.sql.
CREATE TABLE IF NOT EXISTS bank (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    name       VARCHAR(100) NOT NULL,
    code       VARCHAR(10)  NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_bank_code UNIQUE (code)
);

-- A bank customer. Email is stored in lowercase by the service layer.
CREATE TABLE IF NOT EXISTS customer (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    full_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL,
    phone      VARCHAR(15)  NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_customer_email UNIQUE (email),
    CONSTRAINT uk_customer_phone UNIQUE (phone)
);

-- A customer's account. One account per customer, enforced by uk_account_customer.
-- account_type and status hold Java enum names.
-- account_number is built from the id, so it is set right after the insert, in the same transaction.
CREATE TABLE IF NOT EXISTS account (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    account_number VARCHAR(20)   NULL,
    customer_id    BIGINT        NOT NULL,
    bank_id        BIGINT        NOT NULL,
    account_type   VARCHAR(20)   NOT NULL,
    status         VARCHAR(20)   NOT NULL,
    balance        DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_account_number   UNIQUE (account_number),
    CONSTRAINT uk_account_customer UNIQUE (customer_id),
    CONSTRAINT fk_account_customer FOREIGN KEY (customer_id) REFERENCES customer (id),
    CONSTRAINT fk_account_bank     FOREIGN KEY (bank_id) REFERENCES bank (id),
    CONSTRAINT chk_account_type    CHECK (account_type IN ('SAVINGS', 'CURRENT')),
    CONSTRAINT chk_account_status  CHECK (status IN ('ACTIVE', 'CLOSED')),
    CONSTRAINT chk_account_balance CHECK (balance >= 0)
);

-- One money movement on one account. A transfer creates two rows that share reference_id.
-- FAILED rows record refused attempts; for them balance_after is the unchanged balance.
CREATE TABLE IF NOT EXISTS transaction_record (
    id                          BIGINT        NOT NULL AUTO_INCREMENT,
    account_id                  BIGINT        NOT NULL,
    type                        VARCHAR(20)   NOT NULL,
    status                      VARCHAR(20)   NOT NULL,
    amount                      DECIMAL(15,2) NOT NULL,
    balance_after               DECIMAL(15,2) NOT NULL,
    reference_id                CHAR(36)      NOT NULL,
    counterparty_account_number VARCHAR(20)   NULL,
    failure_reason              VARCHAR(255)  NULL,
    created_at                  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_txn_account_created (account_id, created_at),
    INDEX idx_txn_reference (reference_id),
    CONSTRAINT fk_txn_account FOREIGN KEY (account_id) REFERENCES account (id),
    CONSTRAINT chk_txn_type   CHECK (type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_IN', 'TRANSFER_OUT')),
    CONSTRAINT chk_txn_status CHECK (status IN ('SUCCESS', 'FAILED')),
    CONSTRAINT chk_txn_amount CHECK (amount > 0)
);

-- A login. username is the email in lowercase; only the BCrypt hash of the password is stored.
-- ADMIN users are bank staff with no customer; each CUSTOMER user belongs to exactly one customer.
CREATE TABLE IF NOT EXISTS app_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(150) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    customer_id   BIGINT       NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_app_user_username UNIQUE (username),
    CONSTRAINT uk_app_user_customer UNIQUE (customer_id),
    CONSTRAINT fk_app_user_customer FOREIGN KEY (customer_id) REFERENCES customer (id),
    CONSTRAINT chk_app_user_role    CHECK (role IN ('ADMIN', 'CUSTOMER')),
    CONSTRAINT chk_app_user_link    CHECK ((role = 'ADMIN' AND customer_id IS NULL)
                                        OR (role = 'CUSTOMER' AND customer_id IS NOT NULL))
);

-- Logged-out tokens. Only the token id (jti) is kept, never the token itself.
-- Rows are deleted once expires_at has passed, because the token is dead by then anyway.
CREATE TABLE IF NOT EXISTS revoked_token (
    jti        CHAR(36) NOT NULL,
    expires_at DATETIME NOT NULL,
    PRIMARY KEY (jti),
    INDEX idx_revoked_token_expires (expires_at)
);
