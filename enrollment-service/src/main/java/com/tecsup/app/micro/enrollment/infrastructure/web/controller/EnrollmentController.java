package com.tecsup.app.micro.enrollment.infrastructure.web.controller;

import com.tecsup.app.micro.enrollment.application.service.EnrollmentApplicationService;
import com.tecsup.app.micro.enrollment.domain.model.Enrollment;
import com.tecsup.app.micro.enrollment.infrastructure.web.dto.CreateEnrollmentRequest;
import com.tecsup.app.micro.enrollment.infrastructure.web.dto.EnrollmentResponse;
import com.tecsup.app.micro.enrollment.infrastructure.web.mapper.EnrollmentDtoMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST de Matrículas
 */
@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
@Slf4j
public class EnrollmentController {

    private final EnrollmentApplicationService enrollmentApplicationService;
    private final EnrollmentDtoMapper enrollmentDtoMapper;

    /**
     * Crea una matrícula (valida usuario y curso vía RestTemplate,
     * queda en PENDING_PAYMENT y publica EnrollmentCreatedEvent)
     */
    @PostMapping
    public ResponseEntity<EnrollmentResponse> createEnrollment(
            @Valid @RequestBody CreateEnrollmentRequest request) {
        log.info("REST request to create enrollment: userId={}, courseId={}",
                request.getUserId(), request.getCourseId());
        Enrollment enrollment = enrollmentApplicationService
                .createEnrollment(request.getUserId(), request.getCourseId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(enrollmentDtoMapper.toResponse(enrollment));
    }

    /**
     * Consulta una matrícula por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentResponse> getEnrollmentById(@PathVariable Long id) {
        log.info("REST request to get enrollment by id: {}", id);
        Enrollment enrollment = enrollmentApplicationService.getEnrollmentById(id);
        return ResponseEntity.ok(enrollmentDtoMapper.toResponse(enrollment));
    }

    /**
     * Lista matrículas (opcionalmente filtradas por usuario: ?userId=)
     */
    @GetMapping
    public ResponseEntity<List<EnrollmentResponse>> getEnrollments(
            @RequestParam(required = false) Long userId) {
        log.info("REST request to get enrollments, userId={}", userId);
        List<Enrollment> enrollments = enrollmentApplicationService.getEnrollments(userId);
        return ResponseEntity.ok(enrollmentDtoMapper.toResponseList(enrollments));
    }

    /**
     * Endpoint de salud
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Enrollment Service running!");
    }
}
