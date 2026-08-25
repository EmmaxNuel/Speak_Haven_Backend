package com.speakhaven.service;

import com.speakhaven.dto.AttendanceSheetResponse;
import com.speakhaven.dto.CreateTimeTableRequest;
import com.speakhaven.dto.GradeEntryRequest;
import com.speakhaven.dto.GradeSheetResponse;
import com.speakhaven.dto.MarkAttendanceRequest;
import com.speakhaven.dto.MessageResponse;
import com.speakhaven.dto.ReportCardResponse;
import com.speakhaven.dto.SendMessageRequest;
import com.speakhaven.dto.StudentResponse;
import com.speakhaven.dto.SubjectResponse;
import com.speakhaven.dto.TeacherResponse;
import com.speakhaven.dto.TimeTableResponse;
import com.speakhaven.entity.AttendanceEntry;
import com.speakhaven.entity.AttendanceSheet;
import com.speakhaven.entity.ClassLevel;
import com.speakhaven.entity.GradeSheet;
import com.speakhaven.entity.Message;
import com.speakhaven.entity.Student;
import com.speakhaven.entity.Subject;
import com.speakhaven.entity.Teacher;
import com.speakhaven.entity.TimeTable;
import com.speakhaven.entity.TimetableEntry;
import com.speakhaven.entity.User;
import com.speakhaven.exception.BusinessException;
import com.speakhaven.repository.AttendanceSheetRepository;
import com.speakhaven.repository.ClassLevelRepository;
import com.speakhaven.repository.GradeSheetRepository;
import com.speakhaven.repository.MessageRepository;
import com.speakhaven.repository.StudentRepository;
import com.speakhaven.repository.SubjectRepository;
import com.speakhaven.repository.TeacherRepository;
import com.speakhaven.repository.TimeTableRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class TeacherService {

    private static final Set<String> VALID_STATUSES = Set.of("present", "late", "absent");

    private final UserService userService;
    private final ResponseMapper mapper;

    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final ClassLevelRepository classLevelRepository;
    private final AttendanceSheetRepository attendanceSheetRepository;
    private final GradeSheetRepository gradeSheetRepository;
    private final MessageRepository messageRepository;
    private final TimeTableRepository timeTableRepository;

    public TeacherService(UserService userService, ResponseMapper mapper, TeacherRepository teacherRepository,
                          StudentRepository studentRepository, SubjectRepository subjectRepository,
                          ClassLevelRepository classLevelRepository,
                          AttendanceSheetRepository attendanceSheetRepository, GradeSheetRepository gradeSheetRepository,
                          MessageRepository messageRepository, TimeTableRepository timeTableRepository) {
        this.userService = userService;
        this.mapper = mapper;
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.classLevelRepository = classLevelRepository;
        this.attendanceSheetRepository = attendanceSheetRepository;
        this.gradeSheetRepository = gradeSheetRepository;
        this.messageRepository = messageRepository;
        this.timeTableRepository = timeTableRepository;
    }

    @Transactional(readOnly = true)
    public TeacherResponse myProfile() {
        return mapper.toTeacher(currentTeacher());
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> myClassStudents() {
        Teacher teacher = currentTeacher();
        if (teacher.getClassLevelAssigned() == null) {
            throw new BusinessException("No class group is assigned to you yet", HttpStatus.BAD_REQUEST);
        }
        return studentRepository.findByClassLevelIdAndIsActiveTrue(teacher.getClassLevelAssigned().getId())
                .stream()
                .map(mapper::toStudent)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SubjectResponse> listSubjects() {
        return subjectRepository.findAll().stream().map(mapper::toSubject).toList();
    }

    @Transactional
    public MessageResponse sendMessage(SendMessageRequest request) {
        Message message = new Message(currentTeacher(), findClassLevel(request.classLevelId()), request.body());
        return mapper.toMessage(messageRepository.save(message));
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> viewMessages() {
        Teacher teacher = currentTeacher();
        if (teacher.getClassLevelAssigned() == null) {
            throw new BusinessException("No class group is assigned to you yet", HttpStatus.BAD_REQUEST);
        }
        return messageRepository.findByClassLevelIdOrderBySentAtDesc(teacher.getClassLevelAssigned().getId()).stream()
                .sorted(java.util.Comparator.comparing(Message::getSentAt))
                .map(mapper::toMessage)
                .toList();
    }

    @Transactional
    public AttendanceSheetResponse updateAttendance(MarkAttendanceRequest request) {
        ClassLevel classLevel = findClassLevel(request.classLevelId());
        AttendanceSheet sheet = attendanceSheetRepository.findByClassLevelIdAndDate(classLevel.getId(), request.date())
                .orElseGet(() -> {
                    AttendanceSheet created = new AttendanceSheet();
                    created.setClassLevel(classLevel);
                    created.setDate(request.date());
                    return created;
                });

        if (request.entries() == null || request.entries().isEmpty()) {
            throw new BusinessException("Provide at least one attendance entry");
        }
        for (var entryRequest : request.entries()) {
            Student student = findActiveStudent(entryRequest.studentId());
            if (student.getClassLevel() == null || !classLevel.getId().equals(student.getClassLevel().getId())) {
                throw new BusinessException("Student " + student.getStudentName() + " is not in this class group");
            }
            String status = entryRequest.status().toLowerCase();
            if (!VALID_STATUSES.contains(status)) {
                throw new BusinessException("Invalid attendance status '" + entryRequest.status() + "'. Use present, late or absent");
            }
            sheet.markAttendance(student.getId(), status);
        }
        return mapper.toAttendanceSheet(attendanceSheetRepository.save(sheet));
    }

    @Transactional(readOnly = true)
    public List<AttendanceSheetResponse> viewAttendance() {
        Teacher teacher = currentTeacher();
        List<AttendanceSheet> sheets;
        if (teacher.getClassLevelAssigned() != null) {
            sheets = attendanceSheetRepository.findByClassLevelIdOrderByDateDesc(teacher.getClassLevelAssigned().getId());
        } else {
            sheets = attendanceSheetRepository.findAllByOrderByDateDesc();
        }
        return sheets.stream().map(mapper::toAttendanceSheet).toList();
    }

    @Transactional
    public GradeSheetResponse uploadAssignment(GradeEntryRequest request) {
        Student student = findActiveStudent(request.studentId());
        Subject subject = findSubject(request.subjectId());

        GradeSheet sheet = gradeSheetRepository
                .findByStudentIdAndSubjectIdAndSemesterAndAcademicYear(student.getId(), subject.getId(),
                        request.semester(), request.academicYear())
                .orElseGet(() -> {
                    GradeSheet created = new GradeSheet();
                    created.setStudent(student);
                    created.setSubject(subject);
                    created.setSemester(request.semester());
                    created.setAcademicYear(request.academicYear());
                    return created;
                });

        sheet.setTestScore(request.testScore() == null ? 0f : request.testScore());
        sheet.setExamScore(request.examScore() == null ? 0f : request.examScore());
        if (request.testMax() != null) {
            sheet.setTestMax(request.testMax());
        }
        if (request.examMax() != null) {
            sheet.setExamMax(request.examMax());
        }
        sheet.setTeacherComment(request.teacherComment());
        return mapper.toGradeSheet(gradeSheetRepository.save(sheet));
    }

    @Transactional(readOnly = true)
    public ReportCardResponse generateStudentReportCard(UUID studentId, String semester, String academicYear) {
        Student student = findActiveStudent(studentId);
        List<GradeSheet> sheets = (semester == null || academicYear == null)
                ? gradeSheetRepository.findByStudentId(student.getId())
                : gradeSheetRepository.findByStudentIdAndSemesterAndAcademicYear(student.getId(), semester, academicYear);

        List<GradeSheetResponse> grades = sheets.stream().map(mapper::toGradeSheet).toList();
        float total = (float) sheets.stream().mapToDouble(GradeSheet::calculateTotal).sum();
        float obtainable = sheets.size() * 100f;
        float average = sheets.isEmpty() ? 0f : total / sheets.size();

        return new ReportCardResponse(student.getId(), student.getStudentName(),
                student.getClassLevel() == null ? null : student.getClassLevel().getName(),
                semester, academicYear, average, obtainable, grades);
    }

    @Transactional
    public TimeTableResponse updateTimeTable(CreateTimeTableRequest request) {
        ClassLevel classLevel = findClassLevel(request.classLevelId());
        TimeTable table = timeTableRepository.findByClassLevelId(classLevel.getId())
                .orElseGet(() -> new TimeTable(classLevel));

        List<TimetableEntry> entries = request.entries().stream()
                .map(e -> new TimetableEntry(e.subjectId(), e.teacherId(), e.startTime(), e.endTime()))
                .toList();
        table.getEntries().clear();
        table.getEntries().addAll(entries);
        return mapper.toTimeTable(timeTableRepository.save(table));
    }

    private Teacher currentTeacher() {
        User user = userService.currentUser();
        if (user instanceof Teacher teacher) {
            return teacher;
        }
        throw new BusinessException("Only a teacher can perform this action", HttpStatus.FORBIDDEN);
    }

    private Student findActiveStudent(UUID id) {
        return studentRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new BusinessException("Active student not found", HttpStatus.NOT_FOUND));
    }

    private Subject findSubject(UUID id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Subject not found", HttpStatus.NOT_FOUND));
    }

    private ClassLevel findClassLevel(UUID id) {
        return classLevelRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Class group not found", HttpStatus.NOT_FOUND));
    }
}