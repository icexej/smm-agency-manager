package com.smmagency.web.controller.admin;

import com.smmagency.model.ProjectStatus;
import com.smmagency.model.RequestStatus;
import com.smmagency.service.DepartmentService;
import com.smmagency.service.EmployeeRequestService;
import com.smmagency.service.EmployeeService;
import com.smmagency.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;
    private final ProjectService projectService;
    private final EmployeeRequestService requestService;

    public AdminDashboardController(EmployeeService employeeService, DepartmentService departmentService,
                                    ProjectService projectService, EmployeeRequestService requestService) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
        this.projectService = projectService;
        this.requestService = requestService;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("employeeCount", employeeService.findAll().size());
        model.addAttribute("departmentCount", departmentService.findAll().size());
        model.addAttribute("activeProjects", projectService.findByStatus(ProjectStatus.ACTIVE));
        model.addAttribute("pendingCount", requestService.countPending());
        model.addAttribute("pendingRequests", requestService.findAll(RequestStatus.PENDING));
        model.addAttribute("totalPayroll", employeeService.getTotalPayroll());
        model.addAttribute("averageSalary", employeeService.getAverageSalary());
        model.addAttribute("payrollByRole", employeeService.getPayrollByRole());
        model.addAttribute("topEarners", employeeService.getTopEarners(5));
        return "admin/dashboard";
    }
}
