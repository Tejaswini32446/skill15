package com.corporate.portal.config;

/**
 * Data Transfer Objects (DTOs) used across controllers.
 */
public class Dtos {

    // ─── Login Request ───────────────────────────────
    public static class LoginRequest {
        private String username;
        private String password;

        public LoginRequest() {}
        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }
        public String username() { return username; }
        public String password() { return password; }
        public void setUsername(String username) { this.username = username; }
        public void setPassword(String password) { this.password = password; }
    }

    // ─── Login Response ──────────────────────────────
    public static class LoginResponse {
        private String token;
        private String username;
        private String role;
        private String tokenType;
        private long expiresInSeconds;

        public LoginResponse(String token, String username, String role) {
            this.token = token;
            this.username = username;
            this.role = role;
            this.tokenType = "Bearer";
            this.expiresInSeconds = 86400L;
        }
        public String getToken() { return token; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
        public String getTokenType() { return tokenType; }
        public long getExpiresInSeconds() { return expiresInSeconds; }
    }

    // ─── Employee Request ────────────────────────────
    public static class EmployeeRequest {
        private String name;
        private String department;
        private String designation;
        private String email;

        public EmployeeRequest() {}
        public String name() { return name; }
        public String department() { return department; }
        public String designation() { return designation; }
        public String email() { return email; }
        public void setName(String name) { this.name = name; }
        public void setDepartment(String department) { this.department = department; }
        public void setDesignation(String designation) { this.designation = designation; }
        public void setEmail(String email) { this.email = email; }
    }

    // ─── Generic API Response ────────────────────────
    public static class ApiResponse {
        private String status;
        private String message;
        private Object data;

        public ApiResponse(String status, String message, Object data) {
            this.status = status;
            this.message = message;
            this.data = data;
        }

        public static ApiResponse success(String message, Object data) {
            return new ApiResponse("success", message, data);
        }

        public static ApiResponse error(String message) {
            return new ApiResponse("error", message, null);
        }

        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public Object getData() { return data; }
    }
}
