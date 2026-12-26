-- Email, phone and employee code are unique inside one company.
CREATE TABLE employee (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    tenant_id     BIGINT       NOT NULL,
    employee_code VARCHAR(10)  NOT NULL,
    first_name    VARCHAR(50)  NOT NULL,
    last_name     VARCHAR(50)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    phone         VARCHAR(10)  NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    joined_on     DATE         NOT NULL,
    department_id BIGINT       NOT NULL,
    manager_id    BIGINT       NULL,
    created_at    DATETIME(6)  NOT NULL,
    updated_at    DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_employee_tenant_code  UNIQUE (tenant_id, employee_code),
    CONSTRAINT uk_employee_tenant_email UNIQUE (tenant_id, email),
    CONSTRAINT uk_employee_tenant_phone UNIQUE (tenant_id, phone),
    CONSTRAINT fk_employee_tenant     FOREIGN KEY (tenant_id)     REFERENCES tenant (id),
    CONSTRAINT fk_employee_department FOREIGN KEY (department_id) REFERENCES department (id),
    CONSTRAINT fk_employee_manager    FOREIGN KEY (manager_id)    REFERENCES employee (id)
);
