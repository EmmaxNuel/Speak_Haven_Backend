package com.speakhaven.controller;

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
import com.speakhaven.service.TeacherService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teacher")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping("/me")
    public ResponseEntity<TeacherResponse> me() {
        return ResponseEntity.ok(teacherService.myProfile());
    }

    @GetMapping("/students")
    public ResponseEntity<List<StudentResponse>> myStudents() {
        return ResponseEntity.ok(teacherService.myClassStudents());
    }

    @GetMapping("/subjects")
    public ResponseEntity<List<SubjectResponse>> subjects() {
        return ResponseEntity.ok(teacherService.listSubjects());
    }

    @PostMapping("/messages")
    public ResponseEntity<MessageResponse> sendMessage(@Valid @RequestBody SendMessageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(teacherService.sendMessage(request));
    }

    @GetMapping("/messages")
    public ResponseEntity<List<MessageResponse>> viewMessages() {
        return ResponseEntity.ok(teacherService.viewMessages());
    }

    @PostMapping("/attendance")
    public ResponseEntity<AttendanceSheetResponse> updateAttendance(@Valid @RequestBody MarkAttendanceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(teacherService.updateAttendance(request));
    }

    @GetMapping("/attendance")
    public ResponseEntity<List<AttendanceSheetResponse>> viewAttendance() {
        return ResponseEntity.ok(teacherService.viewAttendance());
    }

    @PostMapping("/assignments")
    public ResponseEntity<GradeSheetResponse> uploadAssignment(@Valid @RequestBody GradeEntryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(teacherService.uploadAssignment(request));
    }

    @GetMapping("/students/{studentId}/report-card")
    public ResponseEntity<ReportCardResponse> generateStudentReportCard(@PathVariable UUID studentId,
                                                                        @RequestParam(required = false) String semester,
                                                                        @RequestParam(required = false) String academicYear) {
        return ResponseEntity.ok(teacherService.generateStudentReportCard(studentId, semester, academicYear));
    }

    @PostMapping("/timetable")
    public ResponseEntity<TimeTableResponse> updateTimeTable(@Valid @RequestBody CreateTimeTableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(teacherService.updateTimeTable(request));
    }
}