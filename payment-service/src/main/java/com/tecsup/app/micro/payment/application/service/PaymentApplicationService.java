package com.tecsup.app.micro.payment.application.service;

import com.tecsup.app.micro.payment.domain.exception.InvalidPaymentException;
import com.tecsup.app.micro.payment.domain.exception.PaymentNotFoundException;
import com.tecsup.app.micro.payment.domain.model.Payment;
import com.tecsup.app.micro.payment.domain.repository.PaymentRepository;
import com.tecsup.app.micro.payment.infrastructure.client.EnrollmentClient;
import com.tecsup.app.micro.payment.infrastructure.client.dto.EnrollmentDTO;
import com.tecsup.app.micro.payment.infrastructure.messaging.producer.PaymentEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio de Aplicación de Pagos
 * - Valida la matrícula vía RestTemplate
 * - Registra el pago (APPROVED / REJECTED)
 * - Publica el resultado en Kafka (lms.payment.events)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentApplicationService {

    private final PaymentRepository paymentRepository;
    private final EnrollmentClient enrollmentClient;
    private final PaymentEventProducer paymentEventProducer;

    @Transactional(readOnly = true)
    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    /**
     * Caso de uso: Registrar pago.
     * 1. Valida la matrícula contra enrollment-service (REST)
     * 2. Procesa el pago: amount > 0 -> APPROVED, caso contrario -> REJECTED
     * 3. Publica PaymentApprovedEvent / PaymentRejectedEvent en Kafka
     */
    @Transactional
    public Payment registerPayment(Long enrollmentId, BigDecimal amount) {

        EnrollmentDTO enrollment = enrollmentClient.getEnrollmentById(enrollmentId)
                .orElseThrow(() -> new InvalidPaymentException(
                        "La matrícula " + enrollmentId + " no existe en enrollment-service"));

        if (!"PENDING_PAYMENT".equals(enrollment.getStatus())) {
            throw new InvalidPaymentException(
                    "La matrícula " + enrollmentId + " no está pendiente de pago (estado: "
                            + enrollment.getStatus() + ")");
        }

        Payment payment = Payment.builder()
                .enrollmentId(enrollmentId)
                .amount(amount)
                .build();

        payment.process();

        Payment registered = paymentRepository.save(payment);
        log.info("Pago {} registrado con estado {}", registered.getId(), registered.getStatus());

        paymentEventProducer.publishPaymentResult(registered, enrollment.getUserId());
        return registered;
    }
}
