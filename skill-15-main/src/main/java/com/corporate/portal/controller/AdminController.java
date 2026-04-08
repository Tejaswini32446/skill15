package com.corporate.portal.controller;

import com.corporate.portal.config.Dtos.ApiResponse;
import com.corporate.portal.config.Dtos.EmployeeRequest;
import com.corporate.portal.entity.Employee;
import com.corporate.portal.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Task 4a & 4b: Admin Controller
 *
 * Endpoints accessible ONLY by users with ROLE_ADMIN.
 * Access is enforced at two levels:
 *   1. SecurityConfig – /admin/** requires ROLE_ADMIN
 *   2. @PreAuthorize at method level (double protection)
 *
 * Without a valid ADMIN JWT token → 403 Forbidden
 * Without any token              → 401 Unauthorized
 */
@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final EmployeeRepository employeeRepository;

    public AdminController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * GET /admin/employees
     *
     * List all employees in the system.
     * Requires: ADMIN JWT token
     */
    @GetMapping("/employees")
    public ResponseEntity<?> getAllEmployees() {
        List<Employee> employees = employeeRepository.findAll();
        logger.info("Admin fetched {} employee records", employees.size());
        return ResponseEntity.ok(ApiResponse.success(
                "Fetched " + employees.size() + " employee(s)", employees));
    }

    /**
     * POST /admin/add
     *
     * Add a new employee record.
     * Requires: ADMIN JWT token
     *
     * Request Body:
     * {
     *   "name": "Alice Smith",
     *   "department": "Engineering",
     *   "designation": "Software Engineer",
     *   "email": "alice@company.com"
     * }
     */
    @PostMapping("/add")
    public ResponseEntity<?> addEmployee(@RequestBody EmployeeRequest request) {
        Employee employee = Employee.builder()
                .name(request.name())
                .department(request.department())
                .designation(request.designation())
                .email(request.email())
                .build();

        Employee saved = employeeRepository.save(employee);
        logger.info("Admin added new employee: {} (ID: {})", saved.getName(), saved.getId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Employee added successfully", saved));
    }

    /**
     * DELETE /admin/delete/{id}
     *
     * Delete an employee record by ID.
     * Requires: ADMIN JWT token
     *
     * Path Variable: id (Long) – employee ID to delete
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
        return employeeRepository.findById(id)
                .map(employee -> {
                    employeeRepository.delete(employee);
                    logger.info("Admin deleted employee ID: {}, Name: {}", id, employee.getName());
                    return ResponseEntity.ok(
                            ApiResponse.success("Employee ID " + id + " deleted successfully", null));
                })
                .orElseGet(() -> ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Employee with ID " + id + " not found")));
    }

    /**
     * Dashboard summary for admin panel
     * GET /admin/dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard() {
        long count = employeeRepository.count();
        return ResponseEntity.ok(ApiResponse.success(
                "Admin Dashboard", "Total employees in system: " + count));
    }
}
