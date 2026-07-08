package com.tecsup.app.micro.notification.application.service;

import com.tecsup.app.micro.notification.domain.model.Notification;
import com.tecsup.app.micro.notification.domain.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de Aplicación de Notificaciones
 * Registra y "envía" las notificaciones generadas por los eventos Kafka
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationApplicationService {

    private final NotificationRepository notificationRepository;

    @Transactional(readOnly = true)
    public List<Notification> getNotifications(Long userId) {
        if (userId != null) {
            return notificationRepository.findByUserId(userId);
        }
        return notificationRepository.findAll();
    }

    /**
     * Caso de uso: enviar notificación.
     * En este trabajo el "envío" se simula: se persiste la notificación
     * con sent=true y se registra en el log.
     */
    @Transactional
    public Notification sendNotification(Long userId, String message) {
        Notification notification = Notification.builder()
                .userId(userId)
                .message(message)
                .sent(true)
                .build();

        Notification saved = notificationRepository.save(notification);
        log.info("📧 Notificación enviada [id={}, userId={}]: {}", saved.getId(), userId, message);
        return saved;
    }
}
