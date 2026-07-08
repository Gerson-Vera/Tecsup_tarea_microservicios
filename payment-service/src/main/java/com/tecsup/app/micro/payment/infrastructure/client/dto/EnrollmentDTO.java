package com.tecsup.app.micro.payment.infrastructure.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Respuesta del enrollment-service (GET /api/enrollments/{id})
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class EnrollmentDTO {

    private Long id;
    private Long userId;
    private Long courseId;
    private String status;
}
