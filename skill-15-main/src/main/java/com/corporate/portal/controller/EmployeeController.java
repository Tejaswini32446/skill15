package com.corporate.portal.controller;

import com.corporate.portal.config.Dtos.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Task 4c: Employee Controller
 *
 * Endpoints accessible by users with ROLE_EMPLOYEE or ROLE_ADMIN.
 */
@RestController
@RequestMapping("/employee")
@PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
public class EmployeeController {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);

    /**
     * GET /employee/profile
     * Returns profile of the currently authenticated employee from JWT SecurityContext.
     */
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        String role = auth.getAuthorities().iterator().next().getAuthority();

        logger.info("User '{}' accessed their profile", username);

        Map<String, Object> profileData = new HashMap<>();
        profileData.put("username", username);
        profileData.put("role", role);
        profileData.put("message", "Welcome, " + username + "! Here is your profile.");
        profileData.put("department", "Engineering");
        profileData.put("status", "Active");
        profileData.put("email", username + "@company.com");

        return ResponseEntity.ok(
                ApiResponse.success("Profile fetched for: " + username, profileData));
    }

    /**
     * GET /employee/my-tasks
     * Returns task list for the authenticated employee.
     */
    @GetMapping("/my-tasks")
    public ResponseEntity<?> getMyTasks() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        List<Map<String, Object>> tasks = new ArrayList<>();

        Map<String, Object> t1 = new HashMap<>();
        t1.put("id", 1);
        t1.put("title", "Complete Q4 Report");
        t1.put("status", "In Progress");
        tasks.add(t1);

        Map<String, Object> t2 = new HashMap<>();
        t2.put("id", 2);
        t2.put("title", "Code Review for PR #42");
        t2.put("status", "Pending");
        tasks.add(t2);

        Map<String, Object> t3 = new HashMap<>();
        t3.put("id", 3);
        t3.put("title", "Team standup");
        t3.put("status", "Done");
        tasks.add(t3);

        return ResponseEntity.ok(
                ApiResponse.success("Tasks for " + username, tasks));
    }
}
