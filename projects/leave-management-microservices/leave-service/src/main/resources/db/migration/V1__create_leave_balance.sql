-- One row per employee, leave type and year.
-- tenant_id and employee_id have no foreign key: those tables are in employee_db.
CREATE TABLE leave_balance (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    tenant_id   BIGINT      NOT NULL,
    employee_id BIGINT      NOT NULL,
    leave_type  VARCHAR(20) NOT NULL,
    leave_year  INT         NOT NULL,
    allocated   INT         NOT NULL,
    used        INT         NOT NULL DEFAULT 0,
    created_at  DATETIME(6) NOT NULL,
    updated_at  DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_leave_balance UNIQUE (employee_id, leave_type, leave_year),
    CONSTRAINT ck_leave_balance_used CHECK (used >= 0 AND used <= allocated)
);
