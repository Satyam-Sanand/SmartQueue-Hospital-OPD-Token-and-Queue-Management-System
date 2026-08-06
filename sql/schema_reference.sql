-- ============================================================
-- Reference schema for SmartQueue (Spring Boot edition).
-- NOTE: You don't need to run this manually -- Hibernate creates
-- these tables automatically at startup because
-- spring.jpa.hibernate.ddl-auto=update in application.properties.
-- This file is kept for documentation / interview reference only,
-- and mirrors exactly what Hibernate generates from the entities.
-- ============================================================

CREATE DATABASE IF NOT EXISTS smartqueue_db;
USE smartqueue_db;

CREATE TABLE IF NOT EXISTS departments (
    dept_id     INT AUTO_INCREMENT PRIMARY KEY,
    dept_name   VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    room_no     VARCHAR(20),
    is_active   BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS doctors (
    doctor_id  INT AUTO_INCREMENT PRIMARY KEY,
    dept_id    INT NOT NULL,
    name       VARCHAR(100) NOT NULL,
    speciality VARCHAR(100),
    available  BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
);

CREATE TABLE IF NOT EXISTS patients (
    patient_id INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    age        INT NOT NULL,
    gender     VARCHAR(10) NOT NULL,
    phone      VARCHAR(15) NOT NULL,
    email      VARCHAR(100),
    created_at DATETIME
);

CREATE TABLE IF NOT EXISTS tokens (
    token_id     INT AUTO_INCREMENT PRIMARY KEY,
    token_number INT NOT NULL,
    patient_id   INT NOT NULL,
    dept_id      INT NOT NULL,
    doctor_id    INT NOT NULL,
    status       ENUM('WAITING','IN_PROGRESS','COMPLETED','CANCELLED') NOT NULL DEFAULT 'WAITING',
    visit_date   DATE NOT NULL,
    generated_at DATETIME,
    called_at    DATETIME,
    completed_at DATETIME,
    notes        TEXT,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id),
    FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id)
);

CREATE TABLE IF NOT EXISTS daily_counter (
    counter_id INT AUTO_INCREMENT PRIMARY KEY,
    dept_id    INT NOT NULL,
    visit_date DATE NOT NULL,
    last_token INT DEFAULT 0,
    UNIQUE KEY uq_dept_date (dept_id, visit_date)
);

CREATE TABLE IF NOT EXISTS admin_users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20) NOT NULL,
    is_active     BOOLEAN DEFAULT TRUE
);

-- Reference view: same idea as the original v_queue_status,
-- showing live queue position per department using ROW_NUMBER().
CREATE OR REPLACE VIEW v_queue_status AS
SELECT
    t.token_id,
    t.token_number,
    p.name AS patient_name,
    d.dept_name,
    doc.name AS doctor_name,
    t.status,
    ROW_NUMBER() OVER (PARTITION BY t.dept_id ORDER BY t.token_number) AS queue_position
FROM tokens t
JOIN patients p   ON t.patient_id = p.patient_id
JOIN departments d ON t.dept_id = d.dept_id
JOIN doctors doc   ON t.doctor_id = doc.doctor_id
WHERE t.visit_date = CURDATE()
  AND t.status IN ('WAITING', 'IN_PROGRESS');
