package com.corporate.portal;

import com.corporate.portal.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tasks 5 & 6: Integration Tests
 * Tests all secured endpoints with valid/invalid/missing tokens.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CorporatePortalApplicationTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private ObjectMapper objectMapper;

    private static String adminToken;
    private static String employeeToken;
    private static Long createdEmployeeId;

    @BeforeEach
    void setup() {
        if (adminToken == null) {
            UserDetails adminDetails = new User(
                    "admin", "encoded", Arrays.asList(new SimpleGrantedAuthority("ROLE_ADMIN")));
            adminToken = jwtUtil.generateToken(adminDetails);
        }
        if (employeeToken == null) {
            UserDetails empDetails = new User(
                    "john", "encoded", Arrays.asList(new SimpleGrantedAuthority("ROLE_EMPLOYEE")));
            employeeToken = jwtUtil.generateToken(empDetails);
        }
    }

    // ─── Login Tests ────────────────────────────────

    @Test @Order(1)
    @DisplayName("Login with valid ADMIN credentials → 200 + token")
    void loginAdmin_validCredentials_shouldReturn200() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("username", "admin");
        body.put("password", "admin123");

        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("ROLE_ADMIN"))
                .andExpect(jsonPath("$.username").value("admin"));
    }

    @Test @Order(2)
    @DisplayName("Login with valid EMPLOYEE credentials → 200 + token")
    void loginEmployee_validCredentials_shouldReturn200() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("username", "john");
        body.put("password", "john123");

        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("ROLE_EMPLOYEE"));
    }

    @Test @Order(3)
    @DisplayName("Login with wrong password → 401 Unauthorized")
    void login_wrongPassword_shouldReturn401() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("username", "admin");
        body.put("password", "wrongpass");

        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isUnauthorized());
    }

    // ─── Admin Endpoint Tests ─────────────────────

    @Test @Order(4)
    @DisplayName("POST /admin/add with ADMIN token → 201 Created")
    void adminAdd_withAdminToken_shouldReturn201() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("name", "Alice Smith");
        body.put("department", "Engineering");
        body.put("designation", "Software Engineer");
        body.put("email", "alice@company.com");

        String response = mockMvc.perform(post("/admin/add")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.name").value("Alice Smith"))
                .andReturn().getResponse().getContentAsString();

        var jsonNode = objectMapper.readTree(response);
        createdEmployeeId = jsonNode.path("data").path("id").asLong();
    }

    @Test @Order(5)
    @DisplayName("POST /admin/add WITHOUT token → 403 Forbidden")
    void adminAdd_withoutToken_shouldReturn403() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("name", "Test"); body.put("department", "HR");
        body.put("designation", "Manager"); body.put("email", "test@co.com");

        mockMvc.perform(post("/admin/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden());
    }

    @Test @Order(6)
    @DisplayName("POST /admin/add with EMPLOYEE token → 403 Forbidden")
    void adminAdd_withEmployeeToken_shouldReturn403() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("name", "Test"); body.put("department", "HR");
        body.put("designation", "Manager"); body.put("email", "test@co.com");

        mockMvc.perform(post("/admin/add")
                .header("Authorization", "Bearer " + employeeToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden());
    }

    @Test @Order(7)
    @DisplayName("DELETE /admin/delete/{id} with ADMIN token → 200 OK")
    void adminDelete_withAdminToken_shouldReturn200() throws Exception {
        if (createdEmployeeId == null) createdEmployeeId = 1L;

        mockMvc.perform(delete("/admin/delete/" + createdEmployeeId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test @Order(8)
    @DisplayName("DELETE /admin/delete WITHOUT token → 403 Forbidden")
    void adminDelete_withoutToken_shouldReturn403() throws Exception {
        mockMvc.perform(delete("/admin/delete/1"))
                .andExpect(status().isForbidden());
    }

    // ─── Employee Endpoint Tests ─────────────────

    @Test @Order(9)
    @DisplayName("GET /employee/profile with EMPLOYEE token → 200 OK")
    void employeeProfile_withEmployeeToken_shouldReturn200() throws Exception {
        mockMvc.perform(get("/employee/profile")
                .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.username").value("john"))
                .andExpect(jsonPath("$.data.role").value("ROLE_EMPLOYEE"));
    }

    @Test @Order(10)
    @DisplayName("GET /employee/profile with ADMIN token → 200 OK")
    void employeeProfile_withAdminToken_shouldReturn200() throws Exception {
        mockMvc.perform(get("/employee/profile")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("admin"));
    }

    @Test @Order(11)
    @DisplayName("GET /employee/profile WITHOUT token → 403 Forbidden")
    void employeeProfile_withoutToken_shouldReturn403() throws Exception {
        mockMvc.perform(get("/employee/profile"))
                .andExpect(status().isForbidden());
    }

    @Test @Order(12)
    @DisplayName("GET /employee/profile with invalid JWT → 403 Forbidden")
    void employeeProfile_withInvalidToken_shouldReturn403() throws Exception {
        String fakeToken = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJoYWNrZXIifQ.invalidsignature";

        mockMvc.perform(get("/employee/profile")
                .header("Authorization", "Bearer " + fakeToken))
                .andExpect(status().isForbidden());
    }

    // ─── JWT Util Unit Tests ─────────────────────

    @Test @Order(13)
    @DisplayName("JwtUtil: generateToken produces valid parseable token")
    void jwtUtil_generateToken_shouldBeValid() {
        UserDetails user = new User(
                "testuser", "pass", Arrays.asList(new SimpleGrantedAuthority("ROLE_EMPLOYEE")));

        String token = jwtUtil.generateToken(user);

        assertNotNull(token);
        assertEquals("testuser", jwtUtil.extractUsername(token));
        assertTrue(jwtUtil.isTokenValid(token, user));
    }

    @Test @Order(14)
    @DisplayName("JwtUtil: tampered token should fail validation")
    void jwtUtil_tamperedToken_shouldFailValidation() {
        UserDetails user = new User(
                "testuser", "pass", Arrays.asList(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String token = jwtUtil.generateToken(user) + "tampered";
        assertFalse(jwtUtil.isTokenValid(token, user));
    }
}
