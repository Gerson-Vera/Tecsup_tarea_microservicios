package com.tecsup.app.micro.payment.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Nota: amount <= 0 simula un pago RECHAZADO por la pasarela
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePaymentRequest {

    @NotNull(message = "El enrollmentId es obligatorio")
    private Long enrollmentId;

    @NotNull(message = "El amount es obligatorio")
    private BigDecimal amount;
}
