package com.tecsup.app.micro.notification.infrastructure.messaging.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Evento consumido del topic lms.course.events
 * eventType: COURSE_PUBLISHED
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoursePublishedEvent {

    private String eventType;
    private Long courseId;
    private String title;
    private String occurredAt;
}
