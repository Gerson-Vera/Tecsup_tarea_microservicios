package com.tecsup.app.micro.enrollment.domain.exception;

public class EnrollmentNotFoundException extends RuntimeException {

    public EnrollmentNotFoundException(Long id) {
        super("Matrícula no encontrada con id: " + id);
    }
}
