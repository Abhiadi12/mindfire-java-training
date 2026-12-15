-- Smart Banking schema tables only: bank, customer, account.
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
