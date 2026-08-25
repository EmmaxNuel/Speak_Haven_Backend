package com.speakhaven.controller;

import com.speakhaven.dto.AnnouncementResponse;
import com.speakhaven.dto.AttendanceSheetResponse;
import com.speakhaven.dto.FeeRecordResponse;
import com.speakhaven.dto.FeedbackRequest;
import com.speakhaven.dto.GradeSheetResponse;
import com.speakhaven.dto.MessageResponse;
import com.speakhaven.dto.ReportCardResponse;
import com.speakhaven.dto.SendMessageRequest;
import com.speakhaven.dto.StudentResponse;
import com.speakhaven.dto.TimeTableResponse;
import com.speakhaven.service.FamilyPortalService;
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

/**
 * Shared portal for Students and Parents - identical permissions. Every
 * student-scoped endpoint is authorization-checked server-side so a parent can
 * only ever see their own linked children.
 */
@RestController
@RequestMapping("/api/portal")
@PreAuthorize("hasAnyRole('STUDENT','PARENT')")
public class FamilyPortalController {

    private final FamilyPortalService portalService;

    public FamilyPortalController(FamilyPortalService portalService) {
        this.portalService = portalService;
    }

    @GetMapping("/students")
    public ResponseEntity<List<StudentResponse>> accessibleStudents() {
        return ResponseEntity.ok(portalService.accessibleStudents());
    }

    @GetMapping("/students/{studentId}/timetable")
    public ResponseEntity<TimeTableResponse> viewTimetable(@PathVariable UUID studentId) {
        return ResponseEntity.ok(portalService.viewTimetable(studentId));
    }

    @PostMapping("/feedback")
    public ResponseEntity<MessageResponse> giveFeedback(@Valid @RequestBody FeedbackRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(portalService.giveFeedback(request.studentId(), request.body()));
    }

    @GetMapping("/students/{studentId}/report-card")
    public ResponseEntity<ReportCardResponse> viewReportCard(@PathVariable UUID studentId,
                                                             @RequestParam(required = false) String semester,
                                                             @RequestParam(required = false) String academicYear) {
        return ResponseEntity.ok(portalService.viewReportCard(studentId, semester, academicYear));
    }

    @GetMapping("/students/{studentId}/attendance")
    public ResponseEntity<List<AttendanceSheetResponse>> viewAttendance(@PathVariable UUID studentId) {
        return ResponseEntity.ok(portalService.viewAttendance(studentId));
    }

    @GetMapping("/students/{studentId}/assignments")
    public ResponseEntity<List<GradeSheetResponse>> viewAssignments(@PathVariable UUID studentId) {
        return ResponseEntity.ok(portalService.viewAssignments(studentId));
    }

    @GetMapping("/students/{studentId}/fees")
    public ResponseEntity<List<FeeRecordResponse>> feesForStudent(@PathVariable UUID studentId) {
        return ResponseEntity.ok(portalService.feesForStudent(studentId));
    }

    @GetMapping("/announcements")
    public ResponseEntity<List<AnnouncementResponse>> viewAnnouncements() {
        return ResponseEntity.ok(portalService.viewAnnouncements());
    }

    @GetMapping("/messages")
    public ResponseEntity<List<MessageResponse>> viewMessages(@RequestParam UUID classLevelId) {
        return ResponseEntity.ok(portalService.viewMessages(classLevelId));
    }

    @PostMapping("/messages")
    public ResponseEntity<MessageResponse> sendMessage(@Valid @RequestBody SendMessageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(portalService.sendMessage(request));
    }
}