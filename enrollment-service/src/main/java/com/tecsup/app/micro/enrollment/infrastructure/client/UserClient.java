package com.tecsup.app.micro.enrollment.infrastructure.client;

import com.tecsup.app.micro.enrollment.domain.exception.ExternalServiceException;
import com.tecsup.app.micro.enrollment.infrastructure.client.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

/**
 * Cliente REST (síncrono) hacia user-service usando RestTemplate
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class UserClient {

    private final RestTemplate restTemplate;

    @Value("${user.service.url}")
    private String userServiceUrl;

    /**
     * Consulta un usuario por id. Vacío si no existe (404).
     */
    public Optional<UserDTO> getUserById(Long userId) {
        String url = this.userServiceUrl + "/api/users/" + userId;
        log.info("Llamando a user-service: {}", url);

        try {
            UserDTO user = restTemplate.getForObject(url, UserDTO.class);
            log.info("Usuario obtenido de user-service: {}", user);
            return Optional.ofNullable(user);
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Usuario {} no existe en user-service", userId);
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error llamando a user-service: {}", e.getMessage());
            throw new ExternalServiceException("Error llamando a user-service: " + e.getMessage());
        }
    }
}
