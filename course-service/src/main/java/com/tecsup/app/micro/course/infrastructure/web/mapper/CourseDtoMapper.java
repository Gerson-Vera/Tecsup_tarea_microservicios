package com.tecsup.app.micro.course.infrastructure.web.mapper;

import com.tecsup.app.micro.course.domain.model.Course;
import com.tecsup.app.micro.course.infrastructure.web.dto.CourseResponse;
import com.tecsup.app.micro.course.infrastructure.web.dto.CreateCourseRequest;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper entre DTOs web y modelo de dominio
 */
@Component
public class CourseDtoMapper {

    public Course toDomain(CreateCourseRequest request) {
        return Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .build();
    }

    public CourseResponse toResponse(Course course) {
        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .published(course.getPublished())
                .createdAt(course.getCreatedAt())
                .build();
    }

    public List<CourseResponse> toResponseList(List<Course> courses) {
        return courses.stream().map(this::toResponse).toList();
    }
}
