-- Made-up people, dev only. Managers come first, because the others point to them.
INSERT INTO employee (id, tenant_id, employee_code, first_name, last_name, email, phone, role, status,
                      joined_on, department_id, manager_id, created_at, updated_at) VALUES
    (1,  1, 'EMP0001', 'Priya',  'Nair',    'priya.nair@example.com',    '9000000001', 'MANAGER',  'ACTIVE',   '2019-04-01', 1, NULL, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (2,  1, 'EMP0002', 'Arjun',  'Rao',     'arjun.rao@example.com',     '9000000002', 'MANAGER',  'ACTIVE',   '2020-01-15', 2, NULL, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (3,  1, 'EMP0003', 'Meera',  'Iyer',    'meera.iyer@example.com',    '9000000003', 'MANAGER',  'ACTIVE',   '2020-07-20', 3, NULL, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (4,  1, 'EMP0004', 'Kabir',  'Das',     'kabir.das@example.com',     '9000000004', 'EMPLOYEE', 'ACTIVE',   '2021-02-08', 1, 1, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (5,  1, 'EMP0005', 'Sara',   'Khan',    'sara.khan@example.com',     '9000000005', 'EMPLOYEE', 'ACTIVE',   '2021-06-14', 1, 1, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (6,  1, 'EMP0006', 'Rohan',  'Mehta',   'rohan.mehta@example.com',   '9000000006', 'EMPLOYEE', 'ACTIVE',   '2022-03-01', 1, 1, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (7,  1, 'EMP0007', 'Anita',  'Das',     'anita.das@example.com',     '9000000007', 'EMPLOYEE', 'INACTIVE', '2022-09-12', 1, 1, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (8,  1, 'EMP0008', 'Vikram', 'Singh',   'vikram.singh@example.com',  '9000000008', 'EMPLOYEE', 'ACTIVE',   '2023-01-09', 2, 2, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (9,  1, 'EMP0009', 'Neha',   'Kapoor',  'neha.kapoor@example.com',   '9000000009', 'EMPLOYEE', 'ACTIVE',   '2023-05-22', 2, 2, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (10, 1, 'EMP0010', 'Dev',    'Sharma',  'dev.sharma@example.com',    '9000000010', 'EMPLOYEE', 'ACTIVE',   '2024-02-19', 3, 3, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (11, 1, 'EMP0011', 'Isha',   'Bose',    'isha.bose@example.com',     '9000000011', 'EMPLOYEE', 'ACTIVE',   '2024-08-05', 3, 3, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (12, 1, 'EMP0012', 'Tara',   'Menon',   'tara.menon@example.com',    '9000000012', 'EMPLOYEE', 'ACTIVE',   '2025-01-13', 3, 3, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (13, 2, 'EMP0001', 'Leela',  'Thomas',  'leela.thomas@example.com',  '9000000001', 'MANAGER',  'ACTIVE',   '2021-04-05', 4, NULL, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (14, 2, 'EMP0002', 'Omar',   'Sheikh',  'omar.sheikh@example.com',   '9000000002', 'EMPLOYEE', 'ACTIVE',   '2022-11-21', 4, 13, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    (15, 2, 'EMP0003', 'Sara',   'Khan',    'sara.khan@example.com',     '9000000005', 'EMPLOYEE', 'ACTIVE',   '2023-10-02', 5, 13, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));
