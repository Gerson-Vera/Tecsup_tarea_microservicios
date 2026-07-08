package com.tecsup.app.micro.course.infrastructure.messaging.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecsup.app.micro.course.domain.model.Course;
import com.tecsup.app.micro.course.infrastructure.messaging.event.CoursePublishedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Productor Kafka: emite eventos de curso al topic lms.course.events
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CourseEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.topics.course}")
    private String courseTopic;

    public void publishCoursePublished(Course course) {
        CoursePublishedEvent event = CoursePublishedEvent.builder()
                .eventType("COURSE_PUBLISHED")
                .courseId(course.getId())
                .title(course.getTitle())
                .occurredAt(LocalDateTime.now().toString())
                .build();

        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(courseTopic, String.valueOf(course.getId()), payload);
            log.info("CoursePublishedEvent enviado al topic {}: {}", courseTopic, payload);
        } catch (JsonProcessingException e) {
            log.error("Error serializando CoursePublishedEvent", e);
        }
    }
}
