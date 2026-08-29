package com.speakhaven.service;

import com.speakhaven.dto.AnnouncementResponse;
import com.speakhaven.dto.AttendanceEntryResponse;
import com.speakhaven.dto.AttendanceSheetResponse;
import com.speakhaven.dto.ClassLevelResponse;
import com.speakhaven.dto.GradeSheetResponse;
import com.speakhaven.dto.MessageResponse;
import com.speakhaven.dto.StudentResponse;
import com.speakhaven.dto.SubjectResponse;
import com.speakhaven.dto.TeacherResponse;
import com.speakhaven.dto.TimeTableResponse;
import com.speakhaven.dto.TimetableEntryResponse;
import com.speakhaven.entity.Announcement;
import com.speakhaven.entity.AttendanceEntry;
import com.speakhaven.entity.AttendanceSheet;
import com.speakhaven.entity.ClassLevel;
import com.speakhaven.entity.GradeSheet;
import com.speakhaven.entity.Message;
import com.speakhaven.entity.Parent;
import com.speakhaven.entity.Role;
import com.speakhaven.entity.Student;
import com.speakhaven.entity.Subject;
import com.speakhaven.entity.Teacher;
import com.speakhaven.entity.TimeTable;
import com.speakhaven.entity.User;
import com.speakhaven.repository.StudentRepository;
import com.speakhaven.repository.SubjectRepository;
import com.speakhaven.repository.TeacherRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ResponseMapper {

    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;

    public ResponseMapper(StudentRepository studentRepository,
                          SubjectRepository subjectRepository,
                          TeacherRepository teacherRepository) {
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.teacherRepository = teacherRepository;
    }

    public StudentResponse toStudent(Student s) {
        return new StudentResponse(
                s.getId(),
                s.getRegistrationNumber(),
                s.getStudentName(),
                s.getDateOfBirth(),
                s.getEnrollmentDate(),
                s.getClassLevel() == null ? null : s.getClassLevel().getId(),
                s.getClassLevel() == null ? null : s.getClassLevel().getName(),
                s.getParent() == null ? null : s.getParent().getId(),
                s.isActive());
    }

    public TeacherResponse toTeacher(Teacher t) {
        return new TeacherResponse(
                t.getId(),
                t.getTeacherId(),
                t.getTeacherName(),
                t.getClassLevelAssigned() == null ? null : t.getClassLevelAssigned().getId(),
                t.getClassLevelAssigned() == null ? null : t.getClassLevelAssigned().getName());
    }

    public ClassLevelResponse toClassLevel(ClassLevel c) {
        return new ClassLevelResponse(
                c.getId(),
                c.getName(),
                c.getTeacherAssigned() == null ? null : c.getTeacherAssigned().getId(),
                c.getTeacherAssigned() == null ? null : c.getTeacherAssigned().getTeacherName(),
                c.getStudents() == null ? 0 : c.getStudents().size());
    }

    public SubjectResponse toSubject(Subject s) {
        return new SubjectResponse(s.getId(), s.getSubjectName());
    }

    public GradeSheetResponse toGradeSheet(GradeSheet g) {
        return new GradeSheetResponse(
                g.getId(),
                g.getStudent().getId(),
                g.getStudent().getStudentName(),
                g.getSubject().getId(),
                g.getSubject().getSubjectName(),
                g.getTestScore(),
                g.getExamScore(),
                g.getTestMax(),
                g.getExamMax(),
                g.calculateTotal(),
                g.getSemester(),
                g.getAcademicYear(),
                g.getTeacherComment(),
                g.getPrincipalComment());
    }

    public AnnouncementResponse toAnnouncement(Announcement a) {
        return new AnnouncementResponse(a.getId(), a.getBody(), a.getPostedAt(),
                a.getAuthor() == null ? null : a.getAuthor().getId());
    }

    public MessageResponse toMessage(Message m) {
        User sender = m.getSender();
        return new MessageResponse(m.getId(), sender.getId(), senderName(sender), sender.getRole(),
                m.getClassLevel().getId(), m.getBody(), m.getSentAt());
    }

    private String senderName(User sender) {
        if (sender instanceof Teacher teacher) return teacher.getTeacherName();
        if (sender instanceof Student student) return student.getStudentName();
        if (sender instanceof Parent) return "Parent";
        return "Admin";
    }

    public TimeTableResponse toTimeTable(TimeTable t) {
        List<TimetableEntryResponse> entries = t.getEntries().stream()
                .map(e -> new TimetableEntryResponse(
                        e.getSubjectId(),
                        subjectName(e.getSubjectId()),
                        e.getTeacherId(),
                        teacherName(e.getTeacherId()),
                        e.getStartTime(),
                        e.getEndTime()))
                .toList();
        return new TimeTableResponse(t.getId(), t.getClassLevel().getId(), t.getClassLevel().getName(), entries);
    }

    public AttendanceSheetResponse toAttendanceSheet(AttendanceSheet sheet) {
        List<AttendanceEntryResponse> entries = sheet.getEntries().stream()
                .map(e -> new AttendanceEntryResponse(e.getStudentId(), studentName(e.getStudentId()), e.getStatus()))
                .toList();
        return new AttendanceSheetResponse(sheet.getId(), sheet.getClassLevel().getId(),
                sheet.getClassLevel().getName(), sheet.getDate(), entries);
    }

    public AttendanceSheetResponse toAttendanceSheet(AttendanceSheet sheet, AttendanceEntry entry) {
        return new AttendanceSheetResponse(sheet.getId(), sheet.getClassLevel().getId(),
                sheet.getClassLevel().getName(), sheet.getDate(),
                List.of(new AttendanceEntryResponse(entry.getStudentId(), studentName(entry.getStudentId()), entry.getStatus())));
    }

    public AttendanceEntryResponse toAttendanceEntry(AttendanceEntry e) {
        return new AttendanceEntryResponse(e.getStudentId(), studentName(e.getStudentId()), e.getStatus());
    }

    private String studentName(java.util.UUID id) {
        return studentRepository.findById(id).map(Student::getStudentName).orElse(null);
    }

    private String subjectName(java.util.UUID id) {
        if (id == null) {
            return null;
        }
        return subjectRepository.findById(id).map(Subject::getSubjectName).orElse(null);
    }

    private String teacherName(java.util.UUID id) {
        if (id == null) {
            return null;
        }
        return teacherRepository.findById(id).map(Teacher::getTeacherName).orElse(null);
    }
}