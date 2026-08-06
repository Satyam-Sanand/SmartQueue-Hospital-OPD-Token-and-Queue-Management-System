package com.smartqueue.repository;

import com.smartqueue.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Replaces PatientDAO. */
public interface PatientRepository extends JpaRepository<Patient, Integer> {

    // Equivalent of: SELECT * FROM patients WHERE name LIKE ? OR phone LIKE ?
    // ORDER BY created_at DESC LIMIT 20
    List<Patient> findTop20ByNameContainingIgnoreCaseOrPhoneContainingOrderByCreatedAtDesc(
            String name, String phone);
}
