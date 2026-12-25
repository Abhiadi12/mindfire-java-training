-- Sample data, dev only. Greenleaf is made up; it is here to prove that companies stay separate.
INSERT INTO tenant (id, code, name, created_at) VALUES
    (1, 'MINDFIRE', 'Mindfire', UTC_TIMESTAMP(6)),
    (2, 'GREENLEAF', 'Greenleaf', UTC_TIMESTAMP(6));

INSERT INTO department (tenant_id, name, created_at, updated_at) VALUES
    (1, 'Engineering', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (1, 'Human Resources', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (1, 'Finance', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (2, 'Engineering', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (2, 'Sales', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));
