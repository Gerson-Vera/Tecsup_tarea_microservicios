package com.tecsup.app.micro.payment.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payment Domain Model (Core Business Entity)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    private Long id;
    private Long enrollmentId;
    private BigDecimal amount;
    private PaymentStatus status;
    private LocalDateTime paidAt;

    /**
     * Regla de negocio (simulación de pasarela de pago):
     * monto mayor a 0 -> APPROVED, caso contrario -> REJECTED
     */
    public void process() {
        if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
            this.status = PaymentStatus.APPROVED;
        } else {
            this.status = PaymentStatus.REJECTED;
        }
    }

    public boolean isApproved() {
        return PaymentStatus.APPROVED.equals(status);
    }
}
