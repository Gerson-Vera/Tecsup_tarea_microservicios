package com.tecsup.app.micro.payment.infrastructure.web.mapper;

import com.tecsup.app.micro.payment.domain.model.Payment;
import com.tecsup.app.micro.payment.infrastructure.web.dto.PaymentResponse;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper entre DTOs web y modelo de dominio
 */
@Component
public class PaymentDtoMapper {

    public PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .enrollmentId(payment.getEnrollmentId())
                .amount(payment.getAmount())
                .status(payment.getStatus().name())
                .paidAt(payment.getPaidAt())
                .build();
    }

    public List<PaymentResponse> toResponseList(List<Payment> payments) {
        return payments.stream().map(this::toResponse).toList();
    }
}
