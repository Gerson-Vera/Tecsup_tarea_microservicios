package com.tecsup.app.micro.payment.infrastructure.web.controller;

import com.tecsup.app.micro.payment.application.service.PaymentApplicationService;
import com.tecsup.app.micro.payment.domain.model.Payment;
import com.tecsup.app.micro.payment.infrastructure.web.dto.CreatePaymentRequest;
import com.tecsup.app.micro.payment.infrastructure.web.dto.PaymentResponse;
import com.tecsup.app.micro.payment.infrastructure.web.mapper.PaymentDtoMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST de Pagos
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentApplicationService paymentApplicationService;
    private final PaymentDtoMapper paymentDtoMapper;

    /**
     * Registra un pago (valida matrícula vía RestTemplate y
     * publica PaymentApprovedEvent / PaymentRejectedEvent en Kafka)
     */
    @PostMapping
    public ResponseEntity<PaymentResponse> registerPayment(
            @Valid @RequestBody CreatePaymentRequest request) {
        log.info("REST request to register payment: enrollmentId={}, amount={}",
                request.getEnrollmentId(), request.getAmount());
        Payment payment = paymentApplicationService
                .registerPayment(request.getEnrollmentId(), request.getAmount());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentDtoMapper.toResponse(payment));
    }

    /**
     * Consulta un pago por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable Long id) {
        log.info("REST request to get payment by id: {}", id);
        Payment payment = paymentApplicationService.getPaymentById(id);
        return ResponseEntity.ok(paymentDtoMapper.toResponse(payment));
    }

    /**
     * Lista todos los pagos
     */
    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        log.info("REST request to get all payments");
        List<Payment> payments = paymentApplicationService.getAllPayments();
        return ResponseEntity.ok(paymentDtoMapper.toResponseList(payments));
    }

    /**
     * Endpoint de salud
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Payment Service running!");
    }
}
