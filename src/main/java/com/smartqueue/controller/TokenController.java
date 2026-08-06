package com.smartqueue.controller;

import com.smartqueue.dto.TokenGenerationForm;
import com.smartqueue.entity.Patient;
import com.smartqueue.entity.Token;
import com.smartqueue.service.DepartmentService;
import com.smartqueue.service.TokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Replaces TokenServlet, which used a single class with an
 * "action" request parameter (?action=new, ?action=generate,
 * ?action=callNext, ...) and a big if/else chain to dispatch.
 *
 * Spring MVC replaces that dispatch entirely with distinct,
 * self-documenting @GetMapping / @PostMapping methods and path
 * variables -- no manual "switch (action)" needed.
 */
@Controller
@RequiredArgsConstructor
public class TokenController {

    private final TokenService tokenService;
    private final DepartmentService departmentService;

    // Old: TokenServlet.doGet() with action=new
    @GetMapping("/token/new")
    public String newTokenForm(Model model) {
        model.addAttribute("departments", departmentService.getAllActive());
        model.addAttribute("tokenGenerationForm", new TokenGenerationForm());
        return "generate_token";
    }

    // Old: TokenServlet.doPost() with action=generate
    // (PatientDAO.insert() + TokenDAO.generateToken() combined)
    @PostMapping("/token/generate")
    public String generate(@Valid @ModelAttribute TokenGenerationForm form,
                            BindingResult bindingResult,
                            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.getAllActive());
            return "generate_token";
        }

        Patient patient = new Patient();
        patient.setName(form.getName());
        patient.setAge(form.getAge());
        patient.setGender(form.getGender());
        patient.setPhone(form.getPhone());
        patient.setEmail(form.getEmail());

        // Note: for clean separation we'd normally inject PatientService here
        // directly, but token generation needs the saved patient's ID first --
        // TokenService.generateToken() handles both steps inside one
        // @Transactional boundary (see TokenService).
        Token token = tokenService.generateTokenForNewPatient(patient, form.getDeptId(), form.getDoctorId());

        model.addAttribute("token", token);
        return "token_slip";
    }

    // Old: TokenServlet.doGet() with action=queue (optional ?deptId=)
    @GetMapping("/token/queue")
    public String queue(@RequestParam(required = false) Integer deptId, Model model) {
        model.addAttribute("departments", departmentService.getAllActive());
        model.addAttribute("selectedDeptId", deptId);
        model.addAttribute("tokens", deptId != null
                ? tokenService.getTodayByDept(deptId)
                : tokenService.getTodayWaiting());
        return "queue";
    }

    // Old: POST /token?action=callNext  (POST-Redirect-GET pattern preserved)
    @PostMapping("/token/{id}/call-next")
    public String callNext(@PathVariable("id") Integer tokenId, RedirectAttributes redirectAttributes) {
        boolean updated = tokenService.callNext(tokenId);
        if (!updated) {
            redirectAttributes.addFlashAttribute("error", "Token could not be called (already in progress or invalid).");
        }
        return "redirect:/token/queue";
    }

    // Old: POST /token?action=complete
    @PostMapping("/token/{id}/complete")
    public String complete(@PathVariable("id") Integer tokenId, RedirectAttributes redirectAttributes) {
        boolean updated = tokenService.complete(tokenId);
        if (!updated) {
            redirectAttributes.addFlashAttribute("error", "Token could not be marked complete.");
        }
        return "redirect:/token/queue";
    }

    // Old: POST /token?action=cancel
    @PostMapping("/token/{id}/cancel")
    public String cancel(@PathVariable("id") Integer tokenId, RedirectAttributes redirectAttributes) {
        boolean updated = tokenService.cancel(tokenId);
        if (!updated) {
            redirectAttributes.addFlashAttribute("error", "Token could not be cancelled.");
        }
        return "redirect:/token/queue";
    }
}
