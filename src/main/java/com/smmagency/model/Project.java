package com.smmagency.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A client project. Many employees work on many projects (N:M). */
public class Project extends BaseEntity {

    private String name;
    private String clientName;
    private double budget;
    private ProjectStatus status = ProjectStatus.PLANNED;
    private LocalDate deadline;
    private String description;
    private final List<Employee> members = new ArrayList<>();

    public Project() {
    }

    public Project(String name, String clientName, double budget, LocalDate deadline) {
        this.name = name;
        this.clientName = clientName;
        this.budget = budget;
        this.deadline = deadline;
    }

    /** Completed projects are archived and cannot be changed. */
    public boolean isEditable() {
        return status != ProjectStatus.COMPLETED;
    }

    public boolean isOverdue() {
        return status != ProjectStatus.COMPLETED && deadline != null && deadline.isBefore(LocalDate.now());
    }

    /** Monthly cost of the team assigned to this project. */
    public double getTeamCost() {
        return members.stream().mapToDouble(Employee::calculateSalary).sum();
    }

    public boolean hasMember(Long employeeId) {
        return members.stream().anyMatch(e -> e.getId().equals(employeeId));
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName == null ? null : clientName.trim();
    }

    public double getBudget() {
        return budget;
    }

    public void setBudget(double budget) {
        this.budget = budget;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? null : description.trim();
    }

    public List<Employee> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public void setMembers(List<Employee> members) {
        this.members.clear();
        this.members.addAll(members);
    }

    @Override
    public String toString() {
        return "Project{id=" + getId() + ", name='" + name + "', client='" + clientName
                + "', status=" + status + "}";
    }
}
