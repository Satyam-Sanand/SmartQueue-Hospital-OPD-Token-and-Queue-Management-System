package com.smartqueue.repository;

import com.smartqueue.entity.AdminUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Replaces AdminDAO. Used by CustomUserDetailsService for Spring Security login. */
public interface AdminUserRepository extends JpaRepository<AdminUser, Integer> {

    Optional<AdminUser> findByUsernameAndActiveTrue(String username);
}
