package com.speakhaven.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GradeSheetTest {

    @Test
    void calculateTotalSumsTestAndExam() {
        GradeSheet sheet = new GradeSheet();
        sheet.setTestScore(32f);
        sheet.setExamScore(55f);

        assertThat(sheet.calculateTotal()).isEqualTo(87f);
    }

    @Test
    void calculateTotalTreatsNullScoresAsZero() {
        GradeSheet sheet = new GradeSheet();
        assertThat(sheet.calculateTotal()).isZero();
    }

    @Test
    void gradingModelIsAlwaysOutOfOneHundred() {
        GradeSheet sheet = new GradeSheet();
        assertThat(sheet.getTestMax() + sheet.getExamMax()).isEqualTo(100f);
    }
}