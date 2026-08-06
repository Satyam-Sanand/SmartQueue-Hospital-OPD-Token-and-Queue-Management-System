package com.smartqueue.service;

import com.smartqueue.entity.Patient;
import com.smartqueue.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Replaces PatientDAO. */
@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;

    @Transactional
    public Patient save(Patient patient) {
        return patientRepository.save(patient);
    }

    @Transactional(readOnly = true)
    public Patient getReferenceById(Integer id) {
        // getReferenceById returns a lazy proxy without hitting the DB --
        // fine here since we only need it to set the FK on Token.
        return patientRepository.getReferenceById(id);
    }

    @Transactional(readOnly = true)
    public List<Patient> search(String query) {
        return patientRepository
                .findTop20ByNameContainingIgnoreCaseOrPhoneContainingOrderByCreatedAtDesc(query, query);
    }
}
