package com.tecsup.app.micro.notification.infrastructure.messaging.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecsup.app.micro.notification.application.service.NotificationApplicationService;
import com.tecsup.app.micro.notification.infrastructure.messaging.event.CoursePublishedEvent;
import com.tecsup.app.micro.notification.infrastructure.messaging.event.EnrollmentEvent;
import com.tecsup.app.micro.notification.infrastructure.messaging.event.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor Kafka: escucha los eventos de negocio del LMS
 * y genera las notificaciones correspondientes.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class LmsEventConsumer {

    private final ObjectMapper objectMapper;
    private final NotificationApplicationService notificationApplicationService;

    /**
     * EnrollmentCreatedEvent / EnrollmentUpdatedEvent
     */
    @KafkaListener(topics = "${app.kafka.topics.enrollment}", groupId = "${spring.kafka.consumer.group-id}")
    public void onEnrollmentEvent(String message) {
        log.info("Evento de matrícula recibido: {}", message);
        try {
            EnrollmentEvent event = objectMapper.readValue(message, EnrollmentEvent.class);

            String text;
            if ("ENROLLMENT_CREATED".equals(event.getEventType())) {
                text = String.format(
                        "Tu matrícula #%d al curso %d fue registrada y está pendiente de pago.",
                        event.getEnrollmentId(), event.getCourseId());
            } else if ("CONFIRMED".equals(event.getStatus())) {
                text = String.format(
                        "¡Felicidades! Tu matrícula #%d al curso %d fue CONFIRMADA.",
                        event.getEnrollmentId(), event.getCourseId());
            } else {
                text = String.format(
                        "Tu matrícula #%d al curso %d fue CANCELADA (pago rechazado).",
                        event.getEnrollmentId(), event.getCourseId());
            }

            notificationApplicationService.sendNotification(event.getUserId(), text);
        } catch (Exception e) {
            log.error("Error procesando evento de matrícula: {}", e.getMessage(), e);
        }
    }

    /**
     * PaymentApprovedEvent / PaymentRejectedEvent
     */
    @KafkaListener(topics = "${app.kafka.topics.payment}", groupId = "${spring.kafka.consumer.group-id}")
    public void onPaymentEvent(String message) {
        log.info("Evento de pago recibido: {}", message);
        try {
            PaymentEvent event = objectMapper.readValue(message, PaymentEvent.class);

            String result = "PAYMENT_APPROVED".equals(event.getEventType())
                    ? "APROBADO" : "RECHAZADO";
            String text = String.format(
                    "Tu pago #%d de S/ %s por la matrícula #%d fue %s.",
                    event.getPaymentId(), event.getAmount(), event.getEnrollmentId(), result);

            notificationApplicationService.sendNotification(event.getUserId(), text);
        } catch (Exception e) {
            log.error("Error procesando evento de pago: {}", e.getMessage(), e);
        }
    }

    /**
     * CoursePublishedEvent (opcional)
     */
    @KafkaListener(topics = "${app.kafka.topics.course}", groupId = "${spring.kafka.consumer.group-id}")
    public void onCourseEvent(String message) {
        log.info("Evento de curso recibido: {}", message);
        try {
            CoursePublishedEvent event = objectMapper.readValue(message, CoursePublishedEvent.class);

            String text = String.format(
                    "Nuevo curso disponible: '%s' (id %d). ¡Matricúlate ya!",
                    event.getTitle(), event.getCourseId());

            // Notificación general (broadcast), sin usuario específico
            notificationApplicationService.sendNotification(null, text);
        } catch (Exception e) {
            log.error("Error procesando evento de curso: {}", e.getMessage(), e);
        }
    }
}
