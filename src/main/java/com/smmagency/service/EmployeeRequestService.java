package com.smmagency.service;

import com.smmagency.exception.BusinessRuleException;
import com.smmagency.exception.NotFoundException;
import com.smmagency.model.Employee;
import com.smmagency.model.EmployeeRequest;
import com.smmagency.model.Priority;
import com.smmagency.model.RequestStatus;
import com.smmagency.repository.EmployeeRepository;
import com.smmagency.repository.EmployeeRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeRequestService {

    public static final int MAX_PENDING_PER_EMPLOYEE = 5;

    private final EmployeeRequestRepository requestRepository;
    private final EmployeeRepository employeeRepository;

    public EmployeeRequestService(EmployeeRequestRepository requestRepository, EmployeeRepository employeeRepository) {
        this.requestRepository = requestRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<EmployeeRequest> findAll(RequestStatus status) {
        return status == null ? requestRepository.findAll() : requestRepository.findByStatus(status);
    }

    public List<EmployeeRequest> findByEmployee(Long employeeId) {
        return requestRepository.findByEmployeeId(employeeId);
    }

    public long countPending() {
        return requestRepository.countByStatus(RequestStatus.PENDING);
    }

    public EmployeeRequest getById(Long id) {
        return requestRepository.findById(id).orElseThrow(() -> new NotFoundException("Request", id));
    }

    @Transactional
    public EmployeeRequest submit(Long employeeId, String title, String description, Priority priority) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Employee", employeeId));

        new Validator()
                .notBlank(title, "Title")
                .maxLength(title, 100, "Title")
                .maxLength(description, 500, "Description")
                .check(priority != null, "Priority is required")
                .throwIfInvalid();

        long pending = requestRepository.findByEmployeeId(employeeId).stream()
                .filter(EmployeeRequest::isPending)
                .count();
        if (pending >= MAX_PENDING_PER_EMPLOYEE) {
            throw new BusinessRuleException("You already have " + pending
                    + " pending requests. Wait until the admin reviews them.");
        }
        return requestRepository.save(new EmployeeRequest(employee, title.trim(),
                description == null ? null : description.trim(), priority));
    }

    /** An employee can cancel only their own request, and only while it is pending. */
    @Transactional
    public void cancel(Long requestId, Long employeeId) {
        EmployeeRequest request = getById(requestId);
        if (!request.getEmployee().getId().equals(employeeId)) {
            throw new NotFoundException("Request", requestId);
        }
        if (!request.isPending()) {
            throw new BusinessRuleException("Only pending requests can be cancelled");
        }
        requestRepository.deleteById(requestId);
    }

    @Transactional
    public void approve(Long requestId, String comment) {
        EmployeeRequest request = getPending(requestId);
        request.approve(clean(comment));
        requestRepository.save(request);
    }

    @Transactional
    public void reject(Long requestId, String comment) {
        if (comment == null || comment.isBlank()) {
            throw new BusinessRuleException("Please write a reason when rejecting a request");
        }
        EmployeeRequest request = getPending(requestId);
        request.reject(clean(comment));
        requestRepository.save(request);
    }

    private EmployeeRequest getPending(Long requestId) {
        EmployeeRequest request = getById(requestId);
        if (!request.isPending()) {
            throw new BusinessRuleException("Request #" + requestId + " has already been "
                    + request.getStatus().getLabel().toLowerCase());
        }
        return request;
    }

    private static String clean(String comment) {
        return comment == null || comment.isBlank() ? null : comment.trim();
    }
}
