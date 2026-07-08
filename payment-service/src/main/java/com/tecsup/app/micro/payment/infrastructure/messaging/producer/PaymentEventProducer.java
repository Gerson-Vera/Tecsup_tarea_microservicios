package com.tecsup.app.micro.payment.infrastructure.messaging.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecsup.app.micro.payment.domain.model.Payment;
import com.tecsup.app.micro.payment.infrastructure.messaging.event.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Productor Kafka: emite PaymentApprovedEvent / PaymentRejectedEvent
 * al topic lms.payment.events
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.topics.payment}")
    private String paymentTopic;

    public void publishPaymentResult(Payment payment, Long userId) {
        String eventType = payment.isApproved() ? "PAYMENT_APPROVED" : "PAYMENT_REJECTED";

        PaymentEvent event = PaymentEvent.builder()
                .eventType(eventType)
                .paymentId(payment.getId())
                .enrollmentId(payment.getEnrollmentId())
                .userId(userId)
                .amount(payment.getAmount())
                .status(payment.getStatus().name())
                .occurredAt(LocalDateTime.now().toString())
                .build();

        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(paymentTopic, String.valueOf(payment.getEnrollmentId()), payload);
            log.info("{} enviado al topic {}: {}", eventType, paymentTopic, payload);
        } catch (JsonProcessingException e) {
            log.error("Error serializando PaymentEvent", e);
        }
    }
}
