package com.smmagency.service;

import com.smmagency.exception.BusinessRuleException;
import com.smmagency.exception.NotFoundException;
import com.smmagency.model.Department;
import com.smmagency.repository.DepartmentRepository;
import com.smmagency.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    /** Loads the department together with its employees (1:N). */
    public Department getById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Department", id));
        department.setEmployees(employeeRepository.findByDepartmentId(id));
        return department;
    }

    @Transactional
    public Department save(Department department) {
        new Validator()
                .notBlank(department.getName(), "Name")
                .maxLength(department.getName(), 100, "Name")
                .maxLength(department.getDescription(), 255, "Description")
                .throwIfInvalid();

        departmentRepository.findByName(department.getName())
                .filter(existing -> !existing.getId().equals(department.getId()))
                .ifPresent(existing -> {
                    throw new BusinessRuleException("Department '" + department.getName() + "' already exists");
                });

        if (!department.isNew() && !departmentRepository.existsById(department.getId())) {
            throw new NotFoundException("Department", department.getId());
        }
        return departmentRepository.save(department);
    }

    @Transactional
    public void delete(Long id) {
        Department department = getById(id);
        if (department.getEmployeeCount() > 0) {
            throw new BusinessRuleException("Cannot delete '" + department.getName() + "': it still has "
                    + department.getEmployeeCount() + " employee(s). Move them to another department first.");
        }
        departmentRepository.deleteById(id);
    }
}
