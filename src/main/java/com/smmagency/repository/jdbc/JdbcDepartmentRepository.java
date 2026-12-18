package com.smmagency.repository.jdbc;

import com.smmagency.model.Department;
import com.smmagency.repository.DepartmentRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcDepartmentRepository implements DepartmentRepository {

    private static final String SELECT_WITH_COUNT = """
            SELECT d.*, (SELECT COUNT(*) FROM employees e WHERE e.department_id = d.id) AS employee_count
            FROM departments d
            """;

    private static final RowMapper<Department> ROW_MAPPER = (rs, rowNum) -> {
        Department department = new Department();
        department.setId(rs.getLong("id"));
        department.setName(rs.getString("name"));
        department.setDescription(rs.getString("description"));
        department.setEmployeeCount(rs.getInt("employee_count"));
        return department;
    };

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public JdbcDepartmentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insert = new SimpleJdbcInsert(jdbc)
                .withTableName("departments")
                .usingColumns("name", "description")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Department> findAll() {
        return jdbc.query(SELECT_WITH_COUNT + " ORDER BY d.name", ROW_MAPPER);
    }

    @Override
    public Optional<Department> findById(Long id) {
        return jdbc.query(SELECT_WITH_COUNT + " WHERE d.id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<Department> findByName(String name) {
        return jdbc.query(SELECT_WITH_COUNT + " WHERE LOWER(d.name) = LOWER(?)", ROW_MAPPER, name)
                .stream().findFirst();
    }

    @Override
    public Department save(Department department) {
        if (department.isNew()) {
            Number id = insert.executeAndReturnKey(new MapSqlParameterSource()
                    .addValue("name", department.getName())
                    .addValue("description", department.getDescription()));
            department.setId(id.longValue());
        } else {
            jdbc.update("UPDATE departments SET name = ?, description = ? WHERE id = ?",
                    department.getName(), department.getDescription(), department.getId());
        }
        return department;
    }

    @Override
    public void deleteById(Long id) {
        jdbc.update("DELETE FROM departments WHERE id = ?", id);
    }

    @Override
    public boolean existsById(Long id) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM departments WHERE id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    @Override
    public long count() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM departments", Long.class);
        return count == null ? 0 : count;
    }
}
