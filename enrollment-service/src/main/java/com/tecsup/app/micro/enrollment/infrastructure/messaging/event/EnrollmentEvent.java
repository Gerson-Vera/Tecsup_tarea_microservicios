package com.tecsup.app.micro.enrollment.infrastructure.messaging.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Evento publicado en el topic lms.enrollment.events
 * eventType: ENROLLMENT_CREATED | ENROLLMENT_UPDATED
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentEvent {

    private String eventType;
    private Long enrollmentId;
    private Long userId;
    private Long courseId;
    private String status;
    private String occurredAt;  // ISO-8601
}
