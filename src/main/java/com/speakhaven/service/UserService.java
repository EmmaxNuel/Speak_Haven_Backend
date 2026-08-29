package com.speakhaven.service;

import com.speakhaven.dto.LoginRequest;
import com.speakhaven.dto.LoginResponse;
import com.speakhaven.entity.Admin;
import com.speakhaven.entity.Parent;
import com.speakhaven.entity.Student;
import com.speakhaven.entity.Teacher;
import com.speakhaven.entity.User;
import com.speakhaven.exception.BusinessException;
import com.speakhaven.repository.AdminRepository;
import com.speakhaven.repository.ParentRepository;
import com.speakhaven.repository.StudentRepository;
import com.speakhaven.repository.TeacherRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Shared login for every role - one implementation, no per-role logic beyond
 * resolving the human-friendly login id back to the real account.
 */
@Service
public class UserService {

    private final AdminRepository adminRepository;
    private final TeacherRepository teacherRepository;
    private final ParentRepository parentRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(AdminRepository adminRepository, TeacherRepository teacherRepository,
                       ParentRepository parentRepository, StudentRepository studentRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.adminRepository = adminRepository;
        this.teacherRepository = teacherRepository;
        this.parentRepository = parentRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        ResolvedUser resolved = resolveUser(request.loginId());
        User user = resolved.user();
        if (!user.isActive()) {
            throw new BusinessException("This account has been deactivated", HttpStatus.UNAUTHORIZED);
        }
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException("Invalid login id or password", HttpStatus.UNAUTHORIZED);
        }
        return new LoginResponse(user.getId(), user.getRole().name(), nameOf(user),
                jwtService.generateToken(user), resolved.loginId());
    }

    /**
     * Shared lookup for every role. The login id prefix determines which role
     * repository is queried; the resolved account (and the issued JWT) is
     * identical regardless of the login path taken.
     */
    private ResolvedUser resolveUser(String loginId) {
        if (loginId == null || loginId.isBlank()) {
            throw new BusinessException("Invalid login id or password", HttpStatus.UNAUTHORIZED);
        }
        String trimmed = loginId.trim();
        String upper = trimmed.toUpperCase();
        if (upper.startsWith("ADM")) {
            return adminRepository.findByAdminId(trimmed)
                    .map(a -> new ResolvedUser(a, a.getAdminId()))
                    .orElseThrow(() -> new BusinessException("Invalid login id or password", HttpStatus.UNAUTHORIZED));
        }
        if (upper.startsWith("TCH")) {
            return teacherRepository.findByTeacherId(trimmed)
                    .map(t -> new ResolvedUser(t, t.getTeacherId()))
                    .orElseThrow(() -> new BusinessException("Invalid login id or password", HttpStatus.UNAUTHORIZED));
        }
        if (upper.startsWith("PAR")) {
            return parentRepository.findByParentId(trimmed)
                    .map(p -> new ResolvedUser(p, p.getParentId()))
                    .orElseThrow(() -> new BusinessException("Invalid login id or password", HttpStatus.UNAUTHORIZED));
        }
        if (upper.startsWith("SPK")) {
            return studentRepository.findByRegistrationNumber(trimmed)
                    .map(s -> new ResolvedUser(s, s.getRegistrationNumber()))
                    .orElseThrow(() -> new BusinessException("Invalid login id or password", HttpStatus.UNAUTHORIZED));
        }
        throw new BusinessException("Invalid login id or password", HttpStatus.UNAUTHORIZED);
    }

    private static String nameOf(User user) {
        if (user instanceof Student student) {
            return student.getStudentName();
        }
        if (user instanceof Teacher teacher) {
            return teacher.getTeacherName();
        }
        return user.getEmail();
    }

    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)) {
            throw new BusinessException("Authentication required", HttpStatus.UNAUTHORIZED);
        }
        return user;
    }

    private record ResolvedUser(User user, String loginId) {
    }
}
