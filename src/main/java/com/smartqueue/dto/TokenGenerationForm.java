package com.smartqueue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * Backs the "Generate Token" form (generate_token.html).
 * Combines patient fields + department/doctor selection in one
 * object, since Thymeleaf's th:object binds a whole form to a
 * single backing bean -- cleaner than reading raw request
 * parameters by hand like the original TokenServlet did.
 */
@Getter
@Setter
public class TokenGenerationForm {

    @NotBlank(message = "Patient name is required")
    private String name;

    @NotNull(message = "Age is required")
    private Integer age;

    @NotBlank
    private String gender;

    @NotBlank(message = "Phone number is required")
    private String phone;

    private String email;

    @NotNull(message = "Please select a department")
    private Integer deptId;

    @NotNull(message = "Please select a doctor")
    private Integer doctorId;
}
