package com.speakhaven.dto;

import java.util.UUID;

public record FeeRecordResponse(
        UUID id,
        UUID studentId,
        String studentName,
        String term,
        Float amountDue,
        Float totalPaid,
        Float balance) {
}