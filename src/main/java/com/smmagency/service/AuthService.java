package com.smmagency.service;

import com.smmagency.exception.AuthenticationFailedException;
import com.smmagency.model.Employee;
import com.smmagency.repository.EmployeeRepository;
import com.smmagency.auth.SessionUser;
import com.smmagency.auth.UserType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final String adminEmail;
    private final String adminPassword;

    public AuthService(EmployeeRepository employeeRepository,
                       @Value("${app.admin.email}") String adminEmail,
                       @Value("${app.admin.password}") String adminPassword) {
        this.employeeRepository = employeeRepository;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    public SessionUser login(String email, String password) {
        new Validator()
                .notBlank(email, "Email")
                .notBlank(password, "Password")
                .throwIfInvalid();

        if (adminEmail.equalsIgnoreCase(email.trim()) && adminPassword.equals(password)) {
            return new SessionUser(null, "Administrator", adminEmail, UserType.ADMIN);
        }

        Employee employee = employeeRepository.findByEmail(email.trim())
                .filter(e -> e.checkPassword(password))
                .orElseThrow(AuthenticationFailedException::new);
        return new SessionUser(employee.getId(), employee.getFullName(), employee.getEmail(), UserType.EMPLOYEE);
    }
}
