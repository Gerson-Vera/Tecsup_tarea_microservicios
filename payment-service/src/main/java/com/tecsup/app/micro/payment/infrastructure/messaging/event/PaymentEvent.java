package com.tecsup.app.micro.payment.infrastructure.messaging.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Evento publicado en el topic lms.payment.events
 * eventType: PAYMENT_APPROVED | PAYMENT_REJECTED
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEvent {

    private String eventType;
    private Long paymentId;
    private Long enrollmentId;
    private Long userId;
    private BigDecimal amount;
    private String status;
    private String occurredAt;  // ISO-8601
}
