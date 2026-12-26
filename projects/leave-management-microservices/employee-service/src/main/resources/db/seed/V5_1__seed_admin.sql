-- Dev only. The first admin, password Admin@123. More admins are created with POST /api/v1/admins.
INSERT INTO admin (name, email, password_hash, created_at) VALUES
    ('Nisha Verma', 'nisha.verma@example.com',
     '$2a$10$Gar5J2dn8eiAvrPLMFmhHOI5O2DWfJZxYzAKshoT6sDWXlmwZQ/q.', UTC_TIMESTAMP(6));
