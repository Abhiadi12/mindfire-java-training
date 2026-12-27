-- manager_id and employee_name are copied from employee-service when the employee applies.
CREATE TABLE leave_request (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    tenant_id     BIGINT       NOT NULL,
    employee_id   BIGINT       NOT NULL,
    employee_name VARCHAR(201) NOT NULL,
    manager_id    BIGINT       NULL,
    leave_type    VARCHAR(20)  NOT NULL,
    start_date    DATE         NOT NULL,
    end_date      DATE         NOT NULL,
    days          INT          NOT NULL,
    reason        VARCHAR(255) NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    created_at    DATETIME(6)  NOT NULL,
    updated_at    DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_leave_request_dates CHECK (end_date >= start_date),
    CONSTRAINT ck_leave_request_days CHECK (days > 0)
);
