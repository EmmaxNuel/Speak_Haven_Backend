package com.speakhaven.service;

import com.speakhaven.dto.AnnouncementResponse;
import com.speakhaven.dto.AttendanceSheetResponse;
import com.speakhaven.dto.FeeRecordResponse;
import com.speakhaven.dto.GradeSheetResponse;
import com.speakhaven.dto.MessageResponse;
import com.speakhaven.dto.ReportCardResponse;
import com.speakhaven.dto.SendMessageRequest;
import com.speakhaven.dto.StudentResponse;
import com.speakhaven.dto.TimeTableResponse;
import com.speakhaven.entity.Announcement;
import com.speakhaven.entity.AttendanceSheet;
import com.speakhaven.entity.ClassLevel;
import com.speakhaven.entity.Message;
import com.speakhaven.entity.Parent;
import com.speakhaven.entity.Student;
import com.speakhaven.entity.TimeTable;
import com.speakhaven.entity.User;
import com.speakhaven.exception.BusinessException;
import com.speakhaven.repository.AnnouncementRepository;
import com.speakhaven.repository.AttendanceSheetRepository;
import com.speakhaven.repository.ClassLevelRepository;
import com.speakhaven.repository.GradeSheetRepository;
import com.speakhaven.repository.MessageRepository;
import com.speakhaven.repository.StudentRepository;
import com.speakhaven.repository.TimeTableRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Shared portal logic for Students and Parents. Both actors have identical
 * permissions; the only difference is which students each may access - a
 * parent may see linked children only (multi-child select screen), a student
 * may see themselves. Every student-scoped method goes through
 * {@link StudentAccessGuard}.
 */
@Service
public class FamilyPortalService {

    private final UserService userService;
    private final StudentAccessGuard accessGuard;
    private final ResponseMapper mapper;
    private final FeeService feeService;

    private final StudentRepository studentRepository;
    private final ClassLevelRepository classLevelRepository;
    private final TimeTableRepository timeTableRepository;
    private final AttendanceSheetRepository attendanceSheetRepository;
    private final GradeSheetRepository gradeSheetRepository;
    private final AnnouncementRepository announcementRepository;
    private final MessageRepository messageRepository;

    public FamilyPortalService(UserService userService, StudentAccessGuard accessGuard, ResponseMapper mapper,
                               FeeService feeService, StudentRepository studentRepository,
                               ClassLevelRepository classLevelRepository, TimeTableRepository timeTableRepository,
                               AttendanceSheetRepository attendanceSheetRepository,
                               GradeSheetRepository gradeSheetRepository,
                               AnnouncementRepository announcementRepository,
                               MessageRepository messageRepository) {
        this.userService = userService;
        this.accessGuard = accessGuard;
        this.mapper = mapper;
        this.feeService = feeService;
        this.studentRepository = studentRepository;
        this.classLevelRepository = classLevelRepository;
        this.timeTableRepository = timeTableRepository;
        this.attendanceSheetRepository = attendanceSheetRepository;
        this.gradeSheetRepository = gradeSheetRepository;
        this.announcementRepository = announcementRepository;
        this.messageRepository = messageRepository;
    }

    /**
     * Backs the "select child" screen: a parent gets all their linked
     * students, a student gets themselves.
     */
    @Transactional(readOnly = true)
    public List<StudentResponse> accessibleStudents() {
        User user = userService.currentUser();
        if (user instanceof Parent parent) {
            return studentRepository.findByParentIdAndIsActiveTrue(parent.getId()).stream()
                    .map(mapper::toStudent)
                    .toList();
        }
        if (user instanceof Student student) {
            return List.of(mapper.toStudent(student));
        }
        throw new BusinessException("Only parents and students can use the portal", HttpStatus.FORBIDDEN);
    }

    @Transactional(readOnly = true)
    public TimeTableResponse viewTimetable(UUID studentId) {
        Student student = requireAccess(studentId);
        TimeTable table = timeTableRepository.findByClassLevelId(student.getClassLevel().getId())
                .orElseThrow(() -> new BusinessException("No timetable published for this class yet", HttpStatus.NOT_FOUND));
        return mapper.toTimeTable(table);
    }

    @Transactional
    public MessageResponse giveFeedback(UUID studentId, String body) {
        Student student = requireAccess(studentId);
        Message message = new Message(userService.currentUser(), student.getClassLevel(), body);
        return mapper.toMessage(messageRepository.save(message));
    }

    @Transactional(readOnly = true)
    public ReportCardResponse viewReportCard(UUID studentId, String semester, String academicYear) {
        Student student = requireAccess(studentId);
        List<com.speakhaven.entity.GradeSheet> sheets = (semester == null || academicYear == null)
                ? gradeSheetRepository.findByStudentId(student.getId())
                : gradeSheetRepository.findByStudentIdAndSemesterAndAcademicYear(student.getId(), semester, academicYear);

        List<GradeSheetResponse> grades = sheets.stream().map(mapper::toGradeSheet).toList();
        float total = (float) sheets.stream().mapToDouble(com.speakhaven.entity.GradeSheet::calculateTotal).sum();
        float average = sheets.isEmpty() ? 0f : total / sheets.size();
        return new ReportCardResponse(student.getId(), student.getStudentName(),
                student.getClassLevel() == null ? null : student.getClassLevel().getName(),
                semester, academicYear, average, sheets.size() * 100f, grades);
    }

    @Transactional(readOnly = true)
    public List<AttendanceSheetResponse> viewAttendance(UUID studentId) {
        Student student = requireAccess(studentId);
        return attendanceSheetRepository.findByClassLevelIdOrderByDateDesc(student.getClassLevel().getId()).stream()
                .map(sheet -> sheet.getEntries().stream()
                        .filter(e -> e.belongsTo(student.getId()))
                        .findFirst()
                        .map(entry -> mapper.toAttendanceSheet(sheet, entry))
                        .orElse(null))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GradeSheetResponse> viewAssignments(UUID studentId) {
        Student student = requireAccess(studentId);
        return gradeSheetRepository.findByStudentId(student.getId()).stream()
                .map(mapper::toGradeSheet)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> viewAnnouncements() {
        List<Announcement> announcements = announcementRepository.findAllByOrderByPostedAtDesc();
        return announcements.stream().map(mapper::toAnnouncement).toList();
    }

    @Transactional
    public MessageResponse sendMessage(SendMessageRequest request) {
        User user = userService.currentUser();
        ClassLevel classLevel = classLevelRepository.findById(request.classLevelId())
                .orElseThrow(() -> new BusinessException("Class group not found", HttpStatus.NOT_FOUND));
        verifyClassGroupAccess(user, classLevel);
        Message message = new Message(user, classLevel, request.body());
        return mapper.toMessage(messageRepository.save(message));
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> viewMessages(UUID classLevelId) {
        ClassLevel classLevel = classLevelRepository.findById(classLevelId)
                .orElseThrow(() -> new BusinessException("Class group not found", HttpStatus.NOT_FOUND));
        verifyClassGroupAccess(userService.currentUser(), classLevel);
        return messageRepository.findByClassLevelIdOrderBySentAtDesc(classLevelId).stream()
                .sorted(java.util.Comparator.comparing(Message::getSentAt))
                .map(mapper::toMessage)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FeeRecordResponse> feesForStudent(UUID studentId) {
        requireAccess(studentId);
        return feeService.feesForStudent(studentId);
    }

    private Student requireAccess(UUID studentId) {
        Student student = studentRepository.findByIdAndIsActiveTrue(studentId)
                .orElseThrow(() -> new BusinessException("Active student not found", HttpStatus.NOT_FOUND));
        accessGuard.verify(userService.currentUser(), student.getId());
        return student;
    }

    private void verifyClassGroupAccess(User user, ClassLevel classLevel) {
        if (user instanceof Student student) {
            if (student.getClassLevel() == null || !classLevel.getId().equals(student.getClassLevel().getId())) {
                throw new BusinessException("You may only message your own class group", HttpStatus.FORBIDDEN);
            }
        } else if (user instanceof Parent parent) {
            boolean hasChild = studentRepository.findByParentId(parent.getId()).stream()
                    .anyMatch(child -> child.getClassLevel() != null && classLevel.getId().equals(child.getClassLevel().getId()));
            if (!hasChild) {
                throw new BusinessException("You may only message a class group your children belong to", HttpStatus.FORBIDDEN);
            }
        } else {
            throw new BusinessException("Only parents and students can send group messages", HttpStatus.FORBIDDEN);
        }
    }
}