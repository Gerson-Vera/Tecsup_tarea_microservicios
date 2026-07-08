package com.tecsup.app.micro.enrollment.infrastructure.messaging.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Evento consumido del topic lms.payment.events
 * eventType: PAYMENT_APPROVED | PAYMENT_REJECTED
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PaymentEvent {

    private String eventType;
    private Long paymentId;
    private Long enrollmentId;
    private Long userId;
    private BigDecimal amount;
    private String status;
    private String occurredAt;
}
