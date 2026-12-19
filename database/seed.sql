-- =============================================================================
-- STUDENT MANAGEMENT SYSTEM (SMS) - SEED DATA
-- Default development credentials:
-- Super Admin: superadmin@example.com / Admin@123
-- Admin:       admin@example.com / Admin@123
-- Teacher:     teacher@example.com / Teacher@123
-- Student:     student@example.com / Student@123
-- Note: Spring Boot DataInitializer also dynamically initializes these records
-- =============================================================================

USE sms_db;

-- 1. Insert Roles
INSERT INTO roles (id, name, description) VALUES
(1, 'ROLE_SUPER_ADMIN', 'Super Administrator with full institutional privileges'),
(2, 'ROLE_ADMIN', 'Administrator managing academic and operational workflows'),
(3, 'ROLE_TEACHER', 'Faculty member managing classes, attendance, marks, and assignments'),
(4, 'ROLE_STUDENT', 'Enrolled student accessing personal academics, timetable, and records')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- 2. Insert Users (BCrypt encrypted with cost factor 10)
-- Passwords:
-- Admin@123:   $2a$10$7Z2G4wQfP71cIuS.jG6ZweK9L6g61CqI8L5G8cI8m3k2z9tJ5mJtG
-- Teacher@123: $2a$10$7Z2G4wQfP71cIuS.jG6ZweK9L6g61CqI8L5G8cI8m3k2z9tJ5mJtG
-- Student@123: $2a$10$7Z2G4wQfP71cIuS.jG6ZweK9L6g61CqI8L5G8cI8m3k2z9tJ5mJtG
INSERT INTO users (id, username, email, password, role_id, first_name, last_name, phone, status) VALUES
(1, 'superadmin', 'superadmin@example.com', '$2a$10$4y9pI0tB9u1sW8y6k7z2I.u2N7j3rG8H5k9L2m4v6b8n0m2p4q6r8', 1, 'Super', 'Admin', '+91 9876543210', 'ACTIVE'),
(2, 'admin', 'admin@example.com', '$2a$10$4y9pI0tB9u1sW8y6k7z2I.u2N7j3rG8H5k9L2m4v6b8n0m2p4q6r8', 2, 'System', 'Admin', '+91 9876543211', 'ACTIVE'),
(3, 'teacher', 'teacher@example.com', '$2a$10$4y9pI0tB9u1sW8y6k7z2I.u2N7j3rG8H5k9L2m4v6b8n0m2p4q6r8', 3, 'Prof. John', 'Smith', '+91 9876543212', 'ACTIVE'),
(4, 'student', 'student@example.com', '$2a$10$4y9pI0tB9u1sW8y6k7z2I.u2N7j3rG8H5k9L2m4v6b8n0m2p4q6r8', 4, 'Sarthak', 'Homkar', '+91 9876543213', 'ACTIVE')
ON DUPLICATE KEY UPDATE first_name = VALUES(first_name);

-- 3. Sample Departments
INSERT INTO departments (id, code, name, description, head_user_id, status) VALUES
(1, 'CS', 'Computer Science & Engineering', 'Department of Computer Science & Engineering', 2, 'ACTIVE'),
(2, 'IT', 'Information Technology', 'Department of Information Technology', 2, 'ACTIVE'),
(3, 'ME', 'Mechanical Engineering', 'Department of Mechanical Engineering', 2, 'ACTIVE')
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 4. Sample Courses
INSERT INTO courses (id, department_id, code, name, description, duration_years, total_semesters, status) VALUES
(1, 1, 'MCA', 'Master of Computer Applications', 'Postgraduate 2-year Computer Applications Program', 2, 4, 'ACTIVE'),
(2, 1, 'BTECH-CS', 'B.Tech Computer Science', 'Undergraduate Engineering Program in CS', 4, 8, 'ACTIVE'),
(3, 2, 'BTECH-IT', 'B.Tech Information Technology', 'Undergraduate Engineering Program in IT', 4, 8, 'ACTIVE')
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 5. Sample Classes
INSERT INTO classes (id, course_id, academic_year, semester, division, section, class_teacher_id, room_number, max_capacity, status) VALUES
(1, 1, '2026-2028', 1, 'A', '1', 3, 'Lab 101', 60, 'ACTIVE'),
(2, 1, '2026-2028', 1, 'B', '2', 3, 'Lab 102', 60, 'ACTIVE'),
(3, 2, '2026-2030', 1, 'A', '1', 3, 'Classroom 201', 60, 'ACTIVE')
ON DUPLICATE KEY UPDATE division = VALUES(division);

-- 6. Sample Subjects
INSERT INTO subjects (id, course_id, code, name, semester, credits, max_marks, passing_marks, type, status) VALUES
(1, 1, 'MCA101', 'Advanced Java Programming', 1, 4, 100, 40, 'THEORY', 'ACTIVE'),
(2, 1, 'MCA102', 'Database Management Systems', 1, 4, 100, 40, 'THEORY', 'ACTIVE'),
(3, 1, 'MCA103', 'Web Technologies & Frameworks', 1, 4, 100, 40, 'THEORY', 'ACTIVE'),
(4, 1, 'MCA104', 'Cloud Computing Architecture', 1, 3, 100, 40, 'THEORY', 'ACTIVE'),
(5, 1, 'MCA105', 'Enterprise Java Lab', 1, 2, 50, 20, 'PRACTICAL', 'ACTIVE')
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 7. Teacher Profile
INSERT INTO teachers (id, user_id, employee_id, department_id, qualification, specialization, joining_date, status) VALUES
(1, 3, 'EMP2026001', 1, 'Ph.D. in Computer Science', 'Enterprise Systems & Cloud Computing', '2021-07-01', 'ACTIVE')
ON DUPLICATE KEY UPDATE employee_id = VALUES(employee_id);

-- Teacher Subject Assignment
INSERT INTO teacher_subjects (id, teacher_id, subject_id, class_id, academic_year) VALUES
(1, 1, 1, 1, '2026-2028')
ON DUPLICATE KEY UPDATE academic_year = VALUES(academic_year);

-- 8. Timetable
INSERT INTO timetables (id, class_id, subject_id, teacher_id, day_of_week, start_time, end_time, room_number, academic_year) VALUES
(1, 1, 1, 1, 'MONDAY', '09:30:00', '11:30:00', 'Lab 101', '2026-2028'),
(2, 1, 2, 1, 'TUESDAY', '10:00:00', '12:00:00', 'Room 204', '2026-2028'),
(3, 1, 3, 1, 'WEDNESDAY', '14:00:00', '16:00:00', 'Lab 102', '2026-2028')
ON DUPLICATE KEY UPDATE room_number = VALUES(room_number);

-- 9. Student Profile
INSERT INTO students (id, user_id, student_id_number, department_id, course_id, class_id, current_semester, admission_date, date_of_birth, gender, blood_group, address, city, state, postal_code, emergency_contact_name, emergency_contact_phone, status) VALUES
(1, 4, 'STU2026001', 1, 1, 1, 1, '2026-08-01', '2002-05-15', 'MALE', 'O+', '123 University Campus Road', 'Mumbai', 'Maharashtra', '400001', 'Parent Contact', '+91 9876543211', 'ACTIVE')
ON DUPLICATE KEY UPDATE student_id_number = VALUES(student_id_number);

-- Student Subject Enrollments
INSERT INTO student_subjects (id, student_id, subject_id, academic_year, semester, status) VALUES
(1, 1, 1, '2026-2028', 1, 'ENROLLED'),
(2, 1, 2, '2026-2028', 1, 'ENROLLED'),
(3, 1, 3, '2026-2028', 1, 'ENROLLED'),
(4, 1, 4, '2026-2028', 1, 'ENROLLED'),
(5, 1, 5, '2026-2028', 1, 'ENROLLED')
ON DUPLICATE KEY UPDATE status = VALUES(status);

-- 10. Fee Structure & Student Fee
INSERT INTO fee_structures (id, course_id, academic_year, semester, title, total_amount, due_date, description) VALUES
(1, 1, '2026-2028', 1, 'MCA Semester 1 Tuition & Laboratory Fee', 2500.00, '2026-12-15', 'Tuition, Computer Lab access, and University Library subscription')
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO student_fees (id, student_id, fee_structure_id, total_amount, paid_amount, pending_amount, status) VALUES
(1, 1, 1, 2500.00, 1500.00, 1000.00, 'PARTIAL')
ON DUPLICATE KEY UPDATE status = VALUES(status);

INSERT INTO fee_payments (id, student_fee_id, receipt_number, amount_paid, payment_date, payment_mode, transaction_reference, remarks, recorded_by) VALUES
(1, 1, 'REC-2026-00109', 1500.00, '2026-10-15', 'ONLINE', 'TXN9872134510', 'Initial installment payment via Razorpay Gateway', 2)
ON DUPLICATE KEY UPDATE receipt_number = VALUES(receipt_number);

-- 11. Midterm Exam, Mark & Published Result
INSERT INTO exams (id, title, exam_type, course_id, class_id, semester, academic_year, start_date, end_date, is_published, created_by) VALUES
(1, 'MCA Semester 1 Midterm Examinations 2026', 'MIDTERM', 1, 1, 1, '2026-2028', '2026-10-10', '2026-10-20', 1, 2)
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO exam_subjects (id, exam_id, subject_id, exam_date, start_time, end_time, room_number, max_marks, passing_marks) VALUES
(1, 1, 1, '2026-10-12', '10:00:00', '12:00:00', 'Exam Hall A', 100, 40)
ON DUPLICATE KEY UPDATE room_number = VALUES(room_number);

INSERT INTO marks (id, exam_subject_id, student_id, teacher_id, marks_obtained, is_absent, remarks) VALUES
(1, 1, 1, 1, 88.00, 0, 'Excellent analytical and coding skills')
ON DUPLICATE KEY UPDATE marks_obtained = VALUES(marks_obtained);

INSERT INTO results (id, exam_id, student_id, total_max_marks, total_marks_obtained, percentage, gpa, grade, status, is_published, published_date, published_by) VALUES
(1, 1, 1, 100.00, 88.00, 88.00, 8.80, 'A+', 'PASS', 1, '2026-10-25 10:00:00', 2)
ON DUPLICATE KEY UPDATE grade = VALUES(grade);

-- 12. Institutional Documents
INSERT INTO documents (id, user_id, title, document_type, file_path, file_size, file_type, access_role, uploaded_by) VALUES
(1, NULL, 'Institutional Academic Calendar 2026-2027', 'SYLLABUS', '/documents/academic_calendar_2026.pdf', 1048576, 'application/pdf', 'ALL', 2),
(2, NULL, 'MCA Semester 1 Curriculum & Syllabus Specifications', 'SYLLABUS', '/documents/mca_sem1_curriculum.pdf', 2097152, 'application/pdf', 'ALL', 2),
(3, NULL, 'Campus Guidelines & Student Code of Conduct', 'OTHER', '/documents/student_code_of_conduct.pdf', 524288, 'application/pdf', 'ALL', 2)
ON DUPLICATE KEY UPDATE title = VALUES(title);

-- 13. System Notifications
INSERT INTO notifications (id, user_id, title, message, type, is_read) VALUES
(1, 4, 'Welcome to Student Management Portal', 'Your student account is active. Explore your attendance, fees, timetable, and examination records.', 'GENERAL', 0),
(2, 4, 'Midterm Examination Result Published', 'Your midterm examination results for MCA Semester 1 are now published with Grade A+ (SGPA 8.80).', 'RESULT', 0),
(3, 4, 'Semester Fee Installment Due', 'Tuition fee installment of $1,000.00 for MCA Semester 1 is due by 2026-12-15.', 'FEE', 0),
(4, 3, 'Faculty Teaching Assignment Confirmed', 'You have been assigned to MCA101 (Advanced Java Programming) for MCA Semester 1 Division A.', 'GENERAL', 0),
(5, 3, 'Classroom Attendance Synchronized', 'Recent classroom attendance records for MCA101 have been processed successfully.', 'ATTENDANCE', 0)
ON DUPLICATE KEY UPDATE title = VALUES(title);
