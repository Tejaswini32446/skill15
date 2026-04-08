package com.corporate.portal.entity;

import jakarta.persistence.*;

/**
 * Employee Entity
 *
 * Represents an employee record managed by ADMIN users.
 * Used by /admin/add and /admin/delete endpoints.
 */
@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String department;
    private String designation;
    private String email;

    public Employee() {}

    public Employee(Long id, String name, String department, String designation, String email) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.designation = designation;
        this.email = email;
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public String getDesignation() { return designation; }
    public String getEmail() { return email; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDepartment(String department) { this.department = department; }
    public void setDesignation(String designation) { this.designation = designation; }
    public void setEmail(String email) { this.email = email; }

    // Static builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String name;
        private String department;
        private String designation;
        private String email;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder department(String department) { this.department = department; return this; }
        public Builder designation(String designation) { this.designation = designation; return this; }
        public Builder email(String email) { this.email = email; return this; }

        public Employee build() {
            return new Employee(id, name, department, designation, email);
        }
    }

    @Override
    public String toString() {
        return "Employee{id=" + id + ", name='" + name + "', department='" + department + "'}";
    }
}
