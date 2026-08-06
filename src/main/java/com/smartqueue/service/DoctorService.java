package com.smartqueue.service;

import com.smartqueue.entity.Doctor;
import com.smartqueue.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Replaces DoctorDAO. */
@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;

    @Transactional(readOnly = true)
    public List<Doctor> getByDept(Integer deptId) {
        return doctorRepository.findByDepartment_DeptIdAndAvailableTrue(deptId);
    }

    @Transactional(readOnly = true)
    public Doctor getReferenceById(Integer id) {
        return doctorRepository.getReferenceById(id);
    }
}
