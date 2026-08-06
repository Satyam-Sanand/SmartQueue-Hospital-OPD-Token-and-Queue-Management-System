package com.smartqueue.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Only renders the login VIEW. The actual authentication POST is
 * intercepted and handled entirely by Spring Security's filter
 * chain (see SecurityConfig.formLogin()) -- there is no
 * LoginServlet.doPost() equivalent here at all; that logic now
 * lives declaratively in configuration instead of application code.
 */
@Controller
public class LoginController {

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
}
