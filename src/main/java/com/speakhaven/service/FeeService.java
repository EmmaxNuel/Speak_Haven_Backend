package com.speakhaven.service;

import com.speakhaven.dto.FeeRecordResponse;
import com.speakhaven.entity.FeeRecord;
import com.speakhaven.entity.Student;
import com.speakhaven.exception.BusinessException;
import com.speakhaven.repository.FeeRecordRepository;
import com.speakhaven.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Fee records and the always-computed balance (amountDue - confirmed payments
 * for that student and term). The balance is never stored.
 */
@Service
public class FeeService {

    private final FeeRecordRepository feeRecordRepository;
    private final PaymentRepository paymentRepository;

    public FeeService(FeeRecordRepository feeRecordRepository, PaymentRepository paymentRepository) {
        this.feeRecordRepository = feeRecordRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional(readOnly = true)
    public List<FeeRecordResponse> feesForStudent(UUID studentId) {
        return feeRecordRepository.findByStudentId(studentId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Float balance(FeeRecord record) {
        return balance(record.getStudent().getId(), record.getTerm());
    }

    @Transactional(readOnly = true)
    public Float balance(UUID studentId, String term) {
        Float paid = paymentRepository.sumAmountByStudentIdAndTerm(studentId, term);
        return balanceFrom(amountDueFor(studentId, term), paid == null ? 0f : paid);
    }

    @Transactional(readOnly = true)
    public Float balanceFrom(Float amountDue, Float totalPaid) {
        return amountDue - totalPaid;
    }

    @Transactional(readOnly = true)
    public Float amountDueFor(UUID studentId, String term) {
        return feeRecordRepository.findByStudentIdAndTerm(studentId, term)
                .map(FeeRecord::getAmountDue)
                .orElseThrow(() -> new BusinessException("No fee record for this student and term", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public FeeRecord getForCheckout(UUID feeRecordId) {
        return feeRecordRepository.findById(feeRecordId)
                .orElseThrow(() -> new BusinessException("Fee record not found", HttpStatus.NOT_FOUND));
    }

    public FeeRecordResponse toResponse(FeeRecord record) {
        Float paid = paymentRepository.sumAmountByStudentIdAndTerm(record.getStudent().getId(), record.getTerm());
        Float totalPaid = paid == null ? 0f : paid;
        return new FeeRecordResponse(
                record.getId(),
                record.getStudent().getId(),
                record.getStudent().getStudentName(),
                record.getTerm(),
                record.getAmountDue(),
                totalPaid,
                record.getAmountDue() - totalPaid);
    }
}