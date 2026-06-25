-- ============================================================
-- Patient Appointment Booking System – Database Setup
-- Run this in MySQL before launching the Java application
-- ============================================================

-- 1. Create the database
CREATE DATABASE IF NOT EXISTS patient_appointment;
USE patient_appointment;

-- 2. Users table  (role = 'admin' | 'user')
CREATE TABLE IF NOT EXISTS users (
    id       INT          AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(50)  NOT NULL,
    role     VARCHAR(10)  NOT NULL DEFAULT 'user'   -- 'admin' or 'user'
);

-- 3. Doctors table
CREATE TABLE IF NOT EXISTS doctors (
    id        INT          AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    specialty VARCHAR(100) NOT NULL
);

-- 4. Appointments table
CREATE TABLE IF NOT EXISTS appointments (
    id               INT          AUTO_INCREMENT PRIMARY KEY,
    user_id          INT          NOT NULL,
    doctor_id        INT          NOT NULL,
    appointment_date DATE         NOT NULL,
    appointment_day  VARCHAR(10)  NOT NULL,
    time_slot        VARCHAR(10)  NOT NULL,
    FOREIGN KEY (user_id)   REFERENCES users(id),
    FOREIGN KEY (doctor_id) REFERENCES doctors(id),
    UNIQUE KEY unique_slot (doctor_id, appointment_date, time_slot)
);

-- 5. Sample doctors
INSERT INTO doctors (name, specialty) VALUES
    ('Dr. Anjali Sharma',  'General Physician'),
    ('Dr. Ravi Mehta',     'Cardiologist'),
    ('Dr. Priya Nair',     'Dermatologist'),
    ('Dr. Suresh Patil',   'Orthopedic'),
    ('Dr. Kavita Joshi',   'Pediatrician'),
    ('Dr. Arjun Desai',    'Neurologist'),
    ('Dr. Meena Kulkarni', 'Gynecologist');

-- 6. Default accounts
INSERT INTO users (username, password, role) VALUES
    ('admin', 'admin123', 'admin'),   -- administrator
-- ============================================================
-- Done! Update DB.java with your MySQL password, then run.
-- ============================================================
