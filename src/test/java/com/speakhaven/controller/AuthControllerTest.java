package com.speakhaven.controller;

import com.speakhaven.dto.LoginResponse;
import com.speakhaven.entity.Student;
import com.speakhaven.entity.User;
import com.speakhaven.repository.StudentRepository;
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
    private StudentRepository studentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String seededAdminId() {
        return userRepository.findByEmail("admin@speakhaven.local")
                .map(User::getId)
                .map(java.util.UUID::toString)
                .orElseThrow(() -> new IllegalStateException("Seeded admin not found"));
    }

    @Test
    void loginWithSeededAdminReturnsJwtAndRole() throws Exception {
        String id = seededAdminId();
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": "%s",
                                  "password": "admin123"
                                }
                                """.formatted(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.id").value(id))
                .andReturn().getResponse().getContentAsString();

        LoginResponse login = new com.fasterxml.jackson.databind.ObjectMapper().readValue(response, LoginResponse.class);
        assertThat(login.token()).isNotBlank();
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        String id = seededAdminId();
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": "%s",
                                  "password": "wrong-password"
                                }
                                """.formatted(id)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void studentLoginsWithRegistrationNumberInsteadOfUuid() throws Exception {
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
                                  "registrationNumber": "SPK20260001",
                                  "password": "student123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.id").value(student.getId().toString()))
                .andExpect(jsonPath("$.registrationNumber").value("SPK20260001"))
                .andReturn().getResponse().getContentAsString();

        LoginResponse login = new com.fasterxml.jackson.databind.ObjectMapper().readValue(response, LoginResponse.class);
        assertThat(login.token()).isNotBlank();
    }

    @Test
    void studentLoginWithUnknownRegistrationNumberReturns401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "registrationNumber": "SPK99999999",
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