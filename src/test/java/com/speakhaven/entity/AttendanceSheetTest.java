package com.speakhaven.entity;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AttendanceSheetTest {

    private final UUID studentA = UUID.randomUUID();
    private final UUID studentB = UUID.randomUUID();

    @Test
    void markAttendanceAddsNewEntries() {
        AttendanceSheet sheet = new AttendanceSheet();
        sheet.markAttendance(studentA, "present");
        sheet.markAttendance(studentB, "absent");

        assertThat(sheet.getEntries()).hasSize(2);
        assertThat(sheet.viewAttendance()).extracting(AttendanceEntry::getStudentId)
                .containsExactlyInAnyOrder(studentA, studentB);
    }

    @Test
    void markAttendanceUpdatesExistingStudentInsteadOfDuplicating() {
        AttendanceSheet sheet = new AttendanceSheet();
        sheet.markAttendance(studentA, "present");
        sheet.markAttendance(studentA, "late");

        assertThat(sheet.getEntries()).hasSize(1);
        assertThat(sheet.getEntries().get(0).getStatus()).isEqualTo("late");
    }

    @Test
    void viewAttendanceReturnsACopyOfEntries() {
        AttendanceSheet sheet = new AttendanceSheet();
        sheet.markAttendance(studentA, "present");

        List<AttendanceEntry> snapshot = sheet.viewAttendance();
        snapshot.add(new AttendanceEntry(UUID.randomUUID(), "absent"));

        assertThat(sheet.getEntries()).hasSize(1);
    }
}