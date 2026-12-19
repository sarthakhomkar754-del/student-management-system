package com.sms.config;

import com.sms.entity.*;
import com.sms.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;
    private final ClassBatchRepository classBatchRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final TeacherSubjectRepository teacherSubjectRepository;
    private final StudentRepository studentRepository;
    private final StudentSubjectRepository studentSubjectRepository;
    private final TimetableRepository timetableRepository;
    private final AttendanceRepository attendanceRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final FeeStructureRepository feeStructureRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final FeePaymentRepository feePaymentRepository;
    private final ExamRepository examRepository;
    private final ExamSubjectRepository examSubjectRepository;
    private final MarkRepository markRepository;
    private final ResultRepository resultRepository;
    private final DocumentRepository documentRepository;
    private final NotificationRepository notificationRepository;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Initializing system roles and default seed users...");

        // 1. Seed Roles
        List<String> roleNames = Arrays.asList(
                "ROLE_SUPER_ADMIN",
                "ROLE_ADMIN",
                "ROLE_TEACHER",
                "ROLE_STUDENT"
        );

        for (String roleName : roleNames) {
            if (!roleRepository.existsByName(roleName)) {
                Role role = Role.builder()
                        .name(roleName)
                        .description(getRoleDescription(roleName))
                        .build();
                roleRepository.save(role);
                log.info("Created role: {}", roleName);
            }
        }

        // 2. Seed Default Development Users
        User superAdmin = seedUserIfMissing("superadmin", "superadmin@example.com", "Admin@123", "ROLE_SUPER_ADMIN", "Super", "Admin");
        User admin = seedUserIfMissing("admin", "admin@example.com", "Admin@123", "ROLE_ADMIN", "System", "Admin");
        User teacherUser = seedUserIfMissing("teacher", "teacher@example.com", "Teacher@123", "ROLE_TEACHER", "Prof. John", "Smith");
        User studentUser = seedUserIfMissing("student", "student@example.com", "Student@123", "ROLE_STUDENT", "Sarthak", "Homkar");

        // 3. Seed Departments
        Department csDept = seedDepartmentIfMissing("CS", "Computer Science & Engineering", "Department of Computer Science & Engineering", admin);
        Department itDept = seedDepartmentIfMissing("IT", "Information Technology", "Department of Information Technology", admin);

        // 4. Seed Course
        Course mcaCourse = seedCourseIfMissing("MCA", "Master of Computer Applications", "Postgraduate 2-year Computer Applications Program", csDept, 2, 4);

        // 5. Seed ClassBatch
        ClassBatch mcaClass = seedClassBatchIfMissing(mcaCourse, "2026-2028", 1, "A", "1", teacherUser, "Lab 101", 60);

        // 6. Seed Subjects
        Subject mca101 = seedSubjectIfMissing(mcaCourse, "MCA101", "Advanced Java Programming", 1, 4, 100, 40, Subject.SubjectType.THEORY);
        Subject mca102 = seedSubjectIfMissing(mcaCourse, "MCA102", "Database Management Systems", 1, 4, 100, 40, Subject.SubjectType.THEORY);
        Subject mca103 = seedSubjectIfMissing(mcaCourse, "MCA103", "Web Technologies & Frameworks", 1, 4, 100, 40, Subject.SubjectType.THEORY);
        Subject mca104 = seedSubjectIfMissing(mcaCourse, "MCA104", "Cloud Computing Architecture", 1, 3, 100, 40, Subject.SubjectType.THEORY);
        Subject mca105 = seedSubjectIfMissing(mcaCourse, "MCA105", "Enterprise Java Lab", 1, 2, 50, 20, Subject.SubjectType.PRACTICAL);

        // 7. Seed Teacher Entity Profile
        Teacher teacher = seedTeacherProfile(teacherUser, "EMP2026001", csDept, "Ph.D. in Computer Science", "Enterprise Systems & Cloud Computing", LocalDate.of(2021, 7, 1));
        if (teacher != null && mcaClass != null && mca101 != null) {
            seedTeacherSubjectIfMissing(teacher, mca101, mcaClass, "2026-2028");
        }

        // 8. Seed Timetable
        if (teacher != null && mcaClass != null && mca101 != null && mca102 != null) {
            seedTimetableEntries(mcaClass, teacher, mca101, mca102, mca103);
        }

        // 9. Seed Student Entity Profile
        Student student = seedStudentProfile(studentUser, "STU2026001", csDept, mcaCourse, mcaClass, 1,
                LocalDate.of(2026, 8, 1), LocalDate.of(2002, 5, 15), Student.Gender.MALE, "O+",
                "123 University Campus Road", "Mumbai", "Maharashtra", "400001");

        // 10. Enroll Student in Subjects
        if (student != null) {
            for (Subject sub : Arrays.asList(mca101, mca102, mca103, mca104, mca105)) {
                if (sub != null) {
                    seedStudentSubjectIfMissing(student, sub, "2026-2028", 1);
                }
            }
        }

        // 11. Seed Attendance & Records
        if (student != null && teacher != null && mcaClass != null && mca101 != null) {
            seedAttendanceAndRecords(mcaClass, mca101, teacher, student);
        }

        // 12. Seed Fee Structure & Student Fee
        if (student != null && mcaCourse != null && admin != null) {
            seedFeeStructureAndStudentFee(mcaCourse, student, admin);
        }

        // 13. Seed Midterm Exam, Marks & Published Result
        if (student != null && teacher != null && mcaCourse != null && mcaClass != null && mca101 != null && admin != null) {
            seedExamAndResult(mcaCourse, mcaClass, mca101, student, teacher, admin);
        }

        // 14. Seed Institutional Documents
        if (admin != null) {
            seedDocuments(admin);
        }

        // 15. Seed Notifications
        seedNotifications(studentUser, teacherUser);

        log.info("Data initialization check completed successfully.");
    }

    private User seedUserIfMissing(String username, String email, String rawPassword, String roleName, String firstName, String lastName) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            user = userRepository.findByUsername(username).orElse(null);
        }
        if (user == null) {
            Role role = roleRepository.findByName(roleName).orElse(null);
            if (role != null) {
                user = User.builder()
                        .username(username)
                        .email(email)
                        .password(passwordEncoder.encode(rawPassword))
                        .role(role)
                        .firstName(firstName)
                        .lastName(lastName)
                        .status(User.UserStatus.ACTIVE)
                        .phone("+91 9876543210")
                        .build();
                user = userRepository.save(user);
                log.info("Seeded default account: {} [{}] with role {}", email, username, roleName);
            }
        }
        return user;
    }

    private Department seedDepartmentIfMissing(String code, String name, String description, User headUser) {
        Department dept = departmentRepository.findByCode(code).orElse(null);
        if (dept == null) {
            dept = Department.builder()
                    .code(code)
                    .name(name)
                    .description(description)
                    .headUser(headUser)
                    .status(Department.DepartmentStatus.ACTIVE)
                    .build();
            dept = departmentRepository.save(dept);
            log.info("Seeded department: {} - {}", code, name);
        }
        return dept;
    }

    private Course seedCourseIfMissing(String code, String name, String description, Department dept, int durationYears, int totalSemesters) {
        Course course = courseRepository.findByCode(code).orElse(null);
        if (course == null && dept != null) {
            course = Course.builder()
                    .code(code)
                    .name(name)
                    .description(description)
                    .department(dept)
                    .durationYears(durationYears)
                    .totalSemesters(totalSemesters)
                    .status(Course.CourseStatus.ACTIVE)
                    .build();
            course = courseRepository.save(course);
            log.info("Seeded course: {} - {}", code, name);
        }
        return course;
    }

    private ClassBatch seedClassBatchIfMissing(Course course, String academicYear, int semester, String division, String section, User classTeacher, String roomNumber, int maxCapacity) {
        if (course == null) return null;
        List<ClassBatch> existing = classBatchRepository.findByCourseIdAndSemester(course.getId(), semester);
        for (ClassBatch cb : existing) {
            if (cb.getDivision().equalsIgnoreCase(division) && cb.getAcademicYear().equalsIgnoreCase(academicYear)) {
                return cb;
            }
        }
        ClassBatch cb = ClassBatch.builder()
                .course(course)
                .academicYear(academicYear)
                .semester(semester)
                .division(division)
                .section(section)
                .classTeacher(classTeacher)
                .roomNumber(roomNumber)
                .maxCapacity(maxCapacity)
                .status(ClassBatch.ClassStatus.ACTIVE)
                .build();
        cb = classBatchRepository.save(cb);
        log.info("Seeded class batch: {} Sem {} Div {}", course.getCode(), semester, division);
        return cb;
    }

    private Subject seedSubjectIfMissing(Course course, String code, String name, int semester, int credits, int maxMarks, int passingMarks, Subject.SubjectType type) {
        if (course == null) return null;
        Subject subject = subjectRepository.findByCode(code).orElse(null);
        if (subject == null) {
            subject = Subject.builder()
                    .course(course)
                    .code(code)
                    .name(name)
                    .semester(semester)
                    .credits(credits)
                    .maxMarks(maxMarks)
                    .passingMarks(passingMarks)
                    .type(type)
                    .status(Subject.SubjectStatus.ACTIVE)
                    .build();
            subject = subjectRepository.save(subject);
            log.info("Seeded subject: {} - {}", code, name);
        }
        return subject;
    }

    private Teacher seedTeacherProfile(User user, String employeeId, Department dept, String qualification, String specialization, LocalDate joiningDate) {
        if (user == null || dept == null) return null;
        Teacher teacher = teacherRepository.findByUserId(user.getId()).orElse(null);
        if (teacher == null) {
            teacher = teacherRepository.findByEmployeeId(employeeId).orElse(null);
        }
        if (teacher == null) {
            teacher = Teacher.builder()
                    .user(user)
                    .employeeId(employeeId)
                    .department(dept)
                    .qualification(qualification)
                    .specialization(specialization)
                    .joiningDate(joiningDate)
                    .status(Teacher.TeacherStatus.ACTIVE)
                    .build();
            teacher = teacherRepository.save(teacher);
            log.info("Seeded Teacher profile for user {} with Employee ID {}", user.getEmail(), employeeId);
        }
        return teacher;
    }

    private void seedTeacherSubjectIfMissing(Teacher teacher, Subject subject, ClassBatch classBatch, String academicYear) {
        boolean exists = teacherSubjectRepository.existsByTeacherIdAndSubjectIdAndClassBatchId(teacher.getId(), subject.getId(), classBatch.getId());
        if (!exists) {
            TeacherSubject ts = TeacherSubject.builder()
                    .teacher(teacher)
                    .subject(subject)
                    .classBatch(classBatch)
                    .academicYear(academicYear)
                    .build();
            teacherSubjectRepository.save(ts);
            log.info("Assigned Teacher {} to Subject {} in Class {}", teacher.getEmployeeId(), subject.getCode(), classBatch.getDisplayName());
        }
    }

    private void seedTimetableEntries(ClassBatch classBatch, Teacher teacher, Subject sub1, Subject sub2, Subject sub3) {
        List<Timetable> existing = timetableRepository.findByClassBatchId(classBatch.getId());
        if (existing.isEmpty()) {
            Timetable t1 = Timetable.builder()
                    .classBatch(classBatch)
                    .teacher(teacher)
                    .subject(sub1)
                    .dayOfWeek(DayOfWeek.MONDAY)
                    .startTime(LocalTime.of(9, 30))
                    .endTime(LocalTime.of(11, 30))
                    .roomNumber("Lab 101")
                    .academicYear("2026-2028")
                    .build();
            timetableRepository.save(t1);

            Timetable t2 = Timetable.builder()
                    .classBatch(classBatch)
                    .teacher(teacher)
                    .subject(sub2)
                    .dayOfWeek(DayOfWeek.TUESDAY)
                    .startTime(LocalTime.of(10, 0))
                    .endTime(LocalTime.of(12, 0))
                    .roomNumber("Room 204")
                    .academicYear("2026-2028")
                    .build();
            timetableRepository.save(t2);

            if (sub3 != null) {
                Timetable t3 = Timetable.builder()
                        .classBatch(classBatch)
                        .teacher(teacher)
                        .subject(sub3)
                        .dayOfWeek(DayOfWeek.WEDNESDAY)
                        .startTime(LocalTime.of(14, 0))
                        .endTime(LocalTime.of(16, 0))
                        .roomNumber("Lab 102")
                        .academicYear("2026-2028")
                        .build();
                timetableRepository.save(t3);
            }
            log.info("Seeded Timetable schedules for class {}", classBatch.getDisplayName());
        }
    }

    private Student seedStudentProfile(User user, String studentIdNumber, Department dept, Course course, ClassBatch classBatch,
                                       int currentSemester, LocalDate admissionDate, LocalDate dob, Student.Gender gender,
                                       String bloodGroup, String address, String city, String state, String postalCode) {
        if (user == null || dept == null || course == null) return null;
        Student student = studentRepository.findByUserId(user.getId()).orElse(null);
        if (student == null) {
            student = studentRepository.findByStudentIdNumber(studentIdNumber).orElse(null);
        }
        if (student == null) {
            student = Student.builder()
                    .user(user)
                    .studentIdNumber(studentIdNumber)
                    .department(dept)
                    .course(course)
                    .classBatch(classBatch)
                    .currentSemester(currentSemester)
                    .admissionDate(admissionDate)
                    .dateOfBirth(dob)
                    .gender(gender)
                    .bloodGroup(bloodGroup)
                    .address(address)
                    .city(city)
                    .state(state)
                    .postalCode(postalCode)
                    .emergencyContactName("Parent Contact")
                    .emergencyContactPhone("+91 9876543211")
                    .status(Student.StudentStatus.ACTIVE)
                    .build();
            student = studentRepository.save(student);
            log.info("Seeded Student profile for user {} with Student ID {}", user.getEmail(), studentIdNumber);
        }
        return student;
    }

    private void seedStudentSubjectIfMissing(Student student, Subject subject, String academicYear, int semester) {
        boolean exists = studentSubjectRepository.existsByStudentIdAndSubjectId(student.getId(), subject.getId());
        if (!exists) {
            StudentSubject ss = StudentSubject.builder()
                    .student(student)
                    .subject(subject)
                    .academicYear(academicYear)
                    .semester(semester)
                    .status(StudentSubject.EnrollmentStatus.ENROLLED)
                    .build();
            studentSubjectRepository.save(ss);
            log.info("Enrolled student {} in subject {}", student.getStudentIdNumber(), subject.getCode());
        }
    }

    private void seedAttendanceAndRecords(ClassBatch classBatch, Subject subject, Teacher teacher, Student student) {
        LocalDate today = LocalDate.now();
        LocalDate d1 = today.minusDays(5);
        LocalDate d2 = today.minusDays(3);
        LocalDate d3 = today.minusDays(1);

        seedAttendanceSession(classBatch, subject, teacher, student, d1, AttendanceRecord.AttendanceStatus.PRESENT, "Attended full lecture");
        seedAttendanceSession(classBatch, subject, teacher, student, d2, AttendanceRecord.AttendanceStatus.PRESENT, "Active participation");
        seedAttendanceSession(classBatch, subject, teacher, student, d3, AttendanceRecord.AttendanceStatus.LATE, "Arrived 10 mins late with permission");
    }

    private void seedAttendanceSession(ClassBatch classBatch, Subject subject, Teacher teacher, Student student, LocalDate date,
                                       AttendanceRecord.AttendanceStatus status, String remarks) {
        Attendance attendance = attendanceRepository.findByClassBatchIdAndSubjectIdAndAttendanceDate(classBatch.getId(), subject.getId(), date).orElse(null);
        if (attendance == null) {
            attendance = Attendance.builder()
                    .classBatch(classBatch)
                    .subject(subject)
                    .teacher(teacher)
                    .attendanceDate(date)
                    .notes("Regular Classroom Session - Lecture")
                    .build();
            attendance = attendanceRepository.save(attendance);
        }

        AttendanceRecord record = attendanceRecordRepository.findByAttendanceIdAndStudentId(attendance.getId(), student.getId()).orElse(null);
        if (record == null) {
            record = AttendanceRecord.builder()
                    .attendance(attendance)
                    .student(student)
                    .status(status)
                    .remarks(remarks)
                    .build();
            attendanceRecordRepository.save(record);
            log.info("Seeded attendance for student {} on {}: {}", student.getStudentIdNumber(), date, status);
        }
    }

    private void seedFeeStructureAndStudentFee(Course course, Student student, User admin) {
        List<FeeStructure> structures = feeStructureRepository.findByCourseIdAndSemester(course.getId(), 1);
        FeeStructure structure;
        if (structures.isEmpty()) {
            structure = FeeStructure.builder()
                    .course(course)
                    .academicYear("2026-2028")
                    .semester(1)
                    .title("MCA Semester 1 Tuition & Laboratory Fee")
                    .totalAmount(new BigDecimal("2500.00"))
                    .dueDate(LocalDate.of(2026, 12, 15))
                    .description("Tuition, Computer Lab access, and University Library subscription")
                    .build();
            structure = feeStructureRepository.save(structure);
            log.info("Seeded FeeStructure: {}", structure.getTitle());
        } else {
            structure = structures.get(0);
        }

        StudentFee studentFee = studentFeeRepository.findByStudentIdAndFeeStructureId(student.getId(), structure.getId()).orElse(null);
        if (studentFee == null) {
            studentFee = StudentFee.builder()
                    .student(student)
                    .feeStructure(structure)
                    .totalAmount(new BigDecimal("2500.00"))
                    .paidAmount(new BigDecimal("1500.00"))
                    .pendingAmount(new BigDecimal("1000.00"))
                    .status(StudentFee.FeeStatus.PARTIAL)
                    .build();
            studentFee = studentFeeRepository.save(studentFee);

            // Record initial partial payment
            FeePayment payment = FeePayment.builder()
                    .studentFee(studentFee)
                    .receiptNumber("REC-2026-00109")
                    .amountPaid(new BigDecimal("1500.00"))
                    .paymentDate(LocalDate.now().minusDays(15))
                    .paymentMode(FeePayment.PaymentMode.ONLINE)
                    .transactionReference("TXN9872134510")
                    .remarks("Initial installment payment via Razorpay Gateway")
                    .recordedBy(admin)
                    .build();
            feePaymentRepository.save(payment);
            log.info("Seeded StudentFee & payment for student {}", student.getStudentIdNumber());
        }
    }

    private void seedExamAndResult(Course course, ClassBatch classBatch, Subject subject, Student student, Teacher teacher, User admin) {
        List<Exam> exams = examRepository.findByCourseIdAndSemester(course.getId(), 1);
        Exam exam;
        if (exams.isEmpty()) {
            exam = Exam.builder()
                    .title("MCA Semester 1 Midterm Examinations 2026")
                    .examType(Exam.ExamType.MIDTERM)
                    .course(course)
                    .classBatch(classBatch)
                    .semester(1)
                    .academicYear("2026-2028")
                    .startDate(LocalDate.of(2026, 10, 10))
                    .endDate(LocalDate.of(2026, 10, 20))
                    .isPublished(true)
                    .createdBy(admin)
                    .build();
            exam = examRepository.save(exam);
            log.info("Seeded Exam: {}", exam.getTitle());
        } else {
            exam = exams.get(0);
        }

        final Long examId = exam.getId();
        final Long subjectId = subject.getId();
        ExamSubject es = examSubjectRepository.findAll().stream()
                .filter(item -> item.getExam().getId().equals(examId) && item.getSubject().getId().equals(subjectId))
                .findFirst().orElse(null);

        if (es == null) {
            es = ExamSubject.builder()
                    .exam(exam)
                    .subject(subject)
                    .examDate(LocalDate.of(2026, 10, 12))
                    .startTime(LocalTime.of(10, 0))
                    .endTime(LocalTime.of(12, 0))
                    .roomNumber("Exam Hall A")
                    .maxMarks(100)
                    .passingMarks(40)
                    .build();
            es = examSubjectRepository.save(es);
        }

        Mark mark = markRepository.findByExamSubjectIdAndStudentId(es.getId(), student.getId()).orElse(null);
        if (mark == null) {
            mark = Mark.builder()
                    .examSubject(es)
                    .student(student)
                    .teacher(teacher)
                    .marksObtained(new BigDecimal("88.00"))
                    .isAbsent(false)
                    .remarks("Excellent analytical and coding skills")
                    .build();
            markRepository.save(mark);
        }

        Result result = resultRepository.findByExamIdAndStudentId(exam.getId(), student.getId()).orElse(null);
        if (result == null) {
            result = Result.builder()
                    .exam(exam)
                    .student(student)
                    .totalMaxMarks(new BigDecimal("100.00"))
                    .totalMarksObtained(new BigDecimal("88.00"))
                    .percentage(new BigDecimal("88.00"))
                    .gpa(new BigDecimal("8.80"))
                    .grade("A+")
                    .status(Result.ResultStatus.PASS)
                    .isPublished(true)
                    .publishedDate(LocalDateTime.now().minusDays(5))
                    .publishedBy(admin)
                    .build();
            resultRepository.save(result);
            log.info("Seeded Published Exam Result for student {}", student.getStudentIdNumber());
        }
    }

    private void seedDocuments(User admin) {
        if (documentRepository.count() == 0) {
            Document doc1 = Document.builder()
                    .title("Institutional Academic Calendar 2026-2027")
                    .documentType(Document.DocumentType.SYLLABUS)
                    .filePath("/documents/academic_calendar_2026.pdf")
                    .fileSize(1048576L)
                    .fileType("application/pdf")
                    .accessRole(Document.AccessRole.ALL)
                    .uploadedBy(admin)
                    .build();
            documentRepository.save(doc1);

            Document doc2 = Document.builder()
                    .title("MCA Semester 1 Curriculum & Syllabus Specifications")
                    .documentType(Document.DocumentType.SYLLABUS)
                    .filePath("/documents/mca_sem1_curriculum.pdf")
                    .fileSize(2097152L)
                    .fileType("application/pdf")
                    .accessRole(Document.AccessRole.ALL)
                    .uploadedBy(admin)
                    .build();
            documentRepository.save(doc2);

            Document doc3 = Document.builder()
                    .title("Campus Guidelines & Student Code of Conduct")
                    .documentType(Document.DocumentType.OTHER)
                    .filePath("/documents/student_code_of_conduct.pdf")
                    .fileSize(524288L)
                    .fileType("application/pdf")
                    .accessRole(Document.AccessRole.ALL)
                    .uploadedBy(admin)
                    .build();
            documentRepository.save(doc3);
            log.info("Seeded 3 Institutional Documents");
        }
    }

    private void seedNotifications(User studentUser, User teacherUser) {
        if (studentUser != null && notificationRepository.countByUserIdAndIsReadFalse(studentUser.getId()) == 0) {
            Notification n1 = Notification.builder()
                    .user(studentUser)
                    .title("Welcome to Student Management Portal")
                    .message("Your student account is active. Explore your attendance, fees, timetable, and examination records.")
                    .type(Notification.NotificationType.GENERAL)
                    .isRead(false)
                    .build();
            notificationRepository.save(n1);

            Notification n2 = Notification.builder()
                    .user(studentUser)
                    .title("Midterm Examination Result Published")
                    .message("Your midterm examination results for MCA Semester 1 are now published with Grade A+ (SGPA 8.80).")
                    .type(Notification.NotificationType.RESULT)
                    .isRead(false)
                    .build();
            notificationRepository.save(n2);

            Notification n3 = Notification.builder()
                    .user(studentUser)
                    .title("Semester Fee Installment Due")
                    .message("Tuition fee installment of $1,000.00 for MCA Semester 1 is due by 2026-12-15.")
                    .type(Notification.NotificationType.FEE)
                    .isRead(false)
                    .build();
            notificationRepository.save(n3);
        }

        if (teacherUser != null && notificationRepository.countByUserIdAndIsReadFalse(teacherUser.getId()) == 0) {
            Notification nt1 = Notification.builder()
                    .user(teacherUser)
                    .title("Faculty Teaching Assignment Confirmed")
                    .message("You have been assigned to MCA101 (Advanced Java Programming) for MCA Semester 1 Division A.")
                    .type(Notification.NotificationType.GENERAL)
                    .isRead(false)
                    .build();
            notificationRepository.save(nt1);

            Notification nt2 = Notification.builder()
                    .user(teacherUser)
                    .title("Classroom Attendance Synchronized")
                    .message("Recent classroom attendance records for MCA101 have been processed successfully.")
                    .type(Notification.NotificationType.ATTENDANCE)
                    .isRead(false)
                    .build();
            notificationRepository.save(nt2);
        }
    }

    private String getRoleDescription(String roleName) {
        return switch (roleName) {
            case "ROLE_SUPER_ADMIN" -> "Institutional Super Administrator with full system control";
            case "ROLE_ADMIN" -> "Administrator managing courses, students, teachers, and exams";
            case "ROLE_TEACHER" -> "Faculty member managing classes, attendance, marks, and assignments";
            case "ROLE_STUDENT" -> "Enrolled student accessing personal academic records and timetable";
            default -> "System role";
        };
    }
}
