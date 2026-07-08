package com.tecsup.app.micro.payment.infrastructure.client;

import com.tecsup.app.micro.payment.domain.exception.ExternalServiceException;
import com.tecsup.app.micro.payment.infrastructure.client.dto.EnrollmentDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

/**
 * Cliente REST (síncrono) hacia enrollment-service usando RestTemplate
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EnrollmentClient {

    private final RestTemplate restTemplate;

    @Value("${enrollment.service.url}")
    private String enrollmentServiceUrl;

    /**
     * Consulta una matrícula por id. Vacío si no existe (404).
     */
    public Optional<EnrollmentDTO> getEnrollmentById(Long enrollmentId) {
        String url = this.enrollmentServiceUrl + "/api/enrollments/" + enrollmentId;
        log.info("Llamando a enrollment-service: {}", url);

        try {
            EnrollmentDTO enrollment = restTemplate.getForObject(url, EnrollmentDTO.class);
            log.info("Matrícula obtenida de enrollment-service: {}", enrollment);
            return Optional.ofNullable(enrollment);
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Matrícula {} no existe en enrollment-service", enrollmentId);
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error llamando a enrollment-service: {}", e.getMessage());
            throw new ExternalServiceException("Error llamando a enrollment-service: " + e.getMessage());
        }
    }
}
