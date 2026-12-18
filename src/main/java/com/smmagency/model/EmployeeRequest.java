package com.smmagency.model;

import java.time.LocalDateTime;

/** A request an employee sends to the admin (equipment, day off, budget...). */
public class EmployeeRequest extends BaseEntity {

    private Employee employee;
    private String title;
    private String description;
    private Priority priority = Priority.MEDIUM;
    private RequestStatus status = RequestStatus.PENDING;
    private String adminComment;
    private LocalDateTime createdAt;

    public EmployeeRequest() {
    }

    public EmployeeRequest(Employee employee, String title, String description, Priority priority) {
        this.employee = employee;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.createdAt = LocalDateTime.now();
    }

    public boolean isPending() {
        return status == RequestStatus.PENDING;
    }

    public void approve(String comment) {
        this.status = RequestStatus.APPROVED;
        this.adminComment = comment;
    }

    public void reject(String comment) {
        this.status = RequestStatus.REJECTED;
        this.adminComment = comment;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public String getAdminComment() {
        return adminComment;
    }

    public void setAdminComment(String adminComment) {
        this.adminComment = adminComment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "EmployeeRequest{id=" + getId() + ", title='" + title + "', priority=" + priority
                + ", status=" + status + "}";
    }
}
