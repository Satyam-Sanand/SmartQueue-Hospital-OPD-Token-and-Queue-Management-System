-- ============================================================
-- Seed data for SmartQueue (Spring Boot edition)
-- Runs automatically on startup (spring.sql.init.mode=always)
-- AFTER Hibernate creates the tables (ddl-auto=update +
-- defer-datasource-initialization=true).
--
-- Safe to re-run: guarded with WHERE NOT EXISTS checks.
-- ============================================================

-- Default users. Passwords are BCrypt-hashed (NOT SHA-256, unlike
-- the original project) -- this is the exact fix the original
-- project's own "how would you improve this" interview answer
-- recommended.
--
-- admin      / admin123   (ROLE_ADMIN)
-- reception  / admin123   (ROLE_RECEPTIONIST)
INSERT INTO admin_users (username, password_hash, role, is_active)
SELECT * FROM (SELECT 'admin' AS username,
                      '$2b$10$bFQMj7q/OC7yaZxgiO5.FeM.01Gn2hQ.Nb0BQS5hof6CTQO.5FVaS' AS password_hash,
                      'ADMIN' AS role, TRUE AS is_active) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM admin_users WHERE username = 'admin');

INSERT INTO admin_users (username, password_hash, role, is_active)
SELECT * FROM (SELECT 'reception' AS username,
                      '$2b$10$bFQMj7q/OC7yaZxgiO5.FeM.01Gn2hQ.Nb0BQS5hof6CTQO.5FVaS' AS password_hash,
                      'RECEPTIONIST' AS role, TRUE AS is_active) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM admin_users WHERE username = 'reception');

-- Departments
INSERT INTO departments (dept_name, description, room_no, is_active)
SELECT * FROM (SELECT 'General Medicine' AS dept_name, 'General OPD consultations' AS description, 'Room 101' AS room_no, TRUE AS is_active) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM departments WHERE dept_name = 'General Medicine');

INSERT INTO departments (dept_name, description, room_no, is_active)
SELECT * FROM (SELECT 'Cardiology', 'Heart and cardiovascular care', 'Room 204', TRUE) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM departments WHERE dept_name = 'Cardiology');

INSERT INTO departments (dept_name, description, room_no, is_active)
SELECT * FROM (SELECT 'Orthopedics', 'Bone and joint care', 'Room 305', TRUE) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM departments WHERE dept_name = 'Orthopedics');

INSERT INTO departments (dept_name, description, room_no, is_active)
SELECT * FROM (SELECT 'Pediatrics', 'Child healthcare', 'Room 108', TRUE) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM departments WHERE dept_name = 'Pediatrics');

-- Doctors (dept_id assumed 1-4 in insertion order above -- fine for a fresh DB)
INSERT INTO doctors (dept_id, name, speciality, available)
SELECT d.dept_id, 'Dr. Ramesh Gupta', 'General Physician', TRUE
FROM departments d WHERE d.dept_name = 'General Medicine'
AND NOT EXISTS (SELECT 1 FROM doctors WHERE name = 'Dr. Ramesh Gupta');

INSERT INTO doctors (dept_id, name, speciality, available)
SELECT d.dept_id, 'Dr. Priya Nair', 'Cardiologist', TRUE
FROM departments d WHERE d.dept_name = 'Cardiology'
AND NOT EXISTS (SELECT 1 FROM doctors WHERE name = 'Dr. Priya Nair');

INSERT INTO doctors (dept_id, name, speciality, available)
SELECT d.dept_id, 'Dr. Arjun Mehta', 'Interventional Cardiologist', TRUE
FROM departments d WHERE d.dept_name = 'Cardiology'
AND NOT EXISTS (SELECT 1 FROM doctors WHERE name = 'Dr. Arjun Mehta');

INSERT INTO doctors (dept_id, name, speciality, available)
SELECT d.dept_id, 'Dr. Sunita Rao', 'Orthopedic Surgeon', TRUE
FROM departments d WHERE d.dept_name = 'Orthopedics'
AND NOT EXISTS (SELECT 1 FROM doctors WHERE name = 'Dr. Sunita Rao');

INSERT INTO doctors (dept_id, name, speciality, available)
SELECT d.dept_id, 'Dr. Kavita Iyer', 'Pediatrician', TRUE
FROM departments d WHERE d.dept_name = 'Pediatrics'
AND NOT EXISTS (SELECT 1 FROM doctors WHERE name = 'Dr. Kavita Iyer');
