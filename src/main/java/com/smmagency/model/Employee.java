package com.smmagency.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Abstract employee of the agency.
 * Subclasses define their role and role-specific bonus (polymorphism);
 * the salary formula itself is fixed here (Template Method pattern).
 */
public abstract class Employee extends BaseEntity implements Payable, Comparable<Employee> {

    private static final double EXPERIENCE_RATE = 0.05;
    private static final int MAX_BONUS_YEARS = 10;

    private String fullName;
    private String email;
    private String password;
    private int experienceYears;
    private double baseSalary;
    private Department department;
    private final List<Project> projects = new ArrayList<>();

    protected Employee() {
    }

    protected Employee(String fullName, String email, int experienceYears, double baseSalary) {
        setFullName(fullName);
        setEmail(email);
        setExperienceYears(experienceYears);
        setBaseSalary(baseSalary);
    }

    // ---------- abstract part, implemented by each role ----------

    public abstract Role getRole();

    /** Short human-readable summary of the role-specific data. */
    public abstract String getSpecialization();

    protected abstract double roleBonus();

    // ---------- salary ----------

    /** +5% of the base salary for every year of experience, up to 10 years. */
    public double getExperienceBonus() {
        return baseSalary * EXPERIENCE_RATE * Math.min(experienceYears, MAX_BONUS_YEARS);
    }

    public double getRoleBonus() {
        return roleBonus();
    }

    @Override
    public final double calculateSalary() {
        return baseSalary + getExperienceBonus() + roleBonus();
    }

    // ---------- getters / setters ----------

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName == null ? null : fullName.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim().toLowerCase();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean checkPassword(String candidate) {
        return password != null && password.equals(candidate);
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        this.experienceYears = experienceYears;
    }

    public double getBaseSalary() {
        return baseSalary;
    }

    public void setBaseSalary(double baseSalary) {
        this.baseSalary = baseSalary;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public List<Project> getProjects() {
        return Collections.unmodifiableList(projects);
    }

    public void setProjects(List<Project> projects) {
        this.projects.clear();
        this.projects.addAll(projects);
    }

    // ---------- Object methods ----------

    @Override
    public int compareTo(Employee other) {
        return String.CASE_INSENSITIVE_ORDER.compare(fullName, other.fullName);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + getId() + ", fullName='" + fullName
                + "', email='" + email + "', role=" + getRole() + "}";
    }
}
