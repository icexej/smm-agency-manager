package com.smmagency.web.controller.admin;

import com.smmagency.exception.AppException;
import com.smmagency.model.RequestStatus;
import com.smmagency.service.EmployeeRequestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/requests")
public class AdminRequestController {

    private final EmployeeRequestService requestService;

    public AdminRequestController(EmployeeRequestService requestService) {
        this.requestService = requestService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) RequestStatus status, Model model) {
        model.addAttribute("requests", requestService.findAll(status));
        model.addAttribute("statuses", RequestStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/requests/list";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, @RequestParam(required = false) String comment,
                          RedirectAttributes redirect) {
        try {
            requestService.approve(id, comment);
            redirect.addFlashAttribute("success", "Request #" + id + " approved");
        } catch (AppException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/requests";
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, @RequestParam(required = false) String comment,
                         RedirectAttributes redirect) {
        try {
            requestService.reject(id, comment);
            redirect.addFlashAttribute("success", "Request #" + id + " rejected");
        } catch (AppException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/requests";
    }
}
