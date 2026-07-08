package com.tecsup.app.micro.enrollment.infrastructure.web.mapper;

import com.tecsup.app.micro.enrollment.domain.model.Enrollment;
import com.tecsup.app.micro.enrollment.infrastructure.web.dto.EnrollmentResponse;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper entre DTOs web y modelo de dominio
 */
@Component
public class EnrollmentDtoMapper {

    public EnrollmentResponse toResponse(Enrollment enrollment) {
        return EnrollmentResponse.builder()
                .id(enrollment.getId())
                .userId(enrollment.getUserId())
                .courseId(enrollment.getCourseId())
                .status(enrollment.getStatus().name())
                .createdAt(enrollment.getCreatedAt())
                .build();
    }

    public List<EnrollmentResponse> toResponseList(List<Enrollment> enrollments) {
        return enrollments.stream().map(this::toResponse).toList();
    }
}
