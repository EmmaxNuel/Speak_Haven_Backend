package com.speakhaven.controller;

import com.speakhaven.dto.LoginResponse;
import com.speakhaven.entity.Admin;
import com.speakhaven.entity.Parent;
import com.speakhaven.entity.Student;
import com.speakhaven.entity.Teacher;
import com.speakhaven.entity.User;
import com.speakhaven.repository.ParentRepository;
import com.speakhaven.repository.StudentRepository;
import com.speakhaven.repository.TeacherRepository;
import com.speakhaven.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private ParentRepository parentRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Admin seededAdmin() {
        return userRepository.findByEmail("admin@speakhaven.local")
                .map(user -> (Admin) user)
                .orElseThrow(() -> new IllegalStateException("Seeded admin not found"));
    }

    private String seededAdminId() {
        return seededAdmin().getId().toString();
    }

    private String seededAdminLoginId() {
        return seededAdmin().getAdminId();
    }

    @Test
    void loginWithSeededAdminReturnsJwtAndRole() throws Exception {
        String loginId = seededAdminLoginId();
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "loginId": "%s",
                                  "password": "admin123"
                                }
                                """.formatted(loginId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.loginId").value(loginId))
                .andReturn().getResponse().getContentAsString();

        LoginResponse login = new com.fasterxml.jackson.databind.ObjectMapper().readValue(response, LoginResponse.class);
        assertThat(login.token()).isNotBlank();
        assertThat(login.id().toString()).isEqualTo(seededAdminId());
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        String loginId = seededAdminLoginId();
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "loginId": "%s",
                                  "password": "wrong-password"
                                }
                                """.formatted(loginId)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void teacherLoginsWithTeacherIdInsteadOfUuid() throws Exception {
        teacherRepository.findByTeacherId("TCH0001").ifPresent(teacherRepository::delete);
        Teacher teacher = new Teacher();
        teacher.setTeacherId("TCH0001");
        teacher.setTeacherName("Test Teacher");
        teacher.setPassword(passwordEncoder.encode("teacher123"));
        teacher.setActive(true);
        teacherRepository.save(teacher);

        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "loginId": "TCH0001",
                                  "password": "teacher123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("TEACHER"))
                .andExpect(jsonPath("$.id").value(teacher.getId().toString()))
                .andExpect(jsonPath("$.loginId").value("TCH0001"))
                .andReturn().getResponse().getContentAsString();

        LoginResponse login = new com.fasterxml.jackson.databind.ObjectMapper().readValue(response, LoginResponse.class);
        assertThat(login.token()).isNotBlank();
    }

    @Test
    void parentLoginsWithParentIdInsteadOfUuid() throws Exception {
        parentRepository.findByParentId("PAR0001").ifPresent(parentRepository::delete);
        Parent parent = new Parent();
        parent.setParentId("PAR0001");
        parent.setPassword(passwordEncoder.encode("parent123"));
        parent.setActive(true);
        parentRepository.save(parent);

        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "loginId": "PAR0001",
                                  "password": "parent123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("PARENT"))
                .andExpect(jsonPath("$.id").value(parent.getId().toString()))
                .andExpect(jsonPath("$.loginId").value("PAR0001"))
                .andReturn().getResponse().getContentAsString();

        LoginResponse login = new com.fasterxml.jackson.databind.ObjectMapper().readValue(response, LoginResponse.class);
        assertThat(login.token()).isNotBlank();
    }

    @Test
    void studentLoginsWithRegistrationNumber() throws Exception {
        studentRepository.findByRegistrationNumber("SPK20260001").ifPresent(studentRepository::delete);
        Student student = new Student();
        student.setRegistrationNumber("SPK20260001");
        student.setStudentName("Test Student");
        student.setPassword(passwordEncoder.encode("student123"));
        student.setActive(true);
        studentRepository.save(student);

        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "loginId": "SPK20260001",
                                  "password": "student123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.id").value(student.getId().toString()))
                .andExpect(jsonPath("$.loginId").value("SPK20260001"))
                .andReturn().getResponse().getContentAsString();

        LoginResponse login = new com.fasterxml.jackson.databind.ObjectMapper().readValue(response, LoginResponse.class);
        assertThat(login.token()).isNotBlank();
    }

    @Test
    void loginWithUnknownLoginIdReturns401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "loginId": "SPK99999999",
                                  "password": "whatever"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointRejectsMissingToken() throws Exception {
        mockMvc.perform(post("/api/admin/class-groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"JSS2A\"}"))
                .andExpect(status().isUnauthorized());
    }
}
