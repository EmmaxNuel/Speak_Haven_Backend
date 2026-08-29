package com.speakhaven.service;

import com.speakhaven.dto.AnnouncementResponse;
import com.speakhaven.dto.AttendanceSheetResponse;
import com.speakhaven.dto.ClassLevelResponse;
import com.speakhaven.dto.CreateClassGroupRequest;
import com.speakhaven.dto.CreateFeeRecordRequest;
import com.speakhaven.dto.CreateParentRequest;
import com.speakhaven.dto.CreateStudentRequest;
import com.speakhaven.dto.CreateSubjectRequest;
import com.speakhaven.dto.CreateTeacherRequest;
import com.speakhaven.dto.GradeSheetResponse;
import com.speakhaven.dto.LinkParentRequest;
import com.speakhaven.dto.ParentResponse;
import com.speakhaven.dto.PaymentResponse;
import com.speakhaven.dto.StudentResponse;
import com.speakhaven.dto.SubjectResponse;
import com.speakhaven.dto.TeacherResponse;
import com.speakhaven.dto.UpdateGradeMaxRequest;
import com.speakhaven.entity.Admin;
import com.speakhaven.entity.Announcement;
import com.speakhaven.entity.ClassLevel;
import com.speakhaven.entity.FeeRecord;
import com.speakhaven.entity.GradeSheet;
import com.speakhaven.entity.Parent;
import com.speakhaven.entity.Payment;
import com.speakhaven.entity.Student;
import com.speakhaven.entity.Subject;
import com.speakhaven.entity.Teacher;
import com.speakhaven.exception.BusinessException;
import com.speakhaven.repository.AdminRepository;
import com.speakhaven.repository.AnnouncementRepository;
import com.speakhaven.repository.AttendanceSheetRepository;
import com.speakhaven.repository.ClassLevelRepository;
import com.speakhaven.repository.FeeRecordRepository;
import com.speakhaven.repository.GradeSheetRepository;
import com.speakhaven.repository.ParentRepository;
import com.speakhaven.repository.PaymentRepository;
import com.speakhaven.repository.StudentRepository;
import com.speakhaven.repository.SubjectRepository;
import com.speakhaven.repository.TeacherRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class AdminService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final ResponseMapper mapper;
    private final FeeService feeService;

    private final AdminRepository adminRepository;
    private final StudentRepository studentRepository;
    private final ParentRepository parentRepository;
    private final TeacherRepository teacherRepository;
    private final ClassLevelRepository classLevelRepository;
    private final SubjectRepository subjectRepository;
    private final AnnouncementRepository announcementRepository;
    private final AttendanceSheetRepository attendanceSheetRepository;
    private final FeeRecordRepository feeRecordRepository;
    private final PaymentRepository paymentRepository;
    private final GradeSheetRepository gradeSheetRepository;

    public AdminService(UserService userService, PasswordEncoder passwordEncoder, EmailService emailService,
                        ResponseMapper mapper, FeeService feeService, AdminRepository adminRepository,
                        StudentRepository studentRepository,
                        ParentRepository parentRepository, TeacherRepository teacherRepository,
                        ClassLevelRepository classLevelRepository, SubjectRepository subjectRepository,
                        AnnouncementRepository announcementRepository, AttendanceSheetRepository attendanceSheetRepository,
                        FeeRecordRepository feeRecordRepository, PaymentRepository paymentRepository,
                        GradeSheetRepository gradeSheetRepository) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.mapper = mapper;
        this.feeService = feeService;
        this.adminRepository = adminRepository;
        this.studentRepository = studentRepository;
        this.parentRepository = parentRepository;
        this.teacherRepository = teacherRepository;
        this.classLevelRepository = classLevelRepository;
        this.subjectRepository = subjectRepository;
        this.announcementRepository = announcementRepository;
        this.attendanceSheetRepository = attendanceSheetRepository;
        this.feeRecordRepository = feeRecordRepository;
        this.paymentRepository = paymentRepository;
        this.gradeSheetRepository = gradeSheetRepository;
    }

    @Transactional
    public ClassLevelResponse createClassGroup(CreateClassGroupRequest request) {
        if (classLevelRepository.findByName(request.name()).isPresent()) {
            throw new BusinessException("A class group named '" + request.name() + "' already exists");
        }
        return mapper.toClassLevel(classLevelRepository.save(new ClassLevel(request.name())));
    }

    @Transactional
    public TeacherResponse createTeacherAccount(CreateTeacherRequest request) {
        Teacher teacher = new Teacher();
        teacher.setTeacherName(request.teacherName());
        teacher.setTeacherId(generateLoginId("TCH", teacherRepository::countByTeacherIdStartsWith));
        teacher.setPassword(passwordEncoder.encode(request.password()));
        teacher.setEmail(request.email());
        if (request.classLevelId() != null) {
            teacher.setClassLevelAssigned(findClassLevel(request.classLevelId()));
        }
        teacherRepository.save(teacher);
        emailService.sendLoginCredentials(request.email(), teacher.getTeacherId(), request.password(), "Teacher");
        return mapper.toTeacher(teacher);
    }

    @Transactional
    public ParentResponse createParentAccount(CreateParentRequest request) {
        Parent parent = new Parent();
        parent.setParentId(generateLoginId("PAR", parentRepository::countByParentIdStartsWith));
        parent.setPassword(passwordEncoder.encode(request.password()));
        parent.setEmail(request.email());
        parentRepository.save(parent);
        emailService.sendLoginCredentials(request.email(), parent.getParentId(), request.password(), "Parent");
        return new ParentResponse(parent.getId(), parent.getParentId(), List.of());
    }

    @Transactional
    public StudentResponse createStudentAccount(CreateStudentRequest request) {
        Student student = new Student();
        student.setStudentName(request.studentName());
        student.setRegistrationNumber(generateRegistrationNumber());
        student.setPassword(passwordEncoder.encode(request.password()));
        student.setEmail(request.email());
        student.setDateOfBirth(request.dateOfBirth());
        student.setEnrollmentDate(request.enrollmentDate() == null ? LocalDate.now() : request.enrollmentDate());

        if (request.classLevelId() != null) {
            student.setClassLevel(findClassLevel(request.classLevelId()));
        }
        if (request.parentId() != null) {
            Parent parent = findActiveParent(request.parentId());
            student.setParent(parent);
            parent.getChildren().add(student);
        }
        studentRepository.save(student);
        emailService.sendLoginCredentials(request.email(), student.getRegistrationNumber(), request.password(), "Student");
        return mapper.toStudent(student);
    }

    @Transactional
    public StudentResponse linkParentToStudent(UUID parentId, LinkParentRequest request) {
        Parent parent = findActiveParent(parentId);
        Student student = findActiveStudent(request.studentId());
        if (student.getParent() != null && !student.getParent().getId().equals(parent.getId())) {
            throw new BusinessException("This student is already linked to a different parent");
        }
        student.setParent(parent);
        parent.getChildren().add(student);
        studentRepository.save(student);
        return mapper.toStudent(student);
    }

    @Transactional
    public StudentResponse addStudentToClassGroup(UUID studentId, UUID classLevelId) {
        Student student = findActiveStudent(studentId);
        student.setClassLevel(findClassLevel(classLevelId));
        studentRepository.save(student);
        return mapper.toStudent(student);
    }

    @Transactional
    public void deactivateStudentAccount(UUID studentId) {
        Student student = findActiveStudent(studentId);
        student.setActive(false);
        studentRepository.save(student);
    }

    @Transactional
    public void deactivateParentAccount(UUID parentId) {
        Parent parent = findActiveParent(parentId);
        parent.setActive(false);
        parentRepository.save(parent);
    }

    @Transactional
    public AnnouncementResponse sendAnnouncement(String body) {
        Announcement announcement = new Announcement(currentAdmin(), body);
        return mapper.toAnnouncement(announcementRepository.save(announcement));
    }

    @Transactional(readOnly = true)
    public List<AttendanceSheetResponse> viewAttendance() {
        return attendanceSheetRepository.findAllByOrderByDateDesc().stream()
                .map(mapper::toAttendanceSheet)
                .toList();
    }

    @Transactional
    public PaymentResponse recordPayment(UUID studentId, Float amount, String term) {
        Student student = findActiveStudent(studentId);
        Admin admin = currentAdmin();
        Payment payment = new Payment();
        payment.setStudent(student);
        payment.setAmount(amount);
        payment.setDate(LocalDate.now());
        payment.setTerm(term);
        payment.setProvider("ADMIN");
        payment.setRecordedBy(admin);
        paymentRepository.save(payment);

        Parent parent = student.getParent();
        String receiptEmail = parent == null ? null : parent.getEmail();
        if (receiptEmail != null) {
            Float balance = feeService.balance(student.getId(), term);
            emailService.sendPaymentReceipt(receiptEmail, student.getStudentName(), term, amount, LocalDate.now(), balance);
        }
        return toPaymentResponse(payment);
    }

    @Transactional
    public SubjectResponse createSubject(CreateSubjectRequest request) {
        if (subjectRepository.findBySubjectName(request.subjectName()).isPresent()) {
            throw new BusinessException("Subject '" + request.subjectName() + "' already exists");
        }
        return mapper.toSubject(subjectRepository.save(new Subject(request.subjectName())));
    }

    @Transactional
    public com.speakhaven.dto.FeeRecordResponse createFeeRecord(CreateFeeRecordRequest request) {
        Student student = findActiveStudent(request.studentId());
        if (feeRecordRepository.findByStudentIdAndTerm(student.getId(), request.term()).isPresent()) {
            throw new BusinessException("A fee record already exists for this student and term");
        }
        FeeRecord record = feeRecordRepository.save(new FeeRecord(student, request.term(), request.amountDue()));
        return feeService.toResponse(record);
    }

    @Transactional
    public GradeSheetResponse updateGradeMax(UpdateGradeMaxRequest request) {
        GradeSheet sheet = gradeSheetRepository.findById(request.gradeSheetId())
                .orElseThrow(() -> new BusinessException("Grade sheet not found", HttpStatus.NOT_FOUND));
        sheet.setTestMax(request.testMax());
        sheet.setExamMax(request.examMax());
        return mapper.toGradeSheet(gradeSheetRepository.save(sheet));
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> listStudents() {
        return studentRepository.findAllByIsActiveTrue().stream().map(mapper::toStudent).toList();
    }

    @Transactional(readOnly = true)
    public List<ClassLevelResponse> listClassGroups() {
        return classLevelRepository.findAll().stream().map(mapper::toClassLevel).toList();
    }

    @Transactional(readOnly = true)
    public List<SubjectResponse> listSubjects() {
        return subjectRepository.findAll().stream().map(mapper::toSubject).toList();
    }

    private PaymentResponse toPaymentResponse(Payment p) {
        return new PaymentResponse(p.getId(), p.getStudent().getId(), p.getAmount(), p.getDate(),
                p.getTerm(), p.getProvider(), p.getProviderReference(),
                p.getRecordedBy() == null ? null : p.getRecordedBy().getId());
    }

    private Admin currentAdmin() {
        if (userService.currentUser() instanceof Admin admin) {
            return admin;
        }
        throw new BusinessException("Only an admin can perform this action", HttpStatus.FORBIDDEN);
    }

    private Student findActiveStudent(UUID id) {
        return studentRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new BusinessException("Active student not found", HttpStatus.NOT_FOUND));
    }

    private Parent findActiveParent(UUID id) {
        return parentRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new BusinessException("Active parent not found", HttpStatus.NOT_FOUND));
    }

    private ClassLevel findClassLevel(UUID id) {
        return classLevelRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Class group not found", HttpStatus.NOT_FOUND));
    }

    /**
     * Human-readable student login identifier, e.g. "SPK20260001". The number is
     * purely a login/display convenience — every downstream check still uses the
     * real UUID inherited from User.
     */
    private String generateRegistrationNumber() {
        String prefix = "SPK" + LocalDate.now().getYear();
        long sequence = studentRepository.countByRegistrationNumberStartsWith(prefix) + 1;
        return prefix + String.format("%04d", sequence);
    }

    /**
     * Human-friendly login id for Admin/Teacher/Parent, e.g. "ADM0001", "TCH0001",
     * "PAR0001". Same pattern as the student registration number — a unique
     * sequenced prefix that is purely a login/display convenience. The real UUID
     * (inherited from User) stays the internal key used downstream.
     */
    private String generateLoginId(String prefix, java.util.function.ToLongFunction<String> counter) {
        long sequence = counter.applyAsLong(prefix) + 1;
        return prefix + String.format("%04d", sequence);
    }
}