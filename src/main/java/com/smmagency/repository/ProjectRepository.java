package com.smmagency.repository;

import com.smmagency.model.Project;
import com.smmagency.model.ProjectStatus;

import java.util.List;

public interface ProjectRepository extends CrudRepository<Project, Long> {

    List<Project> findByEmployeeId(Long employeeId);

    List<Project> findByStatus(ProjectStatus status);

    boolean isMember(Long projectId, Long employeeId);

    void addMember(Long projectId, Long employeeId);

    void removeMember(Long projectId, Long employeeId);
}
