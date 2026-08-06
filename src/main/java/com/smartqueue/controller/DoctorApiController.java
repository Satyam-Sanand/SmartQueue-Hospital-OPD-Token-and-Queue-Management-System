package com.smartqueue.controller;

import com.smartqueue.dto.DoctorDTO;
import com.smartqueue.entity.Doctor;
import com.smartqueue.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Replaces DoctorFetchServlet.
 *
 * Old: manually built a JSON string with StringBuilder and wrote it
 * to resp.getWriter(), setting content-type by hand.
 *
 * New: @RestController + returning a List<DoctorDTO> is enough --
 * Spring's Jackson integration serializes it to JSON automatically,
 * with the correct "application/json" content type set for you.
 * The frontend's fetch('/api/doctors?deptId=X') call needs no changes.
 */
@RestController
@RequiredArgsConstructor
public class DoctorApiController {

    private final DoctorService doctorService;

    @GetMapping("/api/doctors")
    public List<DoctorDTO> getDoctorsByDept(@RequestParam Integer deptId) {
        return doctorService.getByDept(deptId).stream()
                .map(this::toDto)
                .toList();
    }

    private DoctorDTO toDto(Doctor d) {
        return new DoctorDTO(d.getDoctorId(), d.getName(), d.getSpeciality());
    }
}
