package com.smmagency.repository.jdbc;

import com.smmagency.model.ContentCreator;
import com.smmagency.model.Department;
import com.smmagency.model.Employee;
import com.smmagency.model.EmployeeFactory;
import com.smmagency.model.Role;
import com.smmagency.model.SocialMediaManager;
import com.smmagency.model.Targetologist;
import com.smmagency.repository.EmployeeRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcEmployeeRepository implements EmployeeRepository {

    private static final String SELECT_BASE = """
            SELECT e.*, d.name AS department_name
            FROM employees e
            LEFT JOIN departments d ON d.id = e.department_id
            """;

    /** Reads one row and builds the correct subclass through the factory. */
    private static final RowMapper<Employee> ROW_MAPPER = (rs, rowNum) -> {
        Employee employee = EmployeeFactory.create(Role.valueOf(rs.getString("role")));
        employee.setId(rs.getLong("id"));
        employee.setFullName(rs.getString("full_name"));
        employee.setEmail(rs.getString("email"));
        employee.setPassword(rs.getString("password"));
        employee.setExperienceYears(rs.getInt("experience_years"));
        employee.setBaseSalary(rs.getDouble("base_salary"));

        long departmentId = rs.getLong("department_id");
        if (!rs.wasNull()) {
            Department department = new Department(rs.getString("department_name"), null);
            department.setId(departmentId);
            employee.setDepartment(department);
        }

        switch (employee) {
            case SocialMediaManager smm -> {
                smm.setPlatform(rs.getString("platform"));
                smm.setFollowersCount(rs.getInt("followers_count"));
            }
            case ContentCreator creator -> {
                creator.setContentType(rs.getString("content_type"));
                creator.setWeeklyVideos(rs.getInt("weekly_videos"));
            }
            case Targetologist target -> {
                target.setAdBudget(rs.getDouble("ad_budget"));
                target.setConversionRate(rs.getDouble("conversion_rate"));
            }
            default -> throw new IllegalStateException("Unknown employee type: " + employee.getClass());
        }
        return employee;
    };

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate namedJdbc;
    private final SimpleJdbcInsert insert;

    public JdbcEmployeeRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.namedJdbc = new NamedParameterJdbcTemplate(jdbc);
        this.insert = new SimpleJdbcInsert(jdbc)
                .withTableName("employees")
                .usingColumns("full_name", "email", "password", "role", "experience_years", "base_salary",
                        "department_id", "platform", "followers_count", "content_type", "weekly_videos",
                        "ad_budget", "conversion_rate")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Employee> findAll() {
        return jdbc.query(SELECT_BASE + " ORDER BY e.full_name", ROW_MAPPER);
    }

    @Override
    public Optional<Employee> findById(Long id) {
        return jdbc.query(SELECT_BASE + " WHERE e.id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<Employee> findByEmail(String email) {
        return jdbc.query(SELECT_BASE + " WHERE LOWER(e.email) = LOWER(?)", ROW_MAPPER, email)
                .stream().findFirst();
    }

    @Override
    public List<Employee> findByDepartmentId(Long departmentId) {
        return jdbc.query(SELECT_BASE + " WHERE e.department_id = ? ORDER BY e.full_name", ROW_MAPPER, departmentId);
    }

    @Override
    public List<Employee> findByProjectId(Long projectId) {
        return jdbc.query(SELECT_BASE + """
                 JOIN project_members pm ON pm.employee_id = e.id
                 WHERE pm.project_id = ?
                 ORDER BY e.full_name
                """, ROW_MAPPER, projectId);
    }

    @Override
    public List<Employee> search(String query, Role role, Long departmentId) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (query != null && !query.isBlank()) {
            sql.append(" AND (LOWER(e.full_name) LIKE ? OR LOWER(e.email) LIKE ?)");
            String pattern = "%" + query.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (role != null) {
            sql.append(" AND e.role = ?");
            params.add(role.name());
        }
        if (departmentId != null) {
            sql.append(" AND e.department_id = ?");
            params.add(departmentId);
        }
        sql.append(" ORDER BY e.full_name");
        return jdbc.query(sql.toString(), ROW_MAPPER, params.toArray());
    }

    @Override
    public Employee save(Employee employee) {
        MapSqlParameterSource params = toParams(employee);
        if (employee.isNew()) {
            Number id = insert.executeAndReturnKey(params);
            employee.setId(id.longValue());
        } else {
            params.addValue("id", employee.getId());
            namedJdbc.update("""
                    UPDATE employees SET full_name = :full_name, email = :email, password = :password,
                        role = :role, experience_years = :experience_years, base_salary = :base_salary,
                        department_id = :department_id, platform = :platform, followers_count = :followers_count,
                        content_type = :content_type, weekly_videos = :weekly_videos,
                        ad_budget = :ad_budget, conversion_rate = :conversion_rate
                    WHERE id = :id
                    """, params);
        }
        return employee;
    }

    @Override
    public void updatePassword(Long employeeId, String newPassword) {
        jdbc.update("UPDATE employees SET password = ? WHERE id = ?", newPassword, employeeId);
    }

    @Override
    public void deleteById(Long id) {
        jdbc.update("DELETE FROM employees WHERE id = ?", id);
    }

    @Override
    public boolean existsById(Long id) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM employees WHERE id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    @Override
    public long count() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM employees", Long.class);
        return count == null ? 0 : count;
    }

    private MapSqlParameterSource toParams(Employee employee) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("full_name", employee.getFullName())
                .addValue("email", employee.getEmail())
                .addValue("password", employee.getPassword())
                .addValue("role", employee.getRole().name())
                .addValue("experience_years", employee.getExperienceYears())
                .addValue("base_salary", employee.getBaseSalary())
                .addValue("department_id", employee.getDepartment() == null ? null : employee.getDepartment().getId())
                .addValue("platform", null)
                .addValue("followers_count", null)
                .addValue("content_type", null)
                .addValue("weekly_videos", null)
                .addValue("ad_budget", null)
                .addValue("conversion_rate", null);

        switch (employee) {
            case SocialMediaManager smm -> params
                    .addValue("platform", smm.getPlatform())
                    .addValue("followers_count", smm.getFollowersCount());
            case ContentCreator creator -> params
                    .addValue("content_type", creator.getContentType())
                    .addValue("weekly_videos", creator.getWeeklyVideos());
            case Targetologist target -> params
                    .addValue("ad_budget", target.getAdBudget())
                    .addValue("conversion_rate", target.getConversionRate());
            default -> throw new IllegalStateException("Unknown employee type: " + employee.getClass());
        }
        return params;
    }
}
