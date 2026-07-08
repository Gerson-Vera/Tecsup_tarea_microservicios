package com.tecsup.app.micro.course.infrastructure.messaging.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Evento publicado en el topic lms.course.events
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoursePublishedEvent {

    private String eventType;   // COURSE_PUBLISHED
    private Long courseId;
    private String title;
    private String occurredAt;  // ISO-8601
}
