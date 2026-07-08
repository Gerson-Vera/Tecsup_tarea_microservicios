package com.tecsup.app.micro.enrollment.domain.exception;

/**
 * Error al comunicarse con otro microservicio vía REST
 */
public class ExternalServiceException extends RuntimeException {

    public ExternalServiceException(String message) {
        super(message);
    }
}
