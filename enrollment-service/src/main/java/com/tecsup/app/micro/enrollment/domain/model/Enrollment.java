package com.tecsup.app.micro.enrollment.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Enrollment Domain Model (Core Business Entity)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Enrollment {

    private Long id;
    private Long userId;
    private Long courseId;
    private EnrollmentStatus status;
    private LocalDateTime createdAt;

    public boolean isPendingPayment() {
        return EnrollmentStatus.PENDING_PAYMENT.equals(status);
    }

    public void confirm() {
        this.status = EnrollmentStatus.CONFIRMED;
    }

    public void cancel() {
        this.status = EnrollmentStatus.CANCELLED;
    }
}
