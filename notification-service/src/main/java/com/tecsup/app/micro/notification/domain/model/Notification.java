package com.tecsup.app.micro.notification.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Notification Domain Model (Core Business Entity)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    private Long id;
    private Long userId;    // null = notificación general (broadcast)
    private String message;
    private Boolean sent;
    private LocalDateTime createdAt;
}
