package com.tecsup.app.micro.payment.domain.exception;

public class PaymentNotFoundException extends RuntimeException {

    public PaymentNotFoundException(Long id) {
        super("Pago no encontrado con id: " + id);
    }
}
