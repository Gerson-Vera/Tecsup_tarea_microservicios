package com.tecsup.app.micro.notification.domain.repository;

import com.tecsup.app.micro.notification.domain.model.Notification;

import java.util.List;

/**
 * Puerto de salida (repositorio de dominio)
 */
public interface NotificationRepository {

    List<Notification> findAll();

    List<Notification> findByUserId(Long userId);

    Notification save(Notification notification);
}
