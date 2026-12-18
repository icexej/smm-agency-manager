package com.smmagency.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A department of the agency. One department has many employees (1:N). */
public class Department extends BaseEntity {

    private String name;
    private String description;
    private int employeeCount;
    private final List<Employee> employees = new ArrayList<>();

    public Department() {
    }

    public Department(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? null : description.trim();
    }

    public int getEmployeeCount() {
        return employeeCount;
    }

    public void setEmployeeCount(int employeeCount) {
        this.employeeCount = employeeCount;
    }

    /** Read-only view: the list can only be changed through setEmployees. */
    public List<Employee> getEmployees() {
        return Collections.unmodifiableList(employees);
    }

    public void setEmployees(List<Employee> employees) {
        this.employees.clear();
        this.employees.addAll(employees);
        this.employeeCount = employees.size();
    }

    @Override
    public String toString() {
        return "Department{id=" + getId() + ", name='" + name + "', employees=" + employeeCount + "}";
    }
}
