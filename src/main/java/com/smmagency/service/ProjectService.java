package com.smmagency.service;

import com.smmagency.exception.BusinessRuleException;
import com.smmagency.exception.NotFoundException;
import com.smmagency.model.Employee;
import com.smmagency.model.Project;
import com.smmagency.model.ProjectStatus;
import com.smmagency.repository.EmployeeRepository;
import com.smmagency.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ProjectService {

    public static final int MAX_TEAM_SIZE = 8;

    private final ProjectRepository projectRepository;
    private final EmployeeRepository employeeRepository;

    public ProjectService(ProjectRepository projectRepository, EmployeeRepository employeeRepository) {
        this.projectRepository = projectRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Project> findAll() {
        List<Project> projects = projectRepository.findAll();
        projects.forEach(this::loadMembers);
        return projects;
    }

    public List<Project> findByStatus(ProjectStatus status) {
        List<Project> projects = projectRepository.findByStatus(status);
        projects.forEach(this::loadMembers);
        return projects;
    }

    public List<Project> findByEmployee(Long employeeId) {
        return projectRepository.findByEmployeeId(employeeId);
    }

    /** Loads the project together with its team (N:M). */
    public Project getById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Project", id));
        loadMembers(project);
        return project;
    }

    /** Employees that can still be added to the project. */
    public List<Employee> findAvailableEmployees(Project project) {
        return employeeRepository.findAll().stream()
                .filter(e -> !project.hasMember(e.getId()))
                .toList();
    }

    public long countByStatus(ProjectStatus status) {
        return projectRepository.findByStatus(status).size();
    }

    @Transactional
    public Project create(Project project) {
        validate(project);
        if (project.getDeadline() != null && project.getDeadline().isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Deadline of a new project cannot be in the past");
        }
        return projectRepository.save(project);
    }

    @Transactional
    public Project update(Long id, Project project) {
        Project existing = getById(id);
        if (!existing.isEditable()) {
            throw new BusinessRuleException("Project '" + existing.getName() + "' is completed and cannot be edited");
        }
        project.setId(id);
        validate(project);
        return projectRepository.save(project);
    }

    @Transactional
    public void delete(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new NotFoundException("Project", id);
        }
        projectRepository.deleteById(id);
    }

    @Transactional
    public void addMember(Long projectId, Long employeeId) {
        Project project = getById(projectId);
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Employee", employeeId));

        if (!project.isEditable()) {
            throw new BusinessRuleException("Cannot change the team of a completed project");
        }
        if (project.hasMember(employeeId)) {
            throw new BusinessRuleException(employee.getFullName() + " is already in this project");
        }
        if (project.getMembers().size() >= MAX_TEAM_SIZE) {
            throw new BusinessRuleException("A project team cannot have more than " + MAX_TEAM_SIZE + " people");
        }
        projectRepository.addMember(projectId, employeeId);
    }

    @Transactional
    public void removeMember(Long projectId, Long employeeId) {
        Project project = getById(projectId);
        if (!project.isEditable()) {
            throw new BusinessRuleException("Cannot change the team of a completed project");
        }
        if (!project.hasMember(employeeId)) {
            throw new BusinessRuleException("This employee is not a member of the project");
        }
        projectRepository.removeMember(projectId, employeeId);
    }

    private void loadMembers(Project project) {
        project.setMembers(employeeRepository.findByProjectId(project.getId()));
    }

    private void validate(Project project) {
        new Validator()
                .notBlank(project.getName(), "Project name")
                .maxLength(project.getName(), 100, "Project name")
                .notBlank(project.getClientName(), "Client name")
                .maxLength(project.getClientName(), 100, "Client name")
                .positive(project.getBudget(), "Budget")
                .check(project.getStatus() != null, "Status is required")
                .maxLength(project.getDescription(), 500, "Description")
                .throwIfInvalid();
    }
}
