package com.tecsup.app.micro.course.infrastructure.web.controller;

import com.tecsup.app.micro.course.application.service.CourseApplicationService;
import com.tecsup.app.micro.course.domain.model.Course;
import com.tecsup.app.micro.course.infrastructure.web.dto.CourseResponse;
import com.tecsup.app.micro.course.infrastructure.web.dto.CreateCourseRequest;
import com.tecsup.app.micro.course.infrastructure.web.mapper.CourseDtoMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST de Cursos
 */
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@Slf4j
public class CourseController {

    private final CourseApplicationService courseApplicationService;
    private final CourseDtoMapper courseDtoMapper;

    /**
     * Lista todos los cursos
     */
    @GetMapping
    public ResponseEntity<List<CourseResponse>> getAllCourses() {
        log.info("REST request to get all courses");
        List<Course> courses = courseApplicationService.getAllCourses();
        return ResponseEntity.ok(courseDtoMapper.toResponseList(courses));
    }

    /**
     * Obtiene un curso por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> getCourseById(@PathVariable Long id) {
        log.info("REST request to get course by id: {}", id);
        Course course = courseApplicationService.getCourseById(id);
        return ResponseEntity.ok(courseDtoMapper.toResponse(course));
    }

    /**
     * Crea un nuevo curso
     */
    @PostMapping
    public ResponseEntity<CourseResponse> createCourse(@Valid @RequestBody CreateCourseRequest request) {
        log.info("REST request to create course: {}", request.getTitle());
        Course course = courseDtoMapper.toDomain(request);
        Course createdCourse = courseApplicationService.createCourse(course);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseDtoMapper.toResponse(createdCourse));
    }

    /**
     * Publica un curso y emite CoursePublishedEvent a Kafka
     */
    @PostMapping("/{id}/publish")
    public ResponseEntity<CourseResponse> publishCourse(@PathVariable Long id) {
        log.info("REST request to publish course with id: {}", id);
        Course publishedCourse = courseApplicationService.publishCourse(id);
        return ResponseEntity.ok(courseDtoMapper.toResponse(publishedCourse));
    }

    /**
     * Endpoint de salud
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Course Service running!");
    }
}
