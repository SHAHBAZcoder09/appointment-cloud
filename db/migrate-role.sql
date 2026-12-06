-- Run this once on an existing database created before the role column existed.
-- Fresh databases already get the column from db/init.sql.
ALTER TABLE t_patient ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'PATIENT';
UPDATE t_patient SET role = 'ADMIN' WHERE username = 'Denji';
