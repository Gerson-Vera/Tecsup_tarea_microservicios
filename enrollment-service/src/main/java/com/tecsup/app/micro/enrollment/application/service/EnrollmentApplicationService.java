package com.tecsup.app.micro.enrollment.application.service;

import com.tecsup.app.micro.enrollment.domain.exception.EnrollmentNotFoundException;
import com.tecsup.app.micro.enrollment.domain.exception.InvalidEnrollmentException;
import com.tecsup.app.micro.enrollment.domain.model.Enrollment;
import com.tecsup.app.micro.enrollment.domain.model.EnrollmentStatus;
import com.tecsup.app.micro.enrollment.domain.repository.EnrollmentRepository;
import com.tecsup.app.micro.enrollment.infrastructure.client.CourseClient;
import com.tecsup.app.micro.enrollment.infrastructure.client.UserClient;
import com.tecsup.app.micro.enrollment.infrastructure.client.dto.CourseDTO;
import com.tecsup.app.micro.enrollment.infrastructure.messaging.event.PaymentEvent;
import com.tecsup.app.micro.enrollment.infrastructure.messaging.producer.EnrollmentEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de Aplicación de Matrículas
 * - Valida usuario y curso vía RestTemplate (comunicación síncrona)
 * - Publica eventos de matrícula en Kafka (comunicación asíncrona)
 * - Consume el resultado del pago y actualiza el estado (consistencia eventual)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EnrollmentApplicationService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserClient userClient;
    private final CourseClient courseClient;
    private final EnrollmentEventProducer enrollmentEventProducer;

    @Transactional(readOnly = true)
    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new EnrollmentNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getEnrollments(Long userId) {
        if (userId != null) {
            return enrollmentRepository.findByUserId(userId);
        }
        return enrollmentRepository.findAll();
    }

    /**
     * Caso de uso: Solicitud de matrícula.
     * 1. Valida usuario contra user-service (REST)
     * 2. Valida curso contra course-service (REST)
     * 3. Guarda la matrícula en estado PENDING_PAYMENT
     * 4. Publica EnrollmentCreatedEvent en Kafka
     */
    @Transactional
    public Enrollment createEnrollment(Long userId, Long courseId) {

        userClient.getUserById(userId)
                .orElseThrow(() -> new InvalidEnrollmentException(
                        "El usuario " + userId + " no existe en user-service"));

        CourseDTO course = courseClient.getCourseById(courseId)
                .orElseThrow(() -> new InvalidEnrollmentException(
                        "El curso " + courseId + " no existe en course-service"));

        if (!Boolean.TRUE.equals(course.getPublished())) {
            throw new InvalidEnrollmentException(
                    "El curso " + courseId + " aún no está publicado");
        }

        Enrollment enrollment = Enrollment.builder()
                .userId(userId)
                .courseId(courseId)
                .status(EnrollmentStatus.PENDING_PAYMENT)
                .build();

        Enrollment created = enrollmentRepository.save(enrollment);
        log.info("Matrícula {} creada en estado {}", created.getId(), created.getStatus());

        enrollmentEventProducer.publishEnrollmentCreated(created);
        return created;
    }

    /**
     * Caso de uso: aplicar el resultado del pago (evento Kafka).
     * PAYMENT_APPROVED -> CONFIRMED | PAYMENT_REJECTED -> CANCELLED
     * Luego publica EnrollmentUpdatedEvent.
     */
    @Transactional
    public void applyPaymentResult(PaymentEvent event) {
        Enrollment enrollment = enrollmentRepository.findById(event.getEnrollmentId())
                .orElse(null);

        if (enrollment == null) {
            log.warn("Se recibió un pago para una matrícula inexistente: {}", event.getEnrollmentId());
            return;
        }

        if (!enrollment.isPendingPayment()) {
            log.warn("La matrícula {} ya no está pendiente de pago (estado actual: {}), se ignora el evento",
                    enrollment.getId(), enrollment.getStatus());
            return;
        }

        if ("PAYMENT_APPROVED".equals(event.getEventType())) {
            enrollment.confirm();
        } else {
            enrollment.cancel();
        }

        Enrollment updated = enrollmentRepository.save(enrollment);
        log.info("Matrícula {} actualizada a estado {}", updated.getId(), updated.getStatus());

        enrollmentEventProducer.publishEnrollmentUpdated(updated);
    }
}
