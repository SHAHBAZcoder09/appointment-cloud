CREATE DATABASE IF NOT EXISTS appointment_db;
USE appointment_db;

CREATE TABLE IF NOT EXISTS t_patient (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    age INT,
    role VARCHAR(20) NOT NULL DEFAULT 'PATIENT'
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
SELECT 'Denji', 'Denji#1769', 'Denji', '13800001111', 26
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'Denji');

UPDATE t_patient SET role = 'ADMIN' WHERE username = 'Denji';

INSERT INTO t_patient (username, password, name, phone, age, role)
SELECT 'dr.malik', 'Dr.malik#1769', 'Dr. Malik', '9000000001', 40, 'DOCTOR'
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'dr.malik');

INSERT INTO t_patient (username, password, name, phone, age, role)
SELECT 'dr.sharry', 'Dr.sharry#1769', 'Dr. Sharry', '9000000002', 38, 'DOCTOR'
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'dr.sharry');

INSERT INTO t_patient (username, password, name, phone, age, role)
SELECT 'dr.nasir', 'Dr.nasir#1769', 'Dr. Nasir', '9000000003', 45, 'DOCTOR'
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'dr.nasir');

INSERT INTO t_patient (username, password, name, phone, age, role)
SELECT 'dr.ayesha', 'Dr.ayesha#1769', 'Dr. Ayesha Khan', '9000000004', 36, 'DOCTOR'
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'dr.ayesha');

INSERT INTO t_patient (username, password, name, phone, age, role)
SELECT 'dr.bilal', 'Dr.bilal#1769', 'Dr. Bilal Raza', '9000000005', 42, 'DOCTOR'
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'dr.bilal');

INSERT INTO t_patient (username, password, name, phone, age, role)
SELECT 'dr.omar', 'Dr.omar#1769', 'Dr. Omar Farooq', '9000000006', 47, 'DOCTOR'
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'dr.omar');

INSERT INTO t_patient (username, password, name, phone, age, role)
SELECT 'dr.sana', 'Dr.sana#1769', 'Dr. Sana Iqbal', '9000000007', 34, 'DOCTOR'
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'dr.sana');

INSERT INTO t_patient (username, password, name, phone, age, role)
SELECT 'dr.hamza', 'Dr.hamza#1769', 'Dr. Hamza Sheikh', '9000000008', 39, 'DOCTOR'
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'dr.hamza');

INSERT INTO t_patient (username, password, name, phone, age, role)
SELECT 'dr.zara', 'Dr.zara#1769', 'Dr. Zara Ahmed', '9000000009', 37, 'DOCTOR'
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'dr.zara');

INSERT INTO t_patient (username, password, name, phone, age, role)
SELECT 'dr.usman', 'Dr.usman#1769', 'Dr. Usman Tariq', '9000000010', 44, 'DOCTOR'
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'dr.usman');

INSERT INTO t_patient (username, password, name, phone, age, role)
SELECT 'pharmacist', 'Pharmacist#1769', 'Nadia Raza', '9000000012', 35, 'PHARMACIST'
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'pharmacist');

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
SELECT 'sara', 'Sara#1769', 'Sara Ali', '9876500001', 28
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'sara');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'ahmed', 'Ahmed#1769', 'Ahmed Khan', '9876500002', 35
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'ahmed');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'maria', 'Maria#1769', 'Maria Hassan', '9876500003', 42
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'maria');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'bilal', 'Bilal#1769', 'Bilal Ahmed', '9876500004', 24
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'bilal');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'fatima', 'Fatima#1769', 'Fatima Noor', '9876500005', 31
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'fatima');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'omar', 'Omar#1769', 'Omar Farooq', '9876500006', 45
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'omar');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'ayesha', 'Ayesha#1769', 'Ayesha Malik', '9876500007', 29
WHERE NOT EXISTS (SELECT 1 FROM t_patient WHERE username = 'ayesha');

INSERT INTO t_patient (username, password, name, phone, age)
SELECT 'hina', 'Hina#1769', 'Hina Shah', '9876500008', 38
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
SELECT 'APTDEMO0008', p.id, s.id, 'COMPLETED', '2026-12-01 10:35:00'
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

CREATE TABLE IF NOT EXISTS t_medicine (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    unit VARCHAR(20) NOT NULL DEFAULT 'unit',
    price DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    reserved_stock INT NOT NULL DEFAULT 0,
    prescription_required TINYINT(1) NOT NULL DEFAULT 1,
    active TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS t_prescription (
    id INT AUTO_INCREMENT PRIMARY KEY,
    appointment_id INT,
    patient_id INT NOT NULL,
    patient_name VARCHAR(50),
    doctor_name VARCHAR(50),
    status VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',
    reject_reason VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS t_prescription_item (
    id INT AUTO_INCREMENT PRIMARY KEY,
    prescription_id INT NOT NULL,
    medicine_id INT NOT NULL,
    dosage VARCHAR(100),
    quantity INT NOT NULL,
    dose_amount DECIMAL(8, 2),
    dose_unit VARCHAR(20),
    times_per_day INT,
    duration_days INT
);

CREATE TABLE IF NOT EXISTS t_pharmacy_order (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    prescription_id INT NOT NULL,
    patient_id INT NOT NULL,
    patient_name VARCHAR(50),
    status VARCHAR(20) NOT NULL DEFAULT 'RESERVED',
    total_amount DECIMAL(10, 2) NOT NULL,
    pickup_type VARCHAR(20) NOT NULL DEFAULT 'PICKUP',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS t_order_item (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    medicine_id INT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL
);

INSERT INTO t_medicine (name, category, unit, price, stock, prescription_required, active)
SELECT 'Paracetamol 500mg', 'Pain relief', 'tablet', 2.50, 120, 0, 1
WHERE NOT EXISTS (SELECT 1 FROM t_medicine WHERE name = 'Paracetamol 500mg');

INSERT INTO t_medicine (name, category, unit, price, stock, prescription_required, active)
SELECT 'Ibuprofen 400mg', 'Pain relief', 'tablet', 3.20, 90, 0, 1
WHERE NOT EXISTS (SELECT 1 FROM t_medicine WHERE name = 'Ibuprofen 400mg');

INSERT INTO t_medicine (name, category, unit, price, stock, prescription_required, active)
SELECT 'Amoxicillin 250mg', 'Antibiotic', 'capsule', 5.50, 60, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM t_medicine WHERE name = 'Amoxicillin 250mg');

INSERT INTO t_medicine (name, category, unit, price, stock, prescription_required, active)
SELECT 'Cetirizine 10mg', 'Allergy', 'tablet', 1.80, 150, 0, 1
WHERE NOT EXISTS (SELECT 1 FROM t_medicine WHERE name = 'Cetirizine 10mg');

INSERT INTO t_medicine (name, category, unit, price, stock, prescription_required, active)
SELECT 'Omeprazole 20mg', 'Digestive', 'capsule', 6.00, 70, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM t_medicine WHERE name = 'Omeprazole 20mg');

INSERT INTO t_medicine (name, category, unit, price, stock, prescription_required, active)
SELECT 'Vitamin C 500mg', 'Supplement', 'tablet', 1.20, 200, 0, 1
WHERE NOT EXISTS (SELECT 1 FROM t_medicine WHERE name = 'Vitamin C 500mg');

INSERT INTO t_medicine (name, category, unit, price, stock, prescription_required, active)
SELECT 'Cough Syrup 100ml', 'Respiratory', 'bottle', 4.50, 40, 0, 1
WHERE NOT EXISTS (SELECT 1 FROM t_medicine WHERE name = 'Cough Syrup 100ml');

INSERT INTO t_medicine (name, category, unit, price, stock, prescription_required, active)
SELECT 'Antiseptic Cream 30g', 'Skin care', 'tube', 3.80, 55, 0, 1
WHERE NOT EXISTS (SELECT 1 FROM t_medicine WHERE name = 'Antiseptic Cream 30g');

INSERT INTO t_prescription (appointment_id, patient_id, patient_name, doctor_name, status, create_time)
SELECT a.id, p.id, p.name, s.doctor_name, 'RECEIVED', NOW()
FROM t_appointment a
JOIN t_patient p ON p.id = a.patient_id
JOIN t_schedule s ON s.id = a.schedule_id
WHERE a.appointment_no = 'APTDEMO0008'
  AND NOT EXISTS (SELECT 1 FROM t_prescription pr WHERE pr.appointment_id = a.id)
LIMIT 1;

INSERT INTO t_prescription_item (prescription_id, medicine_id, dosage, quantity, dose_amount, dose_unit, times_per_day, duration_days)
SELECT pr.id, m.id, '1 tablet twice daily', 10, 1.00, 'tablet', 2, 5
FROM t_prescription pr, t_medicine m
WHERE pr.appointment_id = (SELECT id FROM t_appointment WHERE appointment_no = 'APTDEMO0008' LIMIT 1)
  AND m.name = 'Paracetamol 500mg'
  AND NOT EXISTS (SELECT 1 FROM t_prescription_item i WHERE i.prescription_id = pr.id AND i.medicine_id = m.id);

INSERT INTO t_prescription_item (prescription_id, medicine_id, dosage, quantity, dose_amount, dose_unit, times_per_day, duration_days)
SELECT pr.id, m.id, '1 tablet daily', 20, 1.00, 'tablet', 1, 20
FROM t_prescription pr, t_medicine m
WHERE pr.appointment_id = (SELECT id FROM t_appointment WHERE appointment_no = 'APTDEMO0008' LIMIT 1)
  AND m.name = 'Vitamin C 500mg'
  AND NOT EXISTS (SELECT 1 FROM t_prescription_item i WHERE i.prescription_id = pr.id AND i.medicine_id = m.id);

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0015', p.id, s.id, 'CANCELLED', '2026-12-01 11:00:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'sara' AND s.doctor_name = 'Dr. Sharry' AND s.schedule_date = '2026-12-10' AND s.time_slot = '14:00-16:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0015')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0016', p.id, s.id, 'CANCELLED', '2026-12-01 11:10:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'ahmed' AND s.doctor_name = 'Dr. Nasir' AND s.schedule_date = '2026-12-11' AND s.time_slot = '09:00-11:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0016')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0017', p.id, s.id, 'CANCELLED', '2026-12-01 11:20:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'maria' AND s.doctor_name = 'Dr. Ayesha Khan' AND s.schedule_date = '2026-12-11' AND s.time_slot = '14:00-16:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0017')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0018', p.id, s.id, 'CANCELLED', '2026-12-01 11:30:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'bilal' AND s.doctor_name = 'Dr. Bilal Raza' AND s.schedule_date = '2026-12-12' AND s.time_slot = '09:00-11:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0018')
LIMIT 1;

INSERT INTO t_appointment (appointment_no, patient_id, schedule_id, status, create_time)
SELECT 'APTDEMO0019', p.id, s.id, 'CANCELLED', '2026-12-01 11:40:00'
FROM t_patient p, t_schedule s
WHERE p.username = 'fatima' AND s.doctor_name = 'Dr. Omar Farooq' AND s.schedule_date = '2026-12-12' AND s.time_slot = '14:00-16:00'
  AND NOT EXISTS (SELECT 1 FROM t_appointment a WHERE a.appointment_no = 'APTDEMO0019')
LIMIT 1;
INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Ayesha Khan', 'Neurology', '2026-11-23', '14:00-16:00', 8, 8, 60.00
WHERE NOT EXISTS (SELECT 1 FROM t_schedule WHERE doctor_name='Dr. Ayesha Khan' AND schedule_date='2026-11-23' AND time_slot='14:00-16:00');

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Bilal Raza', 'Orthopedics', '2026-11-24', '09:00-11:00', 10, 10, 55.00
WHERE NOT EXISTS (SELECT 1 FROM t_schedule WHERE doctor_name='Dr. Bilal Raza' AND schedule_date='2026-11-24' AND time_slot='09:00-11:00');

INSERT INTO t_schedule (doctor_name, department, schedule_date, time_slot, total_quota, available_quota, fee)
SELECT 'Dr. Omar Farooq', 'Ophthalmology', '2026-11-24', '14:00-16:00', 6, 6, 45.00
WHERE NOT EXISTS (SELECT 1 FROM t_schedule WHERE doctor_name='Dr. Omar Farooq' AND schedule_date='2026-11-24' AND time_slot='14:00-16:00');