-- Dev only. Everyone's password is Test@123. Only its BCrypt hash is stored.
UPDATE employee
SET password_hash = '$2a$10$s0B0DVi1KZqpIrAOBCe9/OfMLpABGHhLui2bnypSZmUiephG81WRW';
