package com.speakhaven.service;

import com.speakhaven.entity.Parent;
import com.speakhaven.entity.Student;
import com.speakhaven.entity.User;
import com.speakhaven.exception.BusinessException;
import com.speakhaven.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Enforces that a logged-in user may only see student-specific data for
 * students they are allowed to access: a Parent only for linked children, a
 * Student only for themselves. This is real authorization, not just filtering
 * in the frontend.
 */
@Component
public class StudentAccessGuard {

    private final StudentRepository studentRepository;

    public StudentAccessGuard(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public void verify(User user, UUID studentId) {
        if (user instanceof Parent parent) {
            if (!studentRepository.existsByIdAndParentId(studentId, parent.getId())) {
                throw new BusinessException("You do not have access to this student's data", HttpStatus.FORBIDDEN);
            }
        } else if (user instanceof Student student) {
            if (!student.getId().equals(studentId)) {
                throw new BusinessException("You may only view your own data", HttpStatus.FORBIDDEN);
            }
        } else {
            throw new BusinessException("Only parents and students can access this data", HttpStatus.FORBIDDEN);
        }
    }
}