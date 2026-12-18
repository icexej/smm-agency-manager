package com.smmagency.web.controller.admin;

import com.smmagency.web.FormErrors;
import com.smmagency.exception.AppException;
import com.smmagency.model.Project;
import com.smmagency.model.ProjectStatus;
import com.smmagency.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/projects")
public class AdminProjectController {

    private final ProjectService projectService;

    public AdminProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) ProjectStatus status, Model model) {
        model.addAttribute("projects", status == null ? projectService.findAll() : projectService.findByStatus(status));
        model.addAttribute("statuses", ProjectStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/projects/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Project project = projectService.getById(id);
        model.addAttribute("project", project);
        model.addAttribute("availableEmployees", projectService.findAvailableEmployees(project));
        return "admin/projects/view";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        return showForm(model, new Project());
    }

    @PostMapping
    public String create(@ModelAttribute("project") Project project, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        try {
            FormErrors.check(binding);
            Project saved = projectService.create(project);
            redirect.addFlashAttribute("success", "Project '" + saved.getName() + "' created. Now add the team.");
            return "redirect:/admin/projects/" + saved.getId();
        } catch (AppException ex) {
            FormErrors.addTo(model, ex);
            return showForm(model, project);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        return showForm(model, projectService.getById(id));
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("project") Project project, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        project.setId(id);
        try {
            FormErrors.check(binding);
            projectService.update(id, project);
            redirect.addFlashAttribute("success", "Project saved");
            return "redirect:/admin/projects/" + id;
        } catch (AppException ex) {
            FormErrors.addTo(model, ex);
            return showForm(model, project);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        projectService.delete(id);
        redirect.addFlashAttribute("success", "Project deleted");
        return "redirect:/admin/projects";
    }

    @PostMapping("/{id}/members")
    public String addMember(@PathVariable Long id, @RequestParam Long employeeId, RedirectAttributes redirect) {
        try {
            projectService.addMember(id, employeeId);
            redirect.addFlashAttribute("success", "Team member added");
        } catch (AppException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/projects/" + id;
    }

    @PostMapping("/{id}/members/{employeeId}/remove")
    public String removeMember(@PathVariable Long id, @PathVariable Long employeeId, RedirectAttributes redirect) {
        try {
            projectService.removeMember(id, employeeId);
            redirect.addFlashAttribute("success", "Team member removed");
        } catch (AppException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/projects/" + id;
    }

    private String showForm(Model model, Project project) {
        model.addAttribute("project", project);
        model.addAttribute("statuses", ProjectStatus.values());
        return "admin/projects/form";
    }
}
