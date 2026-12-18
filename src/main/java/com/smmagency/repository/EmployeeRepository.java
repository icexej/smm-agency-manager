package com.smmagency.repository;

import com.smmagency.model.Employee;
import com.smmagency.model.Role;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends CrudRepository<Employee, Long> {

    Optional<Employee> findByEmail(String email);

    List<Employee> findByDepartmentId(Long departmentId);

    List<Employee> findByProjectId(Long projectId);

    /** Every filter is optional (null = not applied). */
    List<Employee> search(String query, Role role, Long departmentId);

    void updatePassword(Long employeeId, String newPassword);
}
