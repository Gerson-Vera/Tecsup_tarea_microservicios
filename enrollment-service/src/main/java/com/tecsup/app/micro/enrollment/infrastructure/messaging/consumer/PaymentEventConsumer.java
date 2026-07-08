package com.tecsup.app.micro.enrollment.infrastructure.messaging.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecsup.app.micro.enrollment.application.service.EnrollmentApplicationService;
import com.tecsup.app.micro.enrollment.infrastructure.messaging.event.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor Kafka: escucha eventos de pago (lms.payment.events)
 * y actualiza el estado de la matrícula (consistencia eventual).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

    private final ObjectMapper objectMapper;
    private final EnrollmentApplicationService enrollmentApplicationService;

    @KafkaListener(topics = "${app.kafka.topics.payment}", groupId = "${spring.kafka.consumer.group-id}")
    public void onPaymentEvent(String message) {
        log.info("Evento de pago recibido: {}", message);
        try {
            PaymentEvent event = objectMapper.readValue(message, PaymentEvent.class);
            enrollmentApplicationService.applyPaymentResult(event);
        } catch (Exception e) {
            log.error("Error procesando evento de pago: {}", e.getMessage(), e);
        }
    }
}
