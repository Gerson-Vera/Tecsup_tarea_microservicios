package com.tecsup.app.micro.notification.infrastructure.messaging.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Evento consumido del topic lms.enrollment.events
 * eventType: ENROLLMENT_CREATED | ENROLLMENT_UPDATED
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class EnrollmentEvent {

    private String eventType;
    private Long enrollmentId;
    private Long userId;
    private Long courseId;
    private String status;
    private String occurredAt;
}
