-- ============================================
-- Migration: V1__CREATE_TABLES
-- Description: Crear tabla payments
-- Database: paymentdb (Docker container: postgres-payment-dev)
-- ============================================

CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    enrollment_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_status CHECK (status IN ('APPROVED', 'REJECTED'))
);

COMMENT ON TABLE payments IS 'Pagos del LMS - BD independiente del microservicio payment-service';
