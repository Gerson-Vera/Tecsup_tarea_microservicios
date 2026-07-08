package com.tecsup.app.micro.notification.infrastructure.persistence.repository;

import com.tecsup.app.micro.notification.domain.model.Notification;
import com.tecsup.app.micro.notification.domain.repository.NotificationRepository;
import com.tecsup.app.micro.notification.infrastructure.persistence.entity.NotificationEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Adaptador de persistencia: implementa el puerto del dominio con JPA
 */
@Repository
@RequiredArgsConstructor
public class NotificationRepositoryImpl implements NotificationRepository {

    private final JpaNotificationRepository jpaNotificationRepository;

    @Override
    public List<Notification> findAll() {
        return jpaNotificationRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Notification> findByUserId(Long userId) {
        return jpaNotificationRepository.findByUserId(userId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Notification save(Notification notification) {
        NotificationEntity entity = toEntity(notification);
        return toDomain(jpaNotificationRepository.save(entity));
    }

    private Notification toDomain(NotificationEntity entity) {
        return Notification.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .message(entity.getMessage())
                .sent(entity.getSent())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private NotificationEntity toEntity(Notification notification) {
        return NotificationEntity.builder()
                .id(notification.getId())
                .userId(notification.getUserId())
                .message(notification.getMessage())
                .sent(notification.getSent())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
