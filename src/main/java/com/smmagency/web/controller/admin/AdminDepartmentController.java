package com.smmagency.web.controller.admin;

import com.smmagency.web.FormErrors;
import com.smmagency.exception.AppException;
import com.smmagency.model.Department;
import com.smmagency.service.DepartmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/departments")
public class AdminDepartmentController {

    private final DepartmentService departmentService;

    public AdminDepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("departments", departmentService.findAll());
        return "admin/departments/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("department", new Department());
        return "admin/departments/form";
    }

    @PostMapping
    public String create(@ModelAttribute Department department, Model model, RedirectAttributes redirect) {
        try {
            departmentService.save(department);
            redirect.addFlashAttribute("success", "Department '" + department.getName() + "' created");
            return "redirect:/admin/departments";
        } catch (AppException ex) {
            FormErrors.addTo(model, ex);
            return "admin/departments/form";
        }
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        model.addAttribute("department", departmentService.getById(id));
        return "admin/departments/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Department department,
                         Model model, RedirectAttributes redirect) {
        department.setId(id);
        try {
            departmentService.save(department);
            redirect.addFlashAttribute("success", "Department saved");
            return "redirect:/admin/departments";
        } catch (AppException ex) {
            FormErrors.addTo(model, ex);
            department.setEmployees(departmentService.getById(id).getEmployees());
            return "admin/departments/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            departmentService.delete(id);
            redirect.addFlashAttribute("success", "Department deleted");
        } catch (AppException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/departments";
    }
}
