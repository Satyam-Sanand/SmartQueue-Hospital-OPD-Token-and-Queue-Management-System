package com.smartqueue.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Implements Spring Security's UserDetails directly.
 *
 * This replaces:
 *   - AdminDAO.authenticate()   -> Spring Security's DaoAuthenticationProvider
 *   - PasswordUtil.sha256()     -> BCryptPasswordEncoder (see SecurityConfig)
 *   - manual session.setAttribute("user", user) -> Spring Security's SecurityContext
 *   - AuthFilter                -> Spring Security's filter chain
 *
 * Note: passwordHash here stores a BCrypt hash, not SHA-256, since
 * BCrypt is the correct choice for password storage (see interview
 * notes from the original project's "how would you improve this" answer).
 */
@Entity
@Table(name = "admin_users")
@Getter
@Setter
@NoArgsConstructor
public class AdminUser implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "role", nullable = false, length = 20)
    private String role; // RECEPTIONIST | DOCTOR | ADMIN

    @Column(name = "is_active")
    private boolean active = true;

    // ── Spring Security UserDetails contract ───────────────────

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return active; }
}
