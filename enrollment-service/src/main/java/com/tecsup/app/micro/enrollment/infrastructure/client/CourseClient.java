package com.tecsup.app.micro.enrollment.infrastructure.client;

import com.tecsup.app.micro.enrollment.domain.exception.ExternalServiceException;
import com.tecsup.app.micro.enrollment.infrastructure.client.dto.CourseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

/**
 * Cliente REST (síncrono) hacia course-service usando RestTemplate
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CourseClient {

    private final RestTemplate restTemplate;

    @Value("${course.service.url}")
    private String courseServiceUrl;

    /**
     * Consulta un curso por id. Vacío si no existe (404).
     */
    public Optional<CourseDTO> getCourseById(Long courseId) {
        String url = this.courseServiceUrl + "/api/courses/" + courseId;
        log.info("Llamando a course-service: {}", url);

        try {
            CourseDTO course = restTemplate.getForObject(url, CourseDTO.class);
            log.info("Curso obtenido de course-service: {}", course);
            return Optional.ofNullable(course);
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Curso {} no existe en course-service", courseId);
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error llamando a course-service: {}", e.getMessage());
            throw new ExternalServiceException("Error llamando a course-service: " + e.getMessage());
        }
    }
}
