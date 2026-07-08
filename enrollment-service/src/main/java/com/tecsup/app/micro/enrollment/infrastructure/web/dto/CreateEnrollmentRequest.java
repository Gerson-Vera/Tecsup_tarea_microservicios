package com.tecsup.app.micro.enrollment.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateEnrollmentRequest {

    @NotNull(message = "El userId es obligatorio")
    private Long userId;

    @NotNull(message = "El courseId es obligatorio")
    private Long courseId;
}
