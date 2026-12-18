package com.smmagency.repository.jdbc;

import com.smmagency.model.Employee;
import com.smmagency.model.EmployeeFactory;
import com.smmagency.model.EmployeeRequest;
import com.smmagency.model.Priority;
import com.smmagency.model.RequestStatus;
import com.smmagency.model.Role;
import com.smmagency.repository.EmployeeRequestRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcEmployeeRequestRepository implements EmployeeRequestRepository {

    private static final String SELECT_BASE = """
            SELECT r.*, e.full_name AS employee_name, e.role AS employee_role
            FROM employee_requests r
            JOIN employees e ON e.id = r.employee_id
            """;

    /** Pending first, then high priority first, then newest first. */
    private static final String DEFAULT_ORDER = """
             ORDER BY CASE r.status WHEN 'PENDING' THEN 0 ELSE 1 END,
                      CASE r.priority WHEN 'HIGH' THEN 0 WHEN 'MEDIUM' THEN 1 ELSE 2 END,
                      r.created_at DESC
            """;

    private static final RowMapper<EmployeeRequest> ROW_MAPPER = (rs, rowNum) -> {
        Employee employee = EmployeeFactory.create(Role.valueOf(rs.getString("employee_role")));
        employee.setId(rs.getLong("employee_id"));
        employee.setFullName(rs.getString("employee_name"));

        EmployeeRequest request = new EmployeeRequest();
        request.setId(rs.getLong("id"));
        request.setEmployee(employee);
        request.setTitle(rs.getString("title"));
        request.setDescription(rs.getString("description"));
        request.setPriority(Priority.valueOf(rs.getString("priority")));
        request.setStatus(RequestStatus.valueOf(rs.getString("status")));
        request.setAdminComment(rs.getString("admin_comment"));
        request.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        return request;
    };

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public JdbcEmployeeRequestRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insert = new SimpleJdbcInsert(jdbc)
                .withTableName("employee_requests")
                .usingColumns("employee_id", "title", "description", "priority", "status", "admin_comment", "created_at")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public List<EmployeeRequest> findAll() {
        return jdbc.query(SELECT_BASE + DEFAULT_ORDER, ROW_MAPPER);
    }

    @Override
    public Optional<EmployeeRequest> findById(Long id) {
        return jdbc.query(SELECT_BASE + " WHERE r.id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<EmployeeRequest> findByEmployeeId(Long employeeId) {
        return jdbc.query(SELECT_BASE + " WHERE r.employee_id = ? ORDER BY r.created_at DESC", ROW_MAPPER, employeeId);
    }

    @Override
    public List<EmployeeRequest> findByStatus(RequestStatus status) {
        return jdbc.query(SELECT_BASE + " WHERE r.status = ?" + DEFAULT_ORDER, ROW_MAPPER, status.name());
    }

    @Override
    public long countByStatus(RequestStatus status) {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM employee_requests WHERE status = ?",
                Long.class, status.name());
        return count == null ? 0 : count;
    }

    @Override
    public EmployeeRequest save(EmployeeRequest request) {
        if (request.isNew()) {
            if (request.getCreatedAt() == null) {
                request.setCreatedAt(LocalDateTime.now());
            }
            Number id = insert.executeAndReturnKey(new MapSqlParameterSource()
                    .addValue("employee_id", request.getEmployee().getId())
                    .addValue("title", request.getTitle())
                    .addValue("description", request.getDescription())
                    .addValue("priority", request.getPriority().name())
                    .addValue("status", request.getStatus().name())
                    .addValue("admin_comment", request.getAdminComment())
                    .addValue("created_at", request.getCreatedAt()));
            request.setId(id.longValue());
        } else {
            jdbc.update("""
                    UPDATE employee_requests SET title = ?, description = ?, priority = ?, status = ?, admin_comment = ?
                    WHERE id = ?
                    """,
                    request.getTitle(), request.getDescription(), request.getPriority().name(),
                    request.getStatus().name(), request.getAdminComment(), request.getId());
        }
        return request;
    }

    @Override
    public void deleteById(Long id) {
        jdbc.update("DELETE FROM employee_requests WHERE id = ?", id);
    }

    @Override
    public boolean existsById(Long id) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM employee_requests WHERE id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    @Override
    public long count() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM employee_requests", Long.class);
        return count == null ? 0 : count;
    }
}
