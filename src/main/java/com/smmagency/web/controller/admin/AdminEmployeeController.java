package com.smmagency.web.controller.admin;

import com.smmagency.web.FormErrors;
import com.smmagency.exception.AppException;
import com.smmagency.model.Employee;
import com.smmagency.model.Role;
import com.smmagency.service.DepartmentService;
import com.smmagency.service.EmployeeService;
import com.smmagency.web.form.EmployeeForm;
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
@RequestMapping("/admin/employees")
public class AdminEmployeeController {

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;

    public AdminEmployeeController(EmployeeService employeeService, DepartmentService departmentService) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Role role,
                       @RequestParam(required = false) Long departmentId,
                       @RequestParam(required = false, defaultValue = "name") String sort,
                       Model model) {
        model.addAttribute("employees", employeeService.search(q, role, departmentId, sort));
        model.addAttribute("roles", Role.values());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("q", q);
        model.addAttribute("selectedRole", role);
        model.addAttribute("selectedDepartmentId", departmentId);
        model.addAttribute("sort", sort);
        return "admin/employees/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        model.addAttribute("employee", employeeService.getById(id));
        return "admin/employees/view";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        return showForm(model, new EmployeeForm(), null);
    }

    @PostMapping
    public String create(@ModelAttribute("form") EmployeeForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        try {
            FormErrors.check(binding);
            Employee saved = employeeService.create(form.toEmployee());
            redirect.addFlashAttribute("success", "Employee " + saved.getFullName() + " added");
            return "redirect:/admin/employees/" + saved.getId();
        } catch (AppException ex) {
            FormErrors.addTo(model, ex);
            return showForm(model, form, null);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        return showForm(model, EmployeeForm.from(employeeService.getById(id)), id);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("form") EmployeeForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        try {
            FormErrors.check(binding);
            employeeService.update(id, form.toEmployee());
            redirect.addFlashAttribute("success", "Changes saved");
            return "redirect:/admin/employees/" + id;
        } catch (AppException ex) {
            FormErrors.addTo(model, ex);
            return showForm(model, form, id);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        employeeService.delete(id);
        redirect.addFlashAttribute("success", "Employee deleted");
        return "redirect:/admin/employees";
    }

    private String showForm(Model model, EmployeeForm form, Long employeeId) {
        model.addAttribute("form", form);
        model.addAttribute("employeeId", employeeId);
        model.addAttribute("roles", Role.values());
        model.addAttribute("departments", departmentService.findAll());
        return "admin/employees/form";
    }
}
