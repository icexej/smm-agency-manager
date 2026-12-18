package com.smmagency.web.controller;

import com.smmagency.auth.SessionUser;
import com.smmagency.exception.AppException;
import com.smmagency.exception.NotFoundException;
import com.smmagency.model.Employee;
import com.smmagency.model.Priority;
import com.smmagency.model.Project;
import com.smmagency.service.EmployeeRequestService;
import com.smmagency.service.EmployeeService;
import com.smmagency.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Client flow: the personal cabinet of a logged-in employee. */
@Controller
@RequestMapping("/me")
public class EmployeePortalController {

    private final EmployeeService employeeService;
    private final ProjectService projectService;
    private final EmployeeRequestService requestService;

    public EmployeePortalController(EmployeeService employeeService,
                                    ProjectService projectService,
                                    EmployeeRequestService requestService) {
        this.employeeService = employeeService;
        this.projectService = projectService;
        this.requestService = requestService;
    }

    @GetMapping
    public String dashboard(@SessionAttribute(SessionUser.SESSION_KEY) SessionUser user, Model model) {
        Employee employee = employeeService.getById(user.id());
        model.addAttribute("employee", employee);
        model.addAttribute("requests", requestService.findByEmployee(user.id()));
        model.addAttribute("priorities", Priority.values());
        return "me/dashboard";
    }

    @GetMapping("/projects/{id}")
    public String project(@PathVariable Long id,
                          @SessionAttribute(SessionUser.SESSION_KEY) SessionUser user, Model model) {
        Project project = projectService.getById(id);
        if (!project.hasMember(user.id())) {
            // employees see only their own projects
            throw new NotFoundException("Project", id);
        }
        model.addAttribute("project", project);
        return "me/project";
    }

    @PostMapping("/requests")
    public String submitRequest(@RequestParam String title,
                                @RequestParam(required = false) String description,
                                @RequestParam(required = false) Priority priority,
                                @SessionAttribute(SessionUser.SESSION_KEY) SessionUser user,
                                RedirectAttributes redirect) {
        try {
            requestService.submit(user.id(), title, description, priority);
            redirect.addFlashAttribute("success", "Request sent to the admin");
        } catch (AppException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/me#requests";
    }

    @PostMapping("/requests/{id}/cancel")
    public String cancelRequest(@PathVariable Long id,
                                @SessionAttribute(SessionUser.SESSION_KEY) SessionUser user,
                                RedirectAttributes redirect) {
        try {
            requestService.cancel(id, user.id());
            redirect.addFlashAttribute("success", "Request cancelled");
        } catch (AppException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/me#requests";
    }

    @PostMapping("/password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 @SessionAttribute(SessionUser.SESSION_KEY) SessionUser user,
                                 RedirectAttributes redirect) {
        try {
            employeeService.changePassword(user.id(), currentPassword, newPassword, confirmPassword);
            redirect.addFlashAttribute("success", "Password changed");
        } catch (AppException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/me#profile";
    }
}
