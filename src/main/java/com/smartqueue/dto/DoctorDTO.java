package com.smartqueue.dto;

/**
 * Response shape for GET /api/doctors?deptId=X.
 *
 * Old approach: DoctorFetchServlet built this JSON by hand with
 * StringBuilder + manual escaping.
 * New approach: Jackson (bundled with spring-boot-starter-web)
 * serializes this record to JSON automatically -- just return it
 * from a @RestController method.
 */
public record DoctorDTO(Integer doctorId, String name, String speciality) {
}
