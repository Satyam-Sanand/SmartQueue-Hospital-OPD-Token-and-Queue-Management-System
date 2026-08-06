package com.smartqueue.repository;

import com.smartqueue.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Replaces DepartmentDAO entirely.
 * Spring Data JPA generates the implementation at runtime from the
 * method name alone -- no SQL, no ResultSet mapping to write.
 *
 * Old:  "SELECT ... FROM departments WHERE is_active = TRUE ORDER BY dept_name"
 * New:  the single line below.
 */
public interface DepartmentRepository extends JpaRepository<Department, Integer> {

    List<Department> findByActiveTrueOrderByDeptNameAsc();
}
