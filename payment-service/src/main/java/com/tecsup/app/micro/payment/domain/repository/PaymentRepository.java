package com.tecsup.app.micro.payment.domain.repository;

import com.tecsup.app.micro.payment.domain.model.Payment;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida (repositorio de dominio)
 */
public interface PaymentRepository {

    Optional<Payment> findById(Long id);

    List<Payment> findAll();

    Payment save(Payment payment);
}
