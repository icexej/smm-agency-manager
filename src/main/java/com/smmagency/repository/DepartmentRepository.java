package com.smmagency.repository;

import com.smmagency.model.Department;

import java.util.Optional;

public interface DepartmentRepository extends CrudRepository<Department, Long> {

    Optional<Department> findByName(String name);
}
