package com.speakhaven.service;

import com.speakhaven.dto.LoginRequest;
import com.speakhaven.dto.LoginResponse;
import com.speakhaven.entity.Student;
import com.speakhaven.entity.Teacher;
import com.speakhaven.entity.User;
import com.speakhaven.exception.BusinessException;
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
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findById(request.id())
                .orElseThrow(() -> new BusinessException("Invalid login id or password", HttpStatus.UNAUTHORIZED));

        if (!user.isActive()) {
            throw new BusinessException("This account has been deactivated", HttpStatus.UNAUTHORIZED);
        }
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException("Invalid login id or password", HttpStatus.UNAUTHORIZED);
        }

        String name = null;
        if (user instanceof Student student) {
            name = student.getStudentName();
        } else if (user instanceof Teacher teacher) {
            name = teacher.getTeacherName();
        }
        return new LoginResponse(user.getId(), user.getRole().name(), name, jwtService.generateToken(user));
    }

    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)) {
            throw new BusinessException("Authentication required", HttpStatus.UNAUTHORIZED);
        }
        return user;
    }
}