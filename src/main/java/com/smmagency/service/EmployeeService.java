package com.smmagency.service;

import com.smmagency.exception.BusinessRuleException;
import com.smmagency.exception.NotFoundException;
import com.smmagency.exception.ValidationException;
import com.smmagency.model.ContentCreator;
import com.smmagency.model.Employee;
import com.smmagency.model.Role;
import com.smmagency.model.SocialMediaManager;
import com.smmagency.model.Targetologist;
import com.smmagency.repository.DepartmentRepository;
import com.smmagency.repository.EmployeeRepository;
import com.smmagency.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class EmployeeService {

    public static final int MIN_PASSWORD_LENGTH = 4;

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final ProjectRepository projectRepository;

    public EmployeeService(EmployeeRepository employeeRepository,
                           DepartmentRepository departmentRepository,
                           ProjectRepository projectRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.projectRepository = projectRepository;
    }

    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    public List<Employee> search(String query, Role role, Long departmentId, String sort) {
        List<Employee> employees = employeeRepository.search(query, role, departmentId);
        Comparator<Employee> comparator = switch (sort == null ? "" : sort) {
            case "salary" -> Comparator.comparingDouble(Employee::calculateSalary).reversed();
            case "experience" -> Comparator.comparingInt(Employee::getExperienceYears).reversed();
            default -> Comparator.naturalOrder(); // by name, see Employee.compareTo
        };
        return employees.stream().sorted(comparator).toList();
    }

    /** Loads the employee together with the projects they work on (N:M). */
    public Employee getById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Employee", id));
        employee.setProjects(projectRepository.findByEmployeeId(id));
        return employee;
    }

    @Transactional
    public Employee create(Employee employee) {
        validate(employee, true);
        return employeeRepository.save(employee);
    }

    /** An empty password in the form means "keep the current password". */
    @Transactional
    public Employee update(Long id, Employee employee) {
        Employee existing = getById(id);
        employee.setId(id);
        boolean passwordChanged = employee.getPassword() != null && !employee.getPassword().isBlank();
        if (!passwordChanged) {
            employee.setPassword(existing.getPassword());
        }
        validate(employee, passwordChanged);
        return employeeRepository.save(employee);
    }

    @Transactional
    public void delete(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new NotFoundException("Employee", id);
        }
        // project memberships and requests are removed by ON DELETE CASCADE
        employeeRepository.deleteById(id);
    }

    @Transactional
    public void changePassword(Long id, String currentPassword, String newPassword, String confirmPassword) {
        Employee employee = getById(id);
        if (!employee.checkPassword(currentPassword)) {
            throw new ValidationException("Current password is incorrect");
        }
        new Validator()
                .check(newPassword != null && newPassword.length() >= MIN_PASSWORD_LENGTH,
                        "New password must be at least " + MIN_PASSWORD_LENGTH + " characters")
                .check(newPassword != null && newPassword.equals(confirmPassword), "Passwords do not match")
                .throwIfInvalid();
        employeeRepository.updatePassword(id, newPassword);
    }

    // ---------- reports ----------

    public double getTotalPayroll() {
        return findAll().stream().mapToDouble(Employee::calculateSalary).sum();
    }

    public double getAverageSalary() {
        return findAll().stream().mapToDouble(Employee::calculateSalary).average().orElse(0);
    }

    public List<Employee> getTopEarners(int limit) {
        return findAll().stream()
                .sorted(Comparator.comparingDouble(Employee::calculateSalary).reversed())
                .limit(limit)
                .toList();
    }

    /** Total monthly salary per role, e.g. {SMM_MANAGER=2400.0, ...}. */
    public Map<Role, Double> getPayrollByRole() {
        Map<Role, Double> result = new EnumMap<>(Role.class);
        for (Role role : Role.values()) {
            result.put(role, 0.0);
        }
        findAll().forEach(e -> result.merge(e.getRole(), e.calculateSalary(), Double::sum));
        return result;
    }

    // ---------- validation ----------

    private void validate(Employee employee, boolean checkPassword) {
        Validator validator = new Validator()
                .notBlank(employee.getFullName(), "Full name")
                .maxLength(employee.getFullName(), 100, "Full name")
                .notBlank(employee.getEmail(), "Email")
                .email(employee.getEmail())
                .positive(employee.getBaseSalary(), "Base salary")
                .check(employee.getExperienceYears() >= 0 && employee.getExperienceYears() <= 60,
                        "Experience must be between 0 and 60 years");
        if (checkPassword) {
            validator.check(employee.getPassword() != null && employee.getPassword().length() >= MIN_PASSWORD_LENGTH,
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }

        switch (employee) {
            case SocialMediaManager smm -> validator
                    .notBlank(smm.getPlatform(), "Platform")
                    .notNegative(smm.getFollowersCount(), "Followers count");
            case ContentCreator creator -> validator
                    .notBlank(creator.getContentType(), "Content type")
                    .notNegative(creator.getWeeklyVideos(), "Weekly videos");
            case Targetologist target -> validator
                    .notNegative(target.getAdBudget(), "Ad budget")
                    .check(target.getConversionRate() >= 0 && target.getConversionRate() <= 100,
                            "Conversion rate must be between 0 and 100%");
            default -> { }
        }
        validator.throwIfInvalid();

        if (employee.getDepartment() != null && !departmentRepository.existsById(employee.getDepartment().getId())) {
            throw new NotFoundException("Department", employee.getDepartment().getId());
        }
        employeeRepository.findByEmail(employee.getEmail())
                .filter(other -> !other.getId().equals(employee.getId()))
                .ifPresent(other -> {
                    throw new BusinessRuleException("Email " + employee.getEmail() + " is already used by "
                            + other.getFullName());
                });
    }
}
