package com.tecsup.app.micro.enrollment.infrastructure.messaging.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecsup.app.micro.enrollment.domain.model.Enrollment;
import com.tecsup.app.micro.enrollment.infrastructure.messaging.event.EnrollmentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Productor Kafka: emite eventos de matrícula al topic lms.enrollment.events
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EnrollmentEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.topics.enrollment}")
    private String enrollmentTopic;

    public void publishEnrollmentCreated(Enrollment enrollment) {
        send("ENROLLMENT_CREATED", enrollment);
    }

    public void publishEnrollmentUpdated(Enrollment enrollment) {
        send("ENROLLMENT_UPDATED", enrollment);
    }

    private void send(String eventType, Enrollment enrollment) {
        EnrollmentEvent event = EnrollmentEvent.builder()
                .eventType(eventType)
                .enrollmentId(enrollment.getId())
                .userId(enrollment.getUserId())
                .courseId(enrollment.getCourseId())
                .status(enrollment.getStatus().name())
                .occurredAt(LocalDateTime.now().toString())
                .build();

        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(enrollmentTopic, String.valueOf(enrollment.getId()), payload);
            log.info("{} enviado al topic {}: {}", eventType, enrollmentTopic, payload);
        } catch (JsonProcessingException e) {
            log.error("Error serializando EnrollmentEvent", e);
        }
    }
}
