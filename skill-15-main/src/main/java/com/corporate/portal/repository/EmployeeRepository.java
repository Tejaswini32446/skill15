package com.corporate.portal.repository;

import com.corporate.portal.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA Repository for Employee entity.
 * Provides CRUD operations for employee records.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
