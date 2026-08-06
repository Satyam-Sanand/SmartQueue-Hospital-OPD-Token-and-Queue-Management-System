package com.smartqueue.controller;

import com.smartqueue.service.DepartmentService;
import com.smartqueue.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Replaces DashboardServlet.
 * By the time this method runs, Spring Security has ALREADY verified
 * the session is authenticated (see SecurityConfig) -- no manual
 * "if (session.getAttribute("user") == null)" check needed here.
 */
@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final TokenService tokenService;
    private final DepartmentService departmentService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("waitingTokens", tokenService.getTodayWaiting());
        model.addAttribute("departments", departmentService.getAllActive());
        model.addAttribute("summary", tokenService.getDailySummary());
        return "dashboard";
    }
}
