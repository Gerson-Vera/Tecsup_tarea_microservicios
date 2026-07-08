package com.tecsup.app.micro.notification.infrastructure.web.controller;

import com.tecsup.app.micro.notification.application.service.NotificationApplicationService;
import com.tecsup.app.micro.notification.domain.model.Notification;
import com.tecsup.app.micro.notification.infrastructure.web.dto.NotificationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST de Notificaciones
 * (solo lectura: las notificaciones se crean al consumir eventos Kafka)
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationApplicationService notificationApplicationService;

    /**
     * Lista notificaciones (opcionalmente por usuario: ?userId=)
     */
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getNotifications(
            @RequestParam(required = false) Long userId) {
        log.info("REST request to get notifications, userId={}", userId);
        List<Notification> notifications = notificationApplicationService.getNotifications(userId);
        List<NotificationResponse> response = notifications.stream()
                .map(n -> NotificationResponse.builder()
                        .id(n.getId())
                        .userId(n.getUserId())
                        .message(n.getMessage())
                        .sent(n.getSent())
                        .createdAt(n.getCreatedAt())
                        .build())
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint de salud
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Notification Service running!");
    }
}
