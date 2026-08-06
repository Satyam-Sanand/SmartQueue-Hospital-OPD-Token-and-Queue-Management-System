package com.smartqueue.config;

import com.smartqueue.repository.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Replaces AdminDAO.authenticate().
 *
 * Spring Security calls loadUserByUsername() automatically during
 * the login POST -- we never write the comparison logic ourselves;
 * DaoAuthenticationProvider (wired in SecurityConfig) takes the
 * AdminUser returned here and checks the submitted password against
 * getPassword() (the BCrypt hash) using the configured PasswordEncoder.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final AdminUserRepository adminUserRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return adminUserRepository.findByUsernameAndActiveTrue(username)
                .orElseThrow(() -> new UsernameNotFoundException("No such user: " + username));
    }
}
