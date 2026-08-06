package com.smartqueue.repository;

import com.smartqueue.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Replaces DoctorDAO. */
public interface DoctorRepository extends JpaRepository<Doctor, Integer> {

    List<Doctor> findByDepartment_DeptIdAndAvailableTrue(Integer deptId);
}
