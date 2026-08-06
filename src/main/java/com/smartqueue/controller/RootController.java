package com.smartqueue.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Handles the bare context-root URL (http://localhost:8080/SmartQueue/).
 * Spring Security will bounce unauthenticated users to /login
 * automatically, and authenticated users land on /dashboard --
 * mirroring how the original project's index.jsp just forwarded
 * straight into the app.
 */
@Controller
public class RootController {

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }
}
