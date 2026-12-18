package com.smmagency.repository.jdbc;

import com.smmagency.model.Project;
import com.smmagency.model.ProjectStatus;
import com.smmagency.repository.ProjectRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcProjectRepository implements ProjectRepository {

    private static final RowMapper<Project> ROW_MAPPER = (rs, rowNum) -> {
        Project project = new Project();
        project.setId(rs.getLong("id"));
        project.setName(rs.getString("name"));
        project.setClientName(rs.getString("client_name"));
        project.setBudget(rs.getDouble("budget"));
        project.setStatus(ProjectStatus.valueOf(rs.getString("status")));
        project.setDeadline(rs.getObject("deadline", LocalDate.class));
        project.setDescription(rs.getString("description"));
        return project;
    };

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public JdbcProjectRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insert = new SimpleJdbcInsert(jdbc)
                .withTableName("projects")
                .usingColumns("name", "client_name", "budget", "status", "deadline", "description")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Project> findAll() {
        return jdbc.query("SELECT * FROM projects ORDER BY deadline", ROW_MAPPER);
    }

    @Override
    public Optional<Project> findById(Long id) {
        return jdbc.query("SELECT * FROM projects WHERE id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Project> findByEmployeeId(Long employeeId) {
        return jdbc.query("""
                SELECT p.* FROM projects p
                JOIN project_members pm ON pm.project_id = p.id
                WHERE pm.employee_id = ?
                ORDER BY p.deadline
                """, ROW_MAPPER, employeeId);
    }

    @Override
    public List<Project> findByStatus(ProjectStatus status) {
        return jdbc.query("SELECT * FROM projects WHERE status = ? ORDER BY deadline", ROW_MAPPER, status.name());
    }

    @Override
    public Project save(Project project) {
        if (project.isNew()) {
            Number id = insert.executeAndReturnKey(new MapSqlParameterSource()
                    .addValue("name", project.getName())
                    .addValue("client_name", project.getClientName())
                    .addValue("budget", project.getBudget())
                    .addValue("status", project.getStatus().name())
                    .addValue("deadline", project.getDeadline())
                    .addValue("description", project.getDescription()));
            project.setId(id.longValue());
        } else {
            jdbc.update("""
                    UPDATE projects SET name = ?, client_name = ?, budget = ?, status = ?, deadline = ?, description = ?
                    WHERE id = ?
                    """,
                    project.getName(), project.getClientName(), project.getBudget(), project.getStatus().name(),
                    project.getDeadline(), project.getDescription(), project.getId());
        }
        return project;
    }

    @Override
    public void deleteById(Long id) {
        // project_members rows are removed by ON DELETE CASCADE
        jdbc.update("DELETE FROM projects WHERE id = ?", id);
    }

    @Override
    public boolean existsById(Long id) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM projects WHERE id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    @Override
    public long count() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM projects", Long.class);
        return count == null ? 0 : count;
    }

    @Override
    public boolean isMember(Long projectId, Long employeeId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM project_members WHERE project_id = ? AND employee_id = ?",
                Integer.class, projectId, employeeId);
        return count != null && count > 0;
    }

    @Override
    public void addMember(Long projectId, Long employeeId) {
        jdbc.update("INSERT INTO project_members (project_id, employee_id) VALUES (?, ?)", projectId, employeeId);
    }

    @Override
    public void removeMember(Long projectId, Long employeeId) {
        jdbc.update("DELETE FROM project_members WHERE project_id = ? AND employee_id = ?", projectId, employeeId);
    }
}
