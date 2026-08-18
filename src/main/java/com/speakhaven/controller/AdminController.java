package com.speakhaven.controller;

import com.speakhaven.dto.AddStudentToClassGroupRequest;
import com.speakhaven.dto.AnnouncementResponse;
import com.speakhaven.dto.AttendanceSheetResponse;
import com.speakhaven.dto.ClassLevelResponse;
import com.speakhaven.dto.CreateClassGroupRequest;
import com.speakhaven.dto.CreateFeeRecordRequest;
import com.speakhaven.dto.CreateParentRequest;
import com.speakhaven.dto.CreateStudentRequest;
import com.speakhaven.dto.CreateSubjectRequest;
import com.speakhaven.dto.CreateTeacherRequest;
import com.speakhaven.dto.FeeRecordResponse;
import com.speakhaven.dto.GradeSheetResponse;
import com.speakhaven.dto.LinkParentRequest;
import com.speakhaven.dto.ParentResponse;
import com.speakhaven.dto.PaymentResponse;
import com.speakhaven.dto.RecordPaymentRequest;
import com.speakhaven.dto.SendAnnouncementRequest;
import com.speakhaven.dto.StudentResponse;
import com.speakhaven.dto.SubjectResponse;
import com.speakhaven.dto.TeacherResponse;
import com.speakhaven.dto.UpdateGradeMaxRequest;
import com.speakhaven.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/class-groups")
    public ResponseEntity<ClassLevelResponse> createClassGroup(@Valid @RequestBody CreateClassGroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createClassGroup(request));
    }

    @PostMapping("/parents")
    public ResponseEntity<ParentResponse> createParentAccount(@Valid @RequestBody CreateParentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createParentAccount(request));
    }

    @PostMapping("/students")
    public ResponseEntity<StudentResponse> createStudentAccount(@Valid @RequestBody CreateStudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createStudentAccount(request));
    }

    @PostMapping("/parents/{parentId}/link-student")
    public ResponseEntity<StudentResponse> linkParentToStudent(@PathVariable UUID parentId,
                                                               @Valid @RequestBody LinkParentRequest request) {
        return ResponseEntity.ok(adminService.linkParentToStudent(parentId, request));
    }

    @PostMapping("/students/{studentId}/class-group")
    public ResponseEntity<StudentResponse> addStudentToClassGroup(@PathVariable UUID studentId,
                                                                  @Valid @RequestBody AddStudentToClassGroupRequest request) {
        return ResponseEntity.ok(adminService.addStudentToClassGroup(studentId, request.classLevelId()));
    }

    @PostMapping("/teachers")
    public ResponseEntity<TeacherResponse> createTeacherAccount(@Valid @RequestBody CreateTeacherRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createTeacherAccount(request));
    }

    @PostMapping("/students/{studentId}/deactivate")
    public ResponseEntity<Void> deactivateStudentAccount(@PathVariable UUID studentId) {
        adminService.deactivateStudentAccount(studentId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/parents/{parentId}/deactivate")
    public ResponseEntity<Void> deactivateParentAccount(@PathVariable UUID parentId) {
        adminService.deactivateParentAccount(parentId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/announcements")
    public ResponseEntity<AnnouncementResponse> sendAnnouncement(@Valid @RequestBody SendAnnouncementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.sendAnnouncement(request.body()));
    }

    @GetMapping("/attendance")
    public ResponseEntity<List<AttendanceSheetResponse>> viewAttendance() {
        return ResponseEntity.ok(adminService.viewAttendance());
    }

    @PostMapping("/payments")
    public ResponseEntity<PaymentResponse> recordPayment(@Valid @RequestBody RecordPaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                adminService.recordPayment(request.studentId(), request.amount(), request.term()));
    }

    @PostMapping("/subjects")
    public ResponseEntity<SubjectResponse> createSubject(@Valid @RequestBody CreateSubjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createSubject(request));
    }

    @PostMapping("/fee-records")
    public ResponseEntity<FeeRecordResponse> createFeeRecord(@Valid @RequestBody CreateFeeRecordRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createFeeRecord(request));
    }

    @PutMapping("/grades/max")
    public ResponseEntity<GradeSheetResponse> updateGradeMax(@Valid @RequestBody UpdateGradeMaxRequest request) {
        return ResponseEntity.ok(adminService.updateGradeMax(request));
    }

    @GetMapping("/students")
    public ResponseEntity<List<StudentResponse>> listStudents() {
        return ResponseEntity.ok(adminService.listStudents());
    }

    @GetMapping("/class-groups")
    public ResponseEntity<List<ClassLevelResponse>> listClassGroups() {
        return ResponseEntity.ok(adminService.listClassGroups());
    }

    @GetMapping("/subjects")
    public ResponseEntity<List<SubjectResponse>> listSubjects() {
        return ResponseEntity.ok(adminService.listSubjects());
    }
}