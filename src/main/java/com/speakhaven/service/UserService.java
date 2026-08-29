package com.speakhaven.service;

import com.speakhaven.dto.LoginRequest;
import com.speakhaven.dto.LoginResponse;
import com.speakhaven.entity.Student;
import com.speakhaven.entity.Teacher;
import com.speakhaven.entity.User;
import com.speakhaven.exception.BusinessException;
import com.speakhaven.repository.StudentRepository;
import com.speakhaven.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Shared login for every role - one implementation, no per-role logic.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, StudentRepository studentRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = resolveUser(request);
        if (!user.isActive()) {
            throw new BusinessException("This account has been deactivated", HttpStatus.UNAUTHORIZED);
        }
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException("Invalid login id or password", HttpStatus.UNAUTHORIZED);
        }

        String name = null;
        String registrationNumber = null;
        if (user instanceof Student student) {
            name = student.getStudentName();
            registrationNumber = student.getRegistrationNumber();
        } else if (user instanceof Teacher teacher) {
            name = teacher.getTeacherName();
        }
        return new LoginResponse(user.getId(), user.getRole().name(), name, jwtService.generateToken(user),
                registrationNumber);
    }

    /**
     * Shared lookup for every role. Admin/Teacher/Parent sign in with their raw
     * UUID {@code id}; Student signs in with {@code registrationNumber}, which
     * is resolved to the student's real id here so the rest of the login flow
     * (and the issued JWT) is identical regardless of the login path taken.
     */
    private User resolveUser(LoginRequest request) {
        if (request.id() == null) {
            if (request.registrationNumber() == null || request.registrationNumber().isBlank()) {
                throw new BusinessException("Invalid login id or password", HttpStatus.UNAUTHORIZED);
            }
            return studentRepository.findByRegistrationNumber(request.registrationNumber().trim())
                    .orElseThrow(() -> new BusinessException("Invalid login id or password", HttpStatus.UNAUTHORIZED));
        }
        return userRepository.findById(request.id())
                .orElseThrow(() -> new BusinessException("Invalid login id or password", HttpStatus.UNAUTHORIZED));
    }

    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)) {
            throw new BusinessException("Authentication required", HttpStatus.UNAUTHORIZED);
        }
        return user;
    }
}