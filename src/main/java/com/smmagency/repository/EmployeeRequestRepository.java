package com.smmagency.repository;

import com.smmagency.model.EmployeeRequest;
import com.smmagency.model.RequestStatus;

import java.util.List;

public interface EmployeeRequestRepository extends CrudRepository<EmployeeRequest, Long> {

    List<EmployeeRequest> findByEmployeeId(Long employeeId);

    List<EmployeeRequest> findByStatus(RequestStatus status);

    long countByStatus(RequestStatus status);
}
