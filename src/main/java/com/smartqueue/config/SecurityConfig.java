package com.smartqueue.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Replaces AuthFilter entirely.
 *
 * Old approach: a hand-written Filter mapped to /* that checks
 * session.getAttribute("user") on every request, with a manually
 * maintained whitelist of public URLs (login, css, js).
 *
 * New approach: Spring Security's filter chain does this
 * declaratively. authorizeHttpRequests() below IS the whitelist --
 * everything not listed as permitAll() requires authentication,
 * enforced before the request ever reaches a @Controller.
 *
 * Note: CustomUserDetailsService is NOT injected here directly.
 * Spring Boot auto-detects it as the sole UserDetailsService bean
 * in the application context and wires it into DaoAuthenticationProvider
 * automatically, together with the PasswordEncoder bean below.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Replaces PasswordUtil.sha256(). BCrypt is deliberately slow
        // and automatically salted -- the exact fix the original
        // project's "how would you improve this" answer called for.
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**", "/js/**", "/webjars/**").permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")   // Spring Security handles the POST itself
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .permitAll()
            )
            // CSRF stays ON by default (recommended). Thymeleaf's
            // th:action on <form> tags auto-includes the CSRF token,
            // so no extra work is needed in the views.
            ;

        return http.build();
    }
}

