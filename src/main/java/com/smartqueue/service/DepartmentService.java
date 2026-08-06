package com.smartqueue.service;

import com.smartqueue.entity.Department;
import com.smartqueue.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Replaces DepartmentDAO. */
@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Transactional(readOnly = true)
    public List<Department> getAllActive() {
        return departmentRepository.findByActiveTrueOrderByDeptNameAsc();
    }

    @Transactional(readOnly = true)
    public Department getReferenceById(Integer id) {
        return departmentRepository.getReferenceById(id);
    }
}
