CREATE DATABASE IF NOT EXISTS appointment_db;
USE appointment_db;

CREATE TABLE IF NOT EXISTS t_patient (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    age INT
);

CREATE TABLE IF NOT EXISTS t_schedule (
    id INT AUTO_INCREMENT PRIMARY KEY,
    doctor_name VARCHAR(50) NOT NULL,
    department VARCHAR(50) NOT NULL,
    schedule_date VARCHAR(20) NOT NULL,
    time_slot VARCHAR(30) NOT NULL,
    total_quota INT NOT NULL,
    available_quota INT NOT NULL,
    fee DECIMAL(10, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS t_appointment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    appointment_no VARCHAR(50) NOT NULL UNIQUE,
    patient_id INT NOT NULL,
    schedule_id INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'Denji', '12345', 'Denji', '13800001111', 26
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'Denji');

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Malik', 'Cardiology', '2026-11-22', '09:00-11:00', 10, 5, 50.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Malik' AND schedule_date = '2026-11-22' AND time_slot = '09:00-11:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Sharry', 'Dermatology', '2026-11-22', '14:00-16:00', 8, 3, 35.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Sharry' AND schedule_date = '2026-11-22' AND time_slot = '14:00-16:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Nasir', 'Pediatrics', '2026-11-23', '09:00-11:00', 5, 1, 40.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Nasir' AND schedule_date = '2026-11-23' AND time_slot = '09:00-11:00'
);

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'sara', 'pass123', 'Sara Ali', '9876500001', 28
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'sara');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'ahmed', 'pass123', 'Ahmed Khan', '9876500002', 35
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'ahmed');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'maria', 'pass123', 'Maria Hassan', '9876500003', 42
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'maria');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'bilal', 'pass123', 'Bilal Ahmed', '9876500004', 24
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'bilal');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'fatima', 'pass123', 'Fatima Noor', '9876500005', 31
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'fatima');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'omar', 'pass123', 'Omar Farooq', '9876500006', 45
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'omar');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'ayesha', 'pass123', 'Ayesha Malik', '9876500007', 29
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'ayesha');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'hina', 'pass123', 'Hina Shah', '9876500008', 38
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'hina');

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Malik', 'Cardiology', '2026-12-03', '09:00-11:00', 10, 8, 50.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Malik' AND schedule_date = '2026-12-03' AND time_slot = '09:00-11:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Sharry', 'Dermatology', '2026-12-03', '14:00-16:00', 8, 7, 35.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Sharry' AND schedule_date = '2026-12-03' AND time_slot = '14:00-16:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Nasir', 'Pediatrics', '2026-12-04', '09:00-11:00', 6, 5, 40.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Nasir' AND schedule_date = '2026-12-04' AND time_slot = '09:00-11:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Ayesha Khan', 'Neurology', '2026-12-04', '14:00-16:00', 8, 7, 60.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Ayesha Khan' AND schedule_date = '2026-12-04' AND time_slot = '14:00-16:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Bilal Raza', 'Orthopedics', '2026-12-05', '09:00-11:00', 10, 9, 55.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Bilal Raza' AND schedule_date = '2026-12-05' AND time_slot = '09:00-11:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Omar Farooq', 'Ophthalmology', '2026-12-05', '14:00-16:00', 6, 6, 45.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Omar Farooq' AND schedule_date = '2026-12-05' AND time_slot = '14:00-16:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Sana Iqbal', 'General Medicine', '2026-12-07', '09:00-11:00', 12, 11, 30.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Sana Iqbal' AND schedule_date = '2026-12-07' AND time_slot = '09:00-11:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Hamza Sheikh', 'ENT', '2026-12-08', '10:00-12:00', 8, 8, 45.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Hamza Sheikh' AND schedule_date = '2026-12-08' AND time_slot = '10:00-12:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Zara Ahmed', 'Gynecology', '2026-12-08', '14:00-16:00', 8, 7, 50.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Zara Ahmed' AND schedule_date = '2026-12-08' AND time_slot = '14:00-16:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Usman Tariq', 'Endocrinology', '2026-12-09', '09:00-11:00', 6, 6, 65.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Usman Tariq' AND schedule_date = '2026-12-09' AND time_slot = '09:00-11:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Malik', 'Cardiology', '2026-12-10', '09:00-11:00', 10, 9, 50.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Malik' AND schedule_date = '2026-12-10' AND time_slot = '09:00-11:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Sharry', 'Dermatology', '2026-12-10', '14:00-16:00', 8, 8, 35.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Sharry' AND schedule_date = '2026-12-10' AND time_slot = '14:00-16:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Nasir', 'Pediatrics', '2026-12-11', '09:00-11:00', 6, 6, 40.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Nasir' AND schedule_date = '2026-12-11' AND time_slot = '09:00-11:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Ayesha Khan', 'Neurology', '2026-12-11', '14:00-16:00', 8, 8, 60.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Ayesha Khan' AND schedule_date = '2026-12-11' AND time_slot = '14:00-16:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Bilal Raza', 'Orthopedics', '2026-12-12', '09:00-11:00', 10, 10, 55.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Bilal Raza' AND schedule_date = '2026-12-12' AND time_slot = '09:00-11:00'
);

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Omar Farooq', 'Ophthalmology', '2026-12-12', '14:00-16:00', 6, 6, 45.00
WHERE NOT EXISTS (
    SELECT 1 FROM t_schedule
    WHERE doctor_name = 'Dr. Omar Farooq' AND schedule_date = '2026-12-12' AND time_slot = '14:00-16:00'
);

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0001', p.id, s.id, 'BOOKED', '2026-12-01 10:00:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'sara' AND s.doctor_name = 'Dr. Malik' AND s.schedule_date = '2026-12-03' AND s.time_slot = '09:00-11:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0001')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0002', p.id, s.id, 'BOOKED', '2026-12-01 10:05:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'ahmed' AND s.doctor_name = 'Dr. Malik' AND s.schedule_date = '2026-12-03' AND s.time_slot = '09:00-11:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0002')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0003', p.id, s.id, 'BOOKED', '2026-12-01 10:10:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'maria' AND s.doctor_name = 'Dr. Sharry' AND s.schedule_date = '2026-12-03' AND s.time_slot = '14:00-16:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0003')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0004', p.id, s.id, 'BOOKED', '2026-12-01 10:15:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'bilal' AND s.doctor_name = 'Dr. Nasir' AND s.schedule_date = '2026-12-04' AND s.time_slot = '09:00-11:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0004')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0005', p.id, s.id, 'BOOKED', '2026-12-01 10:20:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'fatima' AND s.doctor_name = 'Dr. Bilal Raza' AND s.schedule_date = '2026-12-05' AND s.time_slot = '09:00-11:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0005')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0006', p.id, s.id, 'BOOKED', '2026-12-01 10:25:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'omar' AND s.doctor_name = 'Dr. Sana Iqbal' AND s.schedule_date = '2026-12-07' AND s.time_slot = '09:00-11:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0006')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0007', p.id, s.id, 'BOOKED', '2026-12-01 10:30:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'ayesha' AND s.doctor_name = 'Dr. Zara Ahmed' AND s.schedule_date = '2026-12-08' AND s.time_slot = '14:00-16:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0007')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0008', p.id, s.id, 'BOOKED', '2026-12-01 10:35:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'Denji' AND s.doctor_name = 'Dr. Ayesha Khan' AND s.schedule_date = '2026-12-04' AND s.time_slot = '14:00-16:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0008')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0009', p.id, s.id, 'BOOKED', '2026-12-01 10:40:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'Denji' AND s.doctor_name = 'Dr. Malik' AND s.schedule_date = '2026-12-10' AND s.time_slot = '09:00-11:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0009')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0010', p.id, s.id, 'CANCELLED', '2026-11-30 09:00:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'sara' AND s.doctor_name = 'Dr. Malik' AND s.schedule_date = '2026-12-03' AND s.time_slot = '09:00-11:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0010')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0011', p.id, s.id, 'CANCELLED', '2026-11-30 09:10:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'maria' AND s.doctor_name = 'Dr. Sharry' AND s.schedule_date = '2026-12-03' AND s.time_slot = '14:00-16:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0011')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0012', p.id, s.id, 'CANCELLED', '2026-11-30 09:20:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'hina' AND s.doctor_name = 'Dr. Nasir' AND s.schedule_date = '2026-12-04' AND s.time_slot = '09:00-11:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0012')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0013', p.id, s.id, 'CANCELLED', '2026-11-30 09:30:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'ahmed' AND s.doctor_name = 'Dr. Bilal Raza' AND s.schedule_date = '2026-12-05' AND s.time_slot = '09:00-11:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0013')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0014', p.id, s.id, 'CANCELLED', '2026-11-30 09:40:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'Denji' AND s.doctor_name = 'Dr. Sharry' AND s.schedule_date = '2026-12-10' AND s.time_slot = '14:00-16:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0014')
LIMIT 1;
