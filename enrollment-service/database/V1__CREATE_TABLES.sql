-- ============================================
-- Migration: V1__CREATE_TABLES
-- Description: Crear tabla enrollments
-- Database: enrollmentdb (Docker container: postgres-enrollment-dev)
-- ============================================

CREATE TABLE enrollments (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'PENDING_PAYMENT',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_status CHECK (status IN ('PENDING_PAYMENT', 'CONFIRMED', 'CANCELLED'))
);

COMMENT ON TABLE enrollments IS 'Matrículas del LMS - BD independiente del microservicio enrollment-service';
