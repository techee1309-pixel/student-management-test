package com.learn.student;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.learn.student.entity.Student;
import com.learn.student.entity.Users;
import com.learn.student.repository.StudentRepository;
import com.learn.student.repository.UserRepository;
import com.learn.student.service.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentApiIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private StudentRepository studentRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    private String userToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        userRepository.deleteAll();
        userToken = createUserAndToken("student-user", "USER");
        adminToken = createUserAndToken("admin-user", "ADMIN");
    }

    /*@Test
    void protectedStudentEndpoint_withoutToken_returns401() throws Exception {
    	mockMvc.perform(get("/api/students"))
        .andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print())
        .andExpect(status().isUnauthorized());
    }*/

    /*@Test
    void protectedStudentEndpoint_withInvalidToken_returns401() throws Exception {
        mockMvc.perform(get("/api/students")
                .header("Authorization", "Bearer not-a-valid-jwt"))
            .andExpect(status().isUnauthorized());
    }*/

    @Test
    void createAndReadStudent_withValidToken() throws Exception {
        String body = """
            {"name":"Rahul","age":22,"city":"Noida","email":"rahul@example.com","marks":85}
            """;

        mockMvc.perform(post("/api/students")
                .header("Authorization", "Bearer " + userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.name").value("Rahul"));

        long id = studentRepository.findAll().get(0).getId();
        mockMvc.perform(get("/api/students/{id}", id)
                .header("Authorization", "Bearer " + userToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Rahul"));
    }

    @Test
    void createStudent_withBlankName_returns400() throws Exception {
        String body = """
            {"name":"","age":22,"city":"Noida","email":"rahul@example.com","marks":85}
            """;
        mockMvc.perform(post("/api/students")
                .header("Authorization", "Bearer " + userToken)
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.name").value("Name is required"));
    }

    @Test
    void getMissingStudent_returns404() throws Exception {
        mockMvc.perform(get("/api/students/99999")
                .header("Authorization", "Bearer " + userToken))
            .andExpect(status().isNotFound());
    }

    @Test
    void updateStudent_updatesRecord() throws Exception {
        Student saved = studentRepository.save(student("Before"));
        String body = """
            {"name":"After","age":23,"city":"Delhi","email":"after@example.com","marks":90}
            """;
        mockMvc.perform(put("/api/students/{id}", saved.getId())
                .header("Authorization", "Bearer " + userToken)
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("After"));
    }

    @Test
    void deleteStudent_returns204AndThen404() throws Exception {
        Student saved = studentRepository.save(student("Delete Me"));
        mockMvc.perform(delete("/api/students/{id}", saved.getId())
                .header("Authorization", "Bearer " + userToken))
            .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/students/{id}", saved.getId())
                .header("Authorization", "Bearer " + userToken))
            .andExpect(status().isNotFound());
    }

    @Test
    void userCannotAccessAdminEndpoint_returns403() throws Exception {
        mockMvc.perform(get("/api/create/hello")
                .header("Authorization", "Bearer " + userToken))
            .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAccessAdminEndpoint_returns200() throws Exception {
        mockMvc.perform(get("/api/create/hello")
                .header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk())
            .andExpect(content().string("Hello Students !"));
    }


    @Test
    void registerValidUser_returns201() throws Exception {
        String body = """
            {"username":"new-user","email":"new@example.com","password":"Password123"}
            """;
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andExpect(content().string("User registered successfully"));
    }

    @Test
    void loginWithValidCredentials_returnsJwt() throws Exception {
        String body = """
            {"username":"student-user","password":"Password123"}
            """;
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void loginWithWrongPassword_returns401() throws Exception {
        String body = """
            {"username":"student-user","password":"wrong-password"}
            """;
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isUnauthorized());
    }

    private String createUserAndToken(String username, String role) {
        Users user = new Users();
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPassword(passwordEncoder.encode("Password123"));
        user.setRole(role);
        userRepository.save(user);
        var principal = org.springframework.security.core.userdetails.User
                .withUsername(username).password(user.getPassword()).authorities("ROLE_" + role).build();
        return jwtService.generateToken(principal);
    }

    private Student student(String name) {
        Student student = new Student();
        student.setName(name);
        student.setAge(22);
        student.setCity("Noida");
        student.setEmail("test@example.com");
        student.setMarks(80);
        return student;
    }
}
